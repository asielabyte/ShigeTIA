# Lista de preparación para tiendas

Estado de esta revisión: **ShigeTIA no está listo para publicarse en tiendas**. Este archivo registra los requisitos y el trabajo pendiente; no autoriza una publicación ni un gasto.

## Google Play

- La aplicación Android ya tiene un `applicationId` (`com.asielabyte.shigetia`) y ahora apunta a `targetSdk 36`, requisito vigente para apps y actualizaciones nuevas desde el 31 de agosto de 2026.
- `minSdk 26` amplía la instalación a Android 8.0 o posterior. Hace falta probar en dispositivos reales de versiones y capacidades distintas.
- Google Play requiere un Android App Bundle (`.aab`) para apps nuevas. Falta compilar y validar `bundleRelease` y configurar la firma de publicación/Play App Signing sin reutilizar una clave de depuración.
- Crear y verificar una cuenta Play Console; su registro cuesta USD 25 una sola vez. No se ha creado la cuenta ni pagado.
- Si la cuenta personal se creó después del 13 de noviembre de 2023, completar una prueba cerrada con al menos 12 participantes durante 14 días consecutivos y solicitar acceso a producción.
- Publicar una política de privacidad accesible desde la ficha y dentro de la app; completar Data safety, clasificación de contenido, información de acceso para revisión, datos de contacto, ficha, icono y capturas.
- Revisar los requisitos de Android/target API otra vez justo antes del envío porque cambian con el tiempo.

## Apple App Store

- Este repositorio solo contiene una app Android. Para App Store hace falta una implementación iOS; el APK/AAB no se puede subir a Apple. La interfaz y el flujo de carga de GGUF tendrían que crearse para iOS y validar su motor nativo en hardware Apple.
- Se necesita un Mac compatible con Xcode. A la fecha de esta revisión, las cargas requieren Xcode 26 o posterior con SDK iOS 26, y la app debe apuntar a iOS 13 o posterior.
- Hace falta una membresía Apple Developer Program (USD 99 por año, o precio local si está disponible), firma, identificador de paquete y registro en App Store Connect. No se ha creado una cuenta ni pagado.
- Preparar política de privacidad pública, respuestas de privacidad de App Store Connect, descripción, clasificación por edad, capturas, soporte y una compilación estable probada en dispositivos. Apple revisa la app antes de distribuirla.

## Preparación común pendiente

- Ejecutar CI y pruebas de la app con cada cambio; la CI actual es de validación y conserva una APK debug durante 14 días. No publica automáticamente.
- Probar carga de modelos GGUF, chat, memoria local, funcionamiento sin red, manejo de archivos grandes y cierre/recuperación ante falta de memoria en teléfonos físicos.
- Revisar accesibilidad (TalkBack/VoiceOver, tamaño de texto, contraste y controles), localización y experiencia en pantallas pequeñas.
- Confirmar derechos/licencias de cada modelo GGUF que se recomiende o distribuya. El proyecto no incluye pesos de modelos.
- Definir una política de privacidad veraz y una licencia de software; la licencia MIT del repositorio no cubre los pesos de modelos de terceros.
- Definir los textos y recursos de la ficha de cada tienda. La publicación seguirá siendo manual y requerirá aprobación expresa en esa fase.

## Fuentes oficiales consultadas

- [Requisitos de nivel de API de Google Play](https://developer.android.com/google/play/requirements/target-sdk)
- [Android App Bundles](https://developer.android.com/guide/app-bundle)
- [Registro de Play Console](https://support.google.com/googleplay/android-developer/answer/6112435)
- [Pruebas requeridas para cuentas personales nuevas de Play](https://support.google.com/googleplay/android-developer/answer/14151465)
- [Política de privacidad y Data safety de Play](https://support.google.com/googleplay/android-developer/answer/10144311)
- [Cuota anual de Apple Developer Program](https://developer.apple.com/help/account/membership/program-enrollment)
- [Requisitos vigentes de Xcode y SDK para App Store](https://developer.apple.com/support/upcoming-requirements/)
- [Política de revisión de App Store](https://developer.apple.com/app-store/review/guidelines/)
- [Privacidad de apps en App Store](https://developer.apple.com/app-store/app-privacy-details/)
