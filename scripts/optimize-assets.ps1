<#
.SYNOPSIS
    Optimizes PuduTarot card images, SVGs, launcher icons, and JSON data for Android.
.DESCRIPTION
    Reads source assets from ./images and ./data (leaving originals untouched) and writes:
      - app/src/main/assets/data/*.json (UTF-8 without BOM)
      - app/src/main/assets/images/cards/<deck>/... (max 540px width, JPEG q=80)
      - app/src/main/assets/images/thumbs/<deck>/... (max 160px width, JPEG q=72)
      - app/src/main/assets/images/*.svg and correspond/**/*.svg
      - app/src/main/res/mipmap-*/ic_launcher(.png / _round.png)
#>

Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

Add-Type -AssemblyName System.Drawing

$root = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$srcData = Join-Path $root "data"
$srcImages = Join-Path $root "images"

$assetsRoot = Join-Path $root "app\src\main\assets"
$dstData = Join-Path $assetsRoot "data"
$dstImages = Join-Path $assetsRoot "images"
$resRoot = Join-Path $root "app\src\main\res"

New-Item -ItemType Directory -Force -Path $dstData | Out-Null
New-Item -ItemType Directory -Force -Path $dstImages | Out-Null

# JPEG encoder helper
$jpegCodec = [System.Drawing.Imaging.ImageCodecInfo]::GetImageEncoders() |
    Where-Object { $_.MimeType -eq "image/jpeg" } |
    Select-Object -First 1

function Save-ResizedJpeg {
    param(
        [string]$InputPath,
        [string]$OutputPath,
        [int]$MaxWidth,
        [long]$Quality
    )
    $outDir = Split-Path -Parent $OutputPath
    if (-not (Test-Path $outDir)) {
        New-Item -ItemType Directory -Force -Path $outDir | Out-Null
    }

    $srcImg = [System.Drawing.Image]::FromFile($InputPath)
    try {
        # Fix EXIF orientation if present (PropertyTagOrientation = 0x0112 = 274)
        if ($srcImg.PropertyIdList -contains 274) {
            $orientation = $srcImg.GetPropertyItem(274).Value[0]
            switch ($orientation) {
                3 { $srcImg.RotateFlip([System.Drawing.RotateFlipType]::Rotate180FlipNone) }
                6 { $srcImg.RotateFlip([System.Drawing.RotateFlipType]::Rotate90FlipNone) }
                8 { $srcImg.RotateFlip([System.Drawing.RotateFlipType]::Rotate270FlipNone) }
            }
        }

        $targetW = [Math]::Min($srcImg.Width, $MaxWidth)
        $scale = $targetW / [double]$srcImg.Width
        $targetH = [int][Math]::Round($srcImg.Height * $scale)

        $bmp = New-Object System.Drawing.Bitmap($targetW, $targetH, [System.Drawing.Imaging.PixelFormat]::Format24bppRgb)
        try {
            $bmp.SetResolution(72, 72)
            $g = [System.Drawing.Graphics]::FromImage($bmp)
            try {
                $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
                $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
                $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
                $g.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
                $g.DrawImage($srcImg, 0, 0, $targetW, $targetH)
            } finally {
                $g.Dispose()
            }

            $encParams = New-Object System.Drawing.Imaging.EncoderParameters(1)
            $encParams.Param[0] = New-Object System.Drawing.Imaging.EncoderParameter([System.Drawing.Imaging.Encoder]::Quality, $Quality)
            $bmp.Save($OutputPath, $jpegCodec, $encParams)
            $encParams.Dispose()
        } finally {
            $bmp.Dispose()
        }
    } finally {
        $srcImg.Dispose()
    }
}

function Save-ResizedPng {
    param(
        [string]$InputPath,
        [string]$OutputPath,
        [int]$Size
    )
    $outDir = Split-Path -Parent $OutputPath
    if (-not (Test-Path $outDir)) {
        New-Item -ItemType Directory -Force -Path $outDir | Out-Null
    }
    $srcImg = [System.Drawing.Image]::FromFile($InputPath)
    try {
        $bmp = New-Object System.Drawing.Bitmap($Size, $Size, [System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
        try {
            $g = [System.Drawing.Graphics]::FromImage($bmp)
            try {
                $g.CompositingQuality = [System.Drawing.Drawing2D.CompositingQuality]::HighQuality
                $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
                $g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
                $g.Clear([System.Drawing.Color]::Transparent)
                $g.DrawImage($srcImg, 0, 0, $Size, $Size)
            } finally {
                $g.Dispose()
            }
            $bmp.Save($OutputPath, [System.Drawing.Imaging.ImageFormat]::Png)
        } finally {
            $bmp.Dispose()
        }
    } finally {
        $srcImg.Dispose()
    }
}

Write-Host "1) Copying & cleaning JSON data (stripping UTF-8 BOM)..."
$utf8NoBom = New-Object System.Text.UTF8Encoding($false)
$jsonFiles = @(
    "majorArcanaMarseille.json",
    "majorArcanaRider.json",
    "minorArcana.json",
    "contacts.json"
)
foreach ($jf in $jsonFiles) {
    $inPath = Join-Path $srcData $jf
    if (Test-Path $inPath) {
        $raw = [System.IO.File]::ReadAllText($inPath, [System.Text.Encoding]::UTF8).TrimStart([char]0xFEFF)
        $outPath = Join-Path $dstData $jf
        [System.IO.File]::WriteAllText($outPath, $raw, $utf8NoBom)
    }
}

Write-Host "2) Copying SVG UI & correspondence icons..."
Get-ChildItem -Path $srcImages -Filter "*.svg" -File | ForEach-Object {
    Copy-Item -Path $_.FullName -Destination (Join-Path $dstImages $_.Name.ToLowerInvariant()) -Force
}

$srcCorrespond = Join-Path $srcImages "correspond"
if (Test-Path $srcCorrespond) {
    Get-ChildItem -Path $srcCorrespond -Recurse -File | ForEach-Object {
        $rel = $_.FullName.Substring($srcImages.Length + 1).ToLowerInvariant()
        $outPath = Join-Path $dstImages $rel
        $outDir = Split-Path -Parent $outPath
        if (-not (Test-Path $outDir)) { New-Item -ItemType Directory -Force -Path $outDir | Out-Null }
        Copy-Item -Path $_.FullName -Destination $outPath -Force
    }
}

Write-Host "3) Generating optimized card images (540px full + 160px thumbs)..."
$deckMappings = @{
    "Marseille" = "marseille"
    "rider"     = "rider"
}

$totalSrcBytes = 0L
$totalCardBytes = 0L
$totalThumbBytes = 0L
$processed = 0

foreach ($srcDeck in $deckMappings.Keys) {
    $dstDeck = $deckMappings[$srcDeck]
    $deckDir = Join-Path (Join-Path $srcImages "cards") $srcDeck
    if (-not (Test-Path $deckDir)) { continue }

    $files = Get-ChildItem -Path $deckDir -Recurse -File | Where-Object { $_.Extension -match '^\.(jpg|jpeg|png)$' }
    foreach ($f in $files) {
        $totalSrcBytes += $f.Length
        $relDir = (Split-Path -Parent $f.FullName).Substring($deckDir.Length).TrimStart('\', '/').ToLowerInvariant()
        $baseName = [System.IO.Path]::GetFileNameWithoutExtension($f.Name).ToLowerInvariant()
        $fileName = "$baseName.jpg"

        $cardOut = Join-Path (Join-Path (Join-Path $dstImages "cards") $dstDeck) (Join-Path $relDir $fileName)
        $thumbOut = Join-Path (Join-Path (Join-Path $dstImages "thumbs") $dstDeck) (Join-Path $relDir $fileName)

        Save-ResizedJpeg -InputPath $f.FullName -OutputPath $cardOut -MaxWidth 540 -Quality 80
        Save-ResizedJpeg -InputPath $f.FullName -OutputPath $thumbOut -MaxWidth 160 -Quality 72

        $totalCardBytes += (Get-Item $cardOut).Length
        $totalThumbBytes += (Get-Item $thumbOut).Length
        $processed++
    }
}

Write-Host "4) Generating launcher icons & compact app-icon fallback..."
$appIconSrc = Join-Path $srcImages "app-icon.png"
if (Test-Path $appIconSrc) {
    Save-ResizedPng -InputPath $appIconSrc -OutputPath (Join-Path $dstImages "app-icon.png") -Size 256
    $mipmaps = @{
        "mipmap-mdpi"    = 48
        "mipmap-hdpi"    = 72
        "mipmap-xhdpi"   = 96
        "mipmap-xxhdpi"  = 144
        "mipmap-xxxhdpi" = 192
    }
    foreach ($dir in $mipmaps.Keys) {
        $sz = $mipmaps[$dir]
        Save-ResizedPng -InputPath $appIconSrc -OutputPath (Join-Path (Join-Path $resRoot $dir) "ic_launcher.png") -Size $sz
        Save-ResizedPng -InputPath $appIconSrc -OutputPath (Join-Path (Join-Path $resRoot $dir) "ic_launcher_round.png") -Size $sz
    }
}

$srcMB = [Math]::Round($totalSrcBytes / 1MB, 2)
$cardMB = [Math]::Round($totalCardBytes / 1MB, 2)
$thumbMB = [Math]::Round($totalThumbBytes / 1MB, 2)
$combinedMB = [Math]::Round(($totalCardBytes + $totalThumbBytes) / 1MB, 2)
$savingPct = [Math]::Round((1 - (($totalCardBytes + $totalThumbBytes) / [double]$totalSrcBytes)) * 100, 1)

Write-Host ""
Write-Host "Done! Processed $processed cards."
Write-Host "  Original Marseille+Rider size : $srcMB MB"
Write-Host "  Optimized full cards (540px)  : $cardMB MB"
Write-Host "  Optimized thumbnails (160px)  : $thumbMB MB"
Write-Host "  Total Android card assets     : $combinedMB MB ($savingPct% smaller!)"
