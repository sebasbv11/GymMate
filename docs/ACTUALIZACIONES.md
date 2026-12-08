# Actualizaciones opcionales

GymMate consulta las publicaciones públicas de GitHub al abrirse. Si encuentra una publicación con una etiqueta `gymmate-vN`, donde `N` es mayor que el `versionCode` instalado, y contiene el archivo `GymMate-prueba.apk`, ofrece abrir su página. Se incluye tanto publicaciones normales como versiones de prueba. Si no hay conexión, la app continúa funcionando sin aviso.

Para publicar una actualización: aumentar `versionCode` y `versionName` en `app/build.gradle.kts`, generar un APK firmado con la misma clave compatible, crear una publicación de GitHub con etiqueta `gymmate-v` seguida del nuevo `versionCode` (por ejemplo, `gymmate-v3`) y adjuntar el APK con el nombre exacto `GymMate-prueba.apk`. No publicar la etiqueta hasta que el APK esté listo. GitHub consulta hasta 100 publicaciones recientes.

La versión 1.0 ya distribuida no comprobará actualizaciones por sí sola: sus usuarios deberán instalar manualmente esta versión una primera vez. La instalación requiere confirmación en Android. Conservar la clave de firma; una firma distinta puede obligar a desinstalar la aplicación y perder datos locales.
