# ShigeTIA

Aplicación experimental de IA local para Android ARM64. Usa `llama.cpp` y modelos GGUF seleccionados por el usuario. La aplicación no requiere Internet ni envía conversaciones a un servidor.

## Qué significa “aprender” aquí

ShigeTIA guarda notas y archivos `.txt`/`.md` en el almacenamiento privado de la aplicación. Antes de cada pregunta, busca fragmentos con palabras relacionadas y los incluye como referencias. Esto es una memoria local consultable; no modifica ni reentrena el modelo Qwen.

## Uso

1. Instala `app/build/outputs/apk/debug/app-debug.apk`.
2. Pulsa **ELEGIR MODELO** y selecciona un `.gguf` desde Descargas o una memoria OTG con el selector de Android.
3. Pulsa **ENSEÑAR TEXTO** para guardar una nota o **IMPORTAR TXT** para añadir un documento de hasta 200 KB.
4. Escribe una pregunta. Las notas pertinentes se añaden a la consulta local.
5. **NUEVO CHAT** reinicia el contexto del modelo y conserva la memoria. **BORRAR MEMORIA** elimina las notas guardadas.

Se recomienda comenzar con Qwen 2.5 0.5B Q4 en dispositivos con 4 GB de RAM. La configuración rápida usa hasta 8 hilos, contexto de 1536 tokens y respuestas limitadas a 128 tokens (preguntas sencillas), 256 (procedimientos) o 512 (código), reduciendo el tiempo de generación y el uso de memoria. El primer copiado del modelo se hace al almacenamiento privado de la app y puede tardar.

## Compilación en Termux

Requisitos: Java 17 o posterior, Android SDK 36, Android NDK 29, CMake 3.31.6 y un checkout de `llama.cpp`. Copia `local.properties.example` como `local.properties` y configura las rutas del SDK, CMake y `llama.cpp`; el archivo local queda excluido de Git.

```sh
./gradlew assembleDebug --no-daemon --max-workers=1
```

El APK se genera en `app/build/outputs/apk/debug/app-debug.apk`.
