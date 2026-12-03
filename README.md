# PuduTarot Android (Kotlin + Jetpack Compose)

Migración nativa a **Android (Kotlin + Jetpack Compose)** de la extensión **PuduTarot**, diseñada para consultar y estudiar cartas de tarot con el Pudú Mago como guía espiritual, optimizada para bajo consumo de memoria y carga instantánea de imágenes.

## Características migradas y mejoradas

- **Consulta al Oráculo**:
  - Animación del Pudú Mago y barajado de 2 segundos (`pudu-mago.svg`, `pudu-shuffling.svg`).
  - Tirada aleatoria con 50 % de probabilidad de carta **Al Derecho** o **Invertida** (rotada 180°).
  - Correspondencias automáticas: **Elemento**, **Astrología** y **Respuesta Sí/No** (se invierte automáticamente cuando la carta sale invertida, junto con su ícono `like.svg` / `dislike.svg`).
  - Tabla comparativa **Derecho / Invertido** con resaltado de la posición obtenida y visor ampliado al tocar la carta.
- **Mazos soportados**: **Marseille** y **Rider-Waite**, intercambiables en caliente.
- **Tarot Completo**: Alterna entre **22 Arcanos Mayores** y el mazo completo de **78 cartas** (agregando Bastos, Copas, Espadas y Oros con sus historias).
- **Enciclopedia / Listado de Arcanos**:
  - Historia del mazo con enlaces externos desplegables (`link.svg`), buscador rápido por nombre/elemento/astrología/palo, cuadrícula responsiva (3–4 columnas), libros recomendados y hoja de detalle completa (`ModalBottomSheet`).
- **Tema Día / Noche persistente**:
  - Interruptor celestial Sol/Luna animado (`sun.svg` / `lune.svg`) con fondos `fondo-day.svg` y `fondo-night.svg` más capas nativas de nubes y estrellas centelleantes.
- **Contactos dinámicos**: Cargados desde `data/contacts.json` con fallback local si el dispositivo está sin conexión.

## Estrategias de rendimiento y memoria

El directorio original `images/` pesa **332.73 MB** (76.44 MB entre Marsella y Rider-Waite, más 254.28 MB de fotos sin mapear en `images/cards/crowley` y 2 MB en `app-icon.png`). Para garantizar fluidez y evitar errores `OutOfMemoryError` en Android se aplicaron optimizaciones en **dos niveles**:

### 1. Optimización de activos en tiempo de empaquetado (`scripts/optimize-assets.ps1`)
- **Doble resolución pregenerada** en `app/src/main/assets/images/`:
  - **Cartas completas (`cards/`)**: redimensionadas a máximo **540 px** de ancho (JPEG calidad 80) → **15.99 MB** para las 156 cartas.
  - **Miniaturas (`thumbs/`)**: redimensionadas a **160 px** de ancho (JPEG calidad 72) → **2.10 MB** para las 156 miniaturas usadas en la cuadrícula.
  - Reducción total de **76.3 %** frente a las imágenes originales de Marsella + Rider-Waite (y **94.5 %** respecto al directorio completo, al excluir las fotos sin mapear de Crowley).
- **Normalización de nombres a minúsculas** y eliminación de BOM UTF-8 en los archivos JSON para compatibilidad estricta con el sistema de archivos sensible a mayúsculas de Android.
- **`noCompress` en `app/build.gradle.kts`**: almacena los `.jpg` ya comprimidos sin doble compresión ZIP para lectura `mmap` más rápida desde `AssetManager`.
- **Íconos `mipmap-*`** generados en sus densidades nativas (`mdpi` a `xxxhdpi`).

### 2. Optimización en tiempo de ejecución (Android + Coil + Compose)
- **Decodificación `RGB_565` + Hardware Bitmaps** (`PuduTarotApp.kt`): reduce el uso de RAM por bitmap en un **50 %** (2 bytes/píxel en lugar de 4) y almacena texturas directamente en GPU (API 26+).
- **Caché acotada + `onTrimMemory`**: caché en memoria limitada al **18 % del heap** con referencias débiles y caché en disco acotada a **30 MB**, liberando memoria automáticamente bajo presión del sistema.
- **Cuadrícula virtualizada única (`LazyVerticalGrid`)**: toda la pantalla comparte un único contenedor virtualizado con `key` y `contentType` estables; en el listado solo se decodifican las miniaturas visibles (~90 KB en RAM cada una).
- **Precarga durante el barajado**: al pulsar *Consultar*, el `TarotViewModel` selecciona la carta y precarga su bitmap en segundo plano durante los 2 segundos de animación del Pudú, logrando una revelación instantánea sin parpadeos.
- **Carga diferida de JSON en `Dispatchers.IO`**: los 56 Arcanos Menores (`minorArcana.json`) y los contactos (`contacts.json`) solo se leen y cachean cuando el usuario los solicita.

## Cómo abrir y compilar

1. Abre la carpeta `appPudutarot` en **Android Studio** (Ladybug / Meerkat o superior con JDK 17+).
2. Espera la sincronización de Gradle y ejecuta el módulo `:app` en un emulador o dispositivo físico (Android 7.0 / API 24 o superior).
3. Si actualizas imágenes en `./images/` o datos en `./data/`, vuelve a ejecutar:
   ```powershell
   pwsh -ExecutionPolicy Bypass -File .\scripts\optimize-assets.ps1
   ```
   > Nota: Las carpetas originales `./images/` y `./data/` se conservan intactas como fuente.
