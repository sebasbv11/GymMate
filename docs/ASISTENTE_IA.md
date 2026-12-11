# Asistente de entrenamiento

La pantalla de rutinas permite abrir el asistente para conversar sobre el catálogo o preparar una sesión. La propuesta debe revisarse y confirmarse antes de guardarla en la cuenta. Se necesita conexión y una cuenta registrada.

La aplicación envía las consultas a un Worker de Cloudflare, que verifica el token de Firebase Authentication y el token de App Check antes de consultar Gemini. El Worker guarda en Cloudflare D1 el identificador de cuenta, la fecha y el número de intentos; no guarda el contenido del chat. El límite es de 10 intentos diarios por cuenta y se reinicia a medianoche de Ecuador continental (UTC-5). Un intento que llega al proveedor puede descontarse aunque la respuesta falle. El límite no impide que una persona cree otras cuentas.

Si una propuesta no coincide con el grupo muscular solicitado, el servicio puede volver a consultar Gemini una vez para corregirla. Esto cuenta como un intento para la persona, aunque puede consumir dos llamadas de la cuota del proveedor.

## Administración del asistente

En Cloudflare, entrar a Workers y D1 y abrir la base `gymmate-assistant`. Los controles requieren acceso de administrador a esa cuenta. En la consola SQL:

- Apagar para todos: `UPDATE settings SET enabled = 0 WHERE id = 1;`
- Encender para todos: `UPDATE settings SET enabled = 1 WHERE id = 1;`
- Bloquear una cuenta: `INSERT INTO users (uid, enabled) VALUES ('UID_DE_FIREBASE', 0) ON CONFLICT(uid) DO UPDATE SET enabled = 0;`
- Habilitar una cuenta: `INSERT INTO users (uid, enabled) VALUES ('UID_DE_FIREBASE', 1) ON CONFLICT(uid) DO UPDATE SET enabled = 1;`

Obtener el UID exacto en Firebase Authentication y reemplazar únicamente `UID_DE_FIREBASE`; no usar el correo como UID. La base conserva los contadores hasta que se eliminen administrativamente. No compartir las credenciales de Cloudflare ni la clave de Gemini.

## Configuración de Firebase

1. En el proyecto Firebase vinculado, comprobar la disponibilidad y la cuota de Gemini Developer API para el modelo `gemini-3.5-flash-lite`. La clave del Worker se guarda como secreto en Cloudflare y está restringida a esa API.
2. Configurar App Check para Android con Play Integrity y registrar la aplicación y sus huellas de firma según la documentación de Firebase. El Worker verifica el token de App Check en cada solicitud. Revisar por separado el impacto antes de aplicar restricciones a otros servicios existentes.
3. Para ejecutar una compilación debug, arrancar la aplicación y registrar el token generado por el proveedor de depuración en la consola App Check. Ese token es secreto: no incluirlo en commits, capturas ni mensajes. La compilación release usa Play Integrity.
4. Comprobar el acceso con una cuenta real, crear una propuesta y guardarla; verificar que aparezca de nuevo al abrir la cuenta. Probar también el fallo de conexión y la cuota agotada.

La conversación permanece en memoria mientras se usa la pantalla; no se guarda intencionadamente en Firestore ni en D1. Los mensajes y el catálogo pasan por Cloudflare y se envían a Gemini. El nivel gratuito puede permitir que Google use el contenido para mejorar sus productos, por lo que no se deben introducir datos sensibles. La detección de referencias a salud por palabras es limitada y no sustituye una evaluación profesional.

El acceso antiguo por Firebase AI Logic está deshabilitado en este proyecto para evitar saltarse el contador del Worker. Las versiones anteriores de GymMate que llamaban directamente a Firebase AI Logic necesitan actualizarse. No volver a activar esa API sin añadir una protección equivalente contra llamadas que evadan el límite.

Referencias: https://firebase.google.com/docs/ai-logic/get-started y https://firebase.google.com/docs/app-check/android/play-integrity-provider
