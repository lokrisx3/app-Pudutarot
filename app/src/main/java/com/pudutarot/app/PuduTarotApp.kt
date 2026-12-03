package com.pudutarot.app

import android.app.Application
import android.content.ComponentCallbacks2
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.pudutarot.app.data.TarotRepository
import com.pudutarot.app.data.ThemePreferences

/**
 * Custom Application configuring Coil's global ImageLoader for high performance
 * and bounded memory usage across 156+ tarot card images and SVG illustrations.
 */
class PuduTarotApp : Application(), ImageLoaderFactory {

    lateinit var tarotRepository: TarotRepository
        private set

    lateinit var themePreferences: ThemePreferences
        private set

    @Volatile
    private var cachedImageLoader: ImageLoader? = null

    override fun onCreate() {
        super.onCreate()
        tarotRepository = TarotRepository(this)
        themePreferences = ThemePreferences(this)
    }

    override fun newImageLoader(): ImageLoader {
        val loader = ImageLoader.Builder(this)
            .components {
                // Native SVG decoding for Pudú illustrations, sun/moon icons, and correspondence symbols
                add(SvgDecoder.Factory())
            }
            .memoryCache {
                MemoryCache.Builder(this)
                    // Cap memory cache to 18% of app heap to prevent OOM on low-RAM Android devices
                    .maxSizePercent(0.18)
                    .strongReferencesEnabled(true)
                    .weakReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("pudutarot_image_cache"))
                    // Bounded 30 MB disk cache for remote contact logos & decoded assets
                    .maxSizeBytes(30L * 1024L * 1024L)
                    .build()
            }
            // Use RGB_565 for opaque card JPEGs: cuts bitmap RAM usage by 50% (2 bytes/px vs 4 bytes/px)
            .allowRgb565(true)
            // Keep bitmaps in GPU hardware memory when supported (API 26+)
            .allowHardware(true)
            // Smooth crossfade for reveals & grid items
            .crossfade(220)
            // Cache remote contact logos aggressively
            .respectCacheHeaders(false)
            .build()
        cachedImageLoader = loader
        return loader
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level == ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL
        ) {
            cachedImageLoader?.memoryCache?.clear()
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        cachedImageLoader?.memoryCache?.clear()
    }
}
