# ShigeTIA

Aplicación experimental de IA local para Android 8.0 o posterior (API 26), ARM64. Usa `llama.cpp` y modelos GGUF seleccionados por el usuario. La aplicación no requiere Internet ni envía conversaciones a un servidor.

## Qué significa “aprender” aquí

ShigeTIA guarda notas y archivos `.txt`/`.md` en el almacenamiento privado de la aplicación. Antes de cada pregunta, busca fragmentos con palabras relacionadas y los incluye como referencias. Esto es una memoria local consultable; no modifica ni reentrena el modelo Qwen.

## Uso

1. Instala `app/build/outputs/apk/debug/app-debug.apk`.
2. Pulsa **ELEGIR MODELO** y selecciona un `.gguf` desde Descargas o una memoria OTG con el selector de Android.
3. Pulsa **ENSEÑAR TEXTO** para guardar una nota o **IMPORTAR TXT** para añadir un documento de hasta 200 KB.
4. Escribe una pregunta. Las notas pertinentes se añaden a la consulta local.
5. **NUEVO CHAT** reinicia el contexto del modelo y conserva la memoria. **BORRAR MEMORIA** elimina las notas guardadas.

Se recomienda comenzar con Qwen 2.5 0.5B Q4 en dispositivos con 4 GB de RAM. La configuración rápida usa hasta 8 hilos, contexto de 1536 tokens y respuestas limitadas a 128 tokens (preguntas sencillas), 256 (procedimientos) o 512 (código), reduciendo el tiempo de generación y el uso de memoria. El primer copiado del modelo se hace al almacenamiento privado de la app y puede tardar.

## Desarrollo y compilación

Requisitos: Java 17 o posterior, Android SDK 36, Android NDK 29 y CMake 3.31.6. `llama.cpp` se incluye como submódulo fijado a un commit para que todos compilen la misma versión.

Clona el repositorio incluyendo el submódulo:

```sh
git clone --recurse-submodules https://github.com/asielabyte/ShigeTIA.git
cd ShigeTIA
```

En Termux, copia `local.properties.example` a `local.properties` y cambia `sdk.dir` y `cmake.dir` por las rutas del SDK instaladas en ese dispositivo. El archivo local queda excluido de Git. En Linux CI se usa `ANDROID_HOME` y el workflow instala las herramientas requeridas.

Compila una APK de depuración:

```sh
./gradlew testDebugUnitTest assembleDebug --no-daemon --max-workers=1
```

La APK se genera en `app/build/outputs/apk/debug/app-debug.apk`. GitHub Actions ejecuta pruebas unitarias y compila esta APK en cada cambio a `main` o pull request; la APK queda como artefacto temporal y no se publica en una tienda.

## Compatibilidad y privacidad

La aplicación admite Android 8.0/API 26 en dispositivos ARM64. La velocidad y el modelo GGUF utilizable dependen de la RAM y del procesador; se recomienda empezar con Qwen 2.5 0.5B Q4 en teléfonos con 4 GB de RAM. Las conversaciones, notas y modelos seleccionados permanecen en el dispositivo según el diseño actual; la app no necesita Internet.

Para el estado de publicación en tiendas, consulta [la lista de preparación](docs/store-release-checklist.md).

## Licencia

El código propio de ShigeTIA se ofrece bajo MIT; consulta [LICENSE](LICENSE). `llama.cpp` conserva su propia licencia y avisos de terceros. Los pesos GGUF no están incluidos y cada modelo puede tener condiciones distintas.
