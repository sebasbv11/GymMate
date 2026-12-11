# Preparación de la versión Android

El APK de producción debe firmarse siempre con la misma clave para que las nuevas versiones puedan actualizar la aplicación. La clave y su contraseña son privadas: nunca se suben a Git, a un release ni se envían por chat. El equipo debe guardar copias cifradas y verificadas en un lugar seguro bajo su control. Perder la clave o la contraseña puede impedir publicar actualizaciones compatibles.

La firma local de este equipo está en `.gymmate-signing`, carpeta excluida de Git. El alias es `gymmate-release`. No incluir esa carpeta en el APK, el repositorio ni un paquete público.

Para compilar, configurar en el entorno local `GYMMATE_SIGNING_STORE_FILE`, `GYMMATE_SIGNING_STORE_PASSWORD`, `GYMMATE_SIGNING_KEY_ALIAS` y `GYMMATE_SIGNING_KEY_PASSWORD`, y ejecutar `gradlew.bat assembleRelease --no-configuration-cache`. Sin las cuatro variables, la compilación release no queda firmada. La opción `--no-configuration-cache` evita guardar los valores de firma en la caché de configuración de Gradle.

Antes de distribuir: verificar la firma con `apksigner verify --print-certs`, registrar las huellas de firma necesarias en Firebase, configurar App Check para el canal de distribución y probar el APK firmado con una cuenta distinta en otro dispositivo. Revisar acceso, IA, guardado de rutinas, cuotas y comportamiento sin conexión. El APK firmado no se considera listo para publicar hasta completar estas pruebas.

No desinstalar la versión de desarrollo para instalar la release sin antes respaldar y verificar cualquier dato local; Android no actualiza una app existente firmada con otra clave.
