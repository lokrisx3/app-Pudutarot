package com.pudutarot.app.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.pudutarot.app.data.model.ContactItem
import com.pudutarot.app.data.model.ContactLink
import com.pudutarot.app.ui.theme.LocalPuduColors

@Composable
fun ContactsSectionBlock(
    contacts: List<ContactItem>,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    val palette = LocalPuduColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Contactos",
            style = MaterialTheme.typography.titleLarge,
            color = palette.goldAccent,
            textAlign = TextAlign.Center
        )

        when {
            isLoading -> {
                CircularProgressIndicator(
                    color = palette.goldAccent,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(28.dp)
                )
            }
            contacts.isEmpty() -> {
                PuduPanel(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No hay contactos disponibles.",
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    )
                }
            }
            else -> {
                contacts.forEach { contact ->
                    ContactCard(contact = contact)
                }
            }
        }
    }
}

@Composable
private fun ContactCard(contact: ContactItem) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(14.dp)
    val fallbackAsset = "file:///android_asset/images/app-icon.png"

    val bgRequest = remember(contact.logoUrl) {
        ImageRequest.Builder(context)
            .data(contact.logoUrl ?: fallbackAsset)
            .error(com.pudutarot.app.R.mipmap.ic_launcher)
            .fallback(com.pudutarot.app.R.mipmap.ic_launcher)
            .size(512, 512)
            .allowRgb565(true)
            .crossfade(true)
            .build()
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, Color(0x44F0C929), shape)
    ) {
        // Background logo image (falls back locally if offline)
        AsyncImage(
            model = bgRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        // Dark translucent readability scrim matching applyCellBackgroundWithFallback
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x990A1526),
                            Color(0xE8060B14)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = contact.name.uppercase(),
                color = Color(0xFFF0C929),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 0.8.sp
            )

            if (contact.description.isNotBlank()) {
                Text(
                    text = contact.description,
                    color = Color(0xFFE0E4EC),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            contact.links.forEach { link ->
                ContactLinkRow(
                    link = link,
                    onClick = { openExternalUrl(context, link.url) }
                )
            }
        }
    }
}

@Composable
private fun ContactLinkRow(
    link: ContactLink,
    onClick: () -> Unit
) {
    val (icon, tint) = socialIconFor(link.iconKey)
    val shape = RoundedCornerShape(9.dp)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color(0x3329C9F0))
            .border(1.dp, Color(0x3829C9F0), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = link.label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = link.label,
            color = Color(0xFFF0C929),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun socialIconFor(key: String): Pair<ImageVector, Color> = when (key.lowercase()) {
    "whatsapp" -> Icons.Rounded.Chat to Color(0xFF25D366)
    "instagram" -> Icons.Rounded.PhotoCamera to Color(0xFFDD2A7B)
    "tiktok" -> Icons.Rounded.MusicNote to Color(0xFF69C9D0)
    "youtube" -> Icons.Rounded.PlayCircle to Color(0xFFFF3333)
    "facebook" -> Icons.Rounded.Public to Color(0xFF1877F2)
    "linkedin" -> Icons.Rounded.Work to Color(0xFF0A66C2)
    "catalogo" -> Icons.Rounded.AutoStories to Color(0xFFF0C929)
    else -> Icons.Rounded.Language to Color(0xFFF0C929)
}

fun openExternalUrl(context: android.content.Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
