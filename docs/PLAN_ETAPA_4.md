# GymMate: plan de trabajo para la etapa 4

Fecha de elaboración: 22 de noviembre de 2026. Este archivo es una guía de trabajo, no una afirmación de que las tareas pendientes ya estén implementadas.

## Avances del 6 de diciembre de 2026

- Se preparó la consulta de los primeros 100 registros de la API pública de wger, filtrando las traducciones en español. Se mantienen los ejercicios locales si falla la consulta; el detalle muestra créditos y permite buscar videos en YouTube. La disponibilidad de imágenes y traducciones depende de cada ejercicio. Los videos de búsqueda no están seleccionados ni verificados por el equipo.
- Inicio utiliza los totales de sesiones que ya alimentan Progreso. Se añadió la eliminación de rutinas personales con confirmación; las rutinas de ejemplo no se pueden eliminar. Las copias editadas de ejemplos conservan su ID de ejemplo y tampoco se pueden eliminar.
- Las reglas se validaron en un proyecto de demostración del emulador con pruebas de propietarios, acceso no autorizado, validación y protección de ejemplos. Se publicaron en el proyecto Firebase con autorización del usuario.
- En un Redmi se verificó la carga del catálogo, la búsqueda, una imagen y la apertura de resultados en YouTube; también se creó y eliminó una rutina temporal, verificando su ausencia tras reiniciar. Con autorización se registró la sesión `PruebaSesionGymMate`: se comprobó el resumen, su persistencia al reiniciar y los totales de Inicio y Progreso. Se eliminó la rutina temporal y se confirmó que la sesión permaneció en el historial. El paquete de pruebas instrumentadas no se pudo instalar porque el dispositivo rechazó la instalación.
- Pruebas del emulador: `firebase emulators:exec --only firestore --project demo-gymmate "node tests/firestore-rules.test.cjs"`. No utilizar este proyecto de demostración para datos reales.

## Objetivo

Finalizar la aplicación conforme a su propuesta y demostrar una fuente de datos real, operaciones CRUD, arquitectura por capas, trabajo asíncrono y protección de los datos. Mantener Kotlin, Jetpack Compose, Material 3, repositorios y Hilt. Coordinar las decisiones y los cambios de archivos compartidos con el equipo.

## Punto de partida

- Firebase Authentication permite acceso por correo y contraseña o Google y solicitud de recuperación de contraseña. Las pruebas completas de estos flujos siguen pendientes.
- Firestore almacena rutinas y sesiones por usuario. Los repositorios exponen flujos y utilizan `Dispatchers.IO` para escrituras; se requiere comprobar el comportamiento integral y los errores.
- Las rutinas incluyen ejemplos locales. El catálogo de ejercicios sigue siendo local y simulado; la pantalla de detalle todavía indica que el video está pendiente.
- El repositorio de rutinas permite consultar y guardar, pero todavía no ofrece eliminación. El de entrenamientos permite consultar y guardar sesiones. Las reglas actuales no permiten borrar documentos.
- El historial y el progreso leen las sesiones. En la última revisión del Redmi la cuenta no tenía sesiones: falta comprobar una sesión real guardada de principio a fin.
- La pantalla de inicio todavía presenta un resumen identificado como ejemplo. Parte de la configuración también está identificada como demostración.
- La migración a Hilt está en la rama `feature/integracion-autenticacion`; comprobar su integración en la rama principal antes de iniciar trabajo nuevo.

## Orden recomendado

### 1. Acordar y delimitar las funcionalidades

- [ ] Revisar la propuesta y las pantallas originales; decidir qué datos deben poder crear, consultar, editar y eliminar los usuarios. La rúbrica solicita CRUD, sin indicar que cada colección deba admitir todas las operaciones.
- [ ] Definir si las sesiones registradas podrán eliminarse o modificarse, y cómo afectará esto al progreso. No modificar una sesión histórica solo para completar una lista de operaciones.
- [ ] Acordar la conducta al eliminar una rutina inicial de ejemplo: distinguirla de las rutinas personales y evitar que reaparezca inesperadamente. Definir si se oculta por usuario o si solo se permite eliminar rutinas propias.
- [ ] Definir reglas para confirmar eliminaciones y qué sucede al volver atrás o perder conexión. Mantener el aviso de sincronización sin conexión como trabajo pendiente hasta que se implemente.

### 2. Completar rutinas y sesiones

- [ ] Verificar creación, consulta y edición de rutinas personales, con datos válidos y mensajes claros.
- [ ] Implementar y probar la eliminación de rutinas cuando se haya acordado su comportamiento. Actualizar interfaz, contratos, repositorio, reglas y pruebas; solicitar confirmación antes de borrar.
- [x] Probar la sesión de entrenamiento desde el inicio hasta el guardado: cerrar y volver a abrir la aplicación y comprobar que historial y progreso presentan el resultado correcto (Redmi, 6 de diciembre de 2026).
- [ ] Si se acuerda eliminar sesiones, implementarlo de forma segura y comprobar que los indicadores de progreso se actualicen. Si se necesita corregir una sesión, definir primero qué campos son editables y sus validaciones.
- [ ] Mantener identificadores estables y comprobar que un reintento no duplique sesiones. Verificar que los datos de una cuenta no aparezcan en otra.

### 3. Seguridad y modelo de Firestore

- [ ] Revisar las reglas actuales y probar con dos cuentas: cada usuario debe acceder solo a sus propios datos. Comprobar lecturas, creación, actualización y los borrados que se autoricen, incluidos intentos denegados.
- [ ] Revisar los límites y la validación de datos. Actualmente se guarda contenido serializado en el campo de texto `data`; evaluar campos estructurados si se necesita validación más precisa, consultas o mantenimiento más sencillo.
- [ ] Si se cambia el formato de los datos, diseñar y probar una migración compatible con la información existente antes de aplicarla. No borrar datos reales durante las pruebas.
- [ ] Mantener contraseñas, tokens, claves privadas y configuración sensible fuera del repositorio. Revisar la configuración del cliente, las restricciones de claves y las reglas de acceso; no tratar una clave de configuración de Firebase como la única barrera de seguridad.
- [ ] Ejecutar pruebas de reglas en un entorno de prueba o emulador cuando sea viable y registrar resultados verificables antes de publicar cambios.

### 4. Conexión, errores y experiencia

- [ ] Comprobar carga, guardado, errores y reintentos con conexión y sin ella; explicar al usuario cuándo una operación sigue pendiente y cuándo fue confirmada.
- [ ] Revisar la caché disponible de Firestore en Android y probar su comportamiento real para este proyecto antes de decidir si hace falta otra base de datos local. La caché no sustituye por sí sola una política de sincronización ni garantiza que una escritura ya esté confirmada en el servidor.
- [ ] Sustituir las cifras de ejemplo del inicio por estadísticas reales cuando se haya definido su cálculo, o mantenerlas identificadas como ejemplo hasta completarlo.
- [ ] Revisar las opciones de demostración de configuración y decidir cuáles implementar o retirar. Conservar confirmaciones y modos de apariencia existentes.
- [ ] Probar textos ampliados, orientación horizontal y modos claro y oscuro; revisar las diez heurísticas sin afirmar una certificación de accesibilidad. No activar TalkBack durante esta revisión por indicación del usuario.

### 5. Catálogo, imágenes y videos

El usuario prefiere explorar una API de ejercicios y videos de YouTube. La elección del proveedor sigue pendiente: revisar condiciones actuales, idioma, fiabilidad, límites de uso, permisos de imágenes y costos antes de integrarlo. Una API externa también puede tener costos o límites; no asumir que es gratuita sin condiciones.

- [ ] Comparar proveedores de ejercicios: cobertura, nombres e instrucciones en español, imágenes o animaciones disponibles, atribución, licencias, uso comercial, límites y disponibilidad. Una animación GIF no equivale a un video explicativo.
- [ ] Evaluar la [API gratuita de ExerciseDB](https://oss.exercisedb.dev/docs) como candidata, verificando sus condiciones vigentes y si su uso no comercial se ajusta al proyecto. No comprometer al equipo con un proveedor antes de la evaluación.
- [ ] Decidir cómo asociar cada ejercicio con un video pertinente y autorizado. Se puede abrir un enlace de YouTube o evaluar su [reproductor integrado para Android](https://developers.google.com/youtube/android); definir comportamiento si el video no existe, es privado o no hay internet.
- [ ] Diseñar la integración mediante `ExerciseRepository`, ViewModels y Hilt, sin que las pantallas dependan directamente de la API. Incluir estados de carga, vacío y error y evitar exponer secretos dentro de la app.
- [ ] Si se usa una API que exige una clave secreta, evaluar un intermediario seguro; `BuildConfig` o un archivo incluido en el APK no ocultan secretos al usuario. No incorporar claves antes de revisar las condiciones.
- [ ] Valorar traducciones, búsqueda, filtros, imágenes alternativas, uso de datos móviles y caché conforme a la licencia. Verificar que los ejercicios elegidos sigan funcionando en rutinas y entrenamientos existentes.
- [ ] Alternativa opcional: alojar un catálogo propio en Firestore. No está decidida. Antes de elegirla, estimar lecturas, almacenamiento, tráfico y cuotas reales; usar el mismo proyecto no implica necesariamente un costo adicional inmediato ni garantiza que sea gratis.
- [ ] Si se plantea subir archivos a Cloud Storage for Firebase, verificar la [facturación y los requisitos vigentes](https://firebase.google.com/docs/storage/android/start): actualmente exige el plan Blaze. No habilitar facturación ni contratar servicios sin autorización.

### 6. Verificación final y entrega

- [ ] Compilar y ejecutar pruebas unitarias; probar en dispositivo la navegación, los formularios, Google, recuperación de contraseña, rutinas, entrenamiento, historial y progreso. Distinguir pruebas compiladas de pruebas realmente ejecutadas.
- [ ] Probar errores, dos usuarios, conexión interrumpida y acceso a datos existentes. Registrar resultados y limitaciones sin inventar capturas ni pruebas.
- [ ] Revisar que el trabajo de todos los integrantes esté reflejado en el mismo repositorio; coordinar cambios compartidos e integración de ramas.
- [ ] Para el Word de la etapa 4, conservar las etapas anteriores, justificar cambios de diseño o funciones, incluir la URL del repositorio, dos o tres capturas del código y dos o tres capturas de la aplicación finalizada. Cada integrante debe subir su documento según la guía.
- [ ] Revisar que la descripción y las capturas representen el código y los servicios realmente implementados en el momento de la entrega.

## Pendientes de decisión

1. Alcance del borrado y la edición de rutinas y sesiones, especialmente para rutinas de ejemplo.
2. Proveedor del catálogo, licencia, idioma, límites y presupuesto; selección y permisos de videos.
3. Modelo de datos futuro y necesidad de migrar los registros existentes.
4. Distribución del trabajo entre integrantes y fecha de revisión conjunta.

## Referencias

- Guía académica: `Trabajo Autónomo - 0.5 punto - Etapa 4 - Funcionalidad completa.docx`, proporcionada por el equipo.
- [Arquitectura de aplicaciones Android](https://developer.android.com/topic/architecture).
- [Firestore: datos sin conexión](https://firebase.google.com/docs/firestore/manage-data/enable-offline).
- [Reglas de seguridad de Firestore](https://firebase.google.com/docs/firestore/security/get-started).
- [Precios de Firebase](https://firebase.google.com/pricing).
