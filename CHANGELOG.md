# Registro de cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/). Cada entrada indica el issue que la origina. El número `#N` es el del plan de migración, el mismo que aparece entre corchetes en el título de cada issue de GitHub (por ejemplo `[21]`).

## [Sin publicar] · 2026-12-15

Migración de la aplicación de 2012 (Java 6, JSF 2.1, Tomcat 7) a Java 17, Jakarta EE 10 y GlassFish 7, y extensión con roles mediante Jakarta Security.

### Agregado
- **Roles `ADMIN` y `CLIENTE` con Jakarta Security** (Fase 3): el rol sale de `usuario.rol` y reemplaza a la columna `tipo`. Sustituye al issue 17 (#25).
- **Autenticación con Jakarta Security**: `@DatabaseIdentityStoreDefinition` sobre el pool `jdbc/tiendasw` y un `HttpAuthenticationMechanism` propio con `@AutoApplySession` en `modelo/seguridad/`, invocado desde el login con `SecurityContext.authenticate()` para conservar el formulario JSF con sus validadores. Se puede entrar con un usuario de cada rol (#26).
- **Control de acceso a la edición de artículos**: `security-constraint` para `articuloEdicion.xhtml` en `web.xml`, roles `ADMIN` y `CLIENTE` declarados y mapeados en `glassfish-web.xml`, y verificación del rol también al guardar (`EdicionArticulo`). Un anónimo es enviado al login, un cliente recibe 403 y el administrador accede. Sustituye al issue 18 (#27).
- **Contraseñas con hash PBKDF2** (SHA-256, 210 000 iteraciones, sal aleatoria). `script/HashPassword.java` genera el hash de una contraseña (#25).
- **Registro de clientes**: bean `RegistroCliente` con validación de campos, confirmación de contraseña y mensajes de error; enlace *Registro* en el menú; el login muestra mensajes (#19).
- `script/migracion_roles.sql`: migra una base existente de `tipo` a `rol` y de contraseñas en texto plano a hash (#25).
- `script/configurar_glassfish.sh`: crea el pool JDBC `tiendaswPool` y el recurso `jdbc/tiendasw` (#16).
- `pom.xml` de Maven con `release 17` y driver PostgreSQL 42.7.4 (#3, #4).
- Informe previo de migración y plan en 29 issues con prioridad, esfuerzo y dependencias (Fase 1).
- `README.md` con requisitos, base de datos, compilación, despliegue en GlassFish y credenciales de prueba (#24).
- `CHECKLIST.md`: checklist de verificación de la Fase 2 con casos positivos y negativos (#28).
- `CHANGELOG.md` con una entrada por cada issue cerrado (#29).

### Cambiado
- Build de Ant/NetBeans a Maven; el código pasa a `src/main/java` y `src/main/webapp` (#3).
- Mojarra 2.1.1, JSTL 1.1.2 y driver PostgreSQL 9.1 reemplazados por las APIs de Jakarta EE 10 de GlassFish 7 y el driver 42.7.4 (#4, #7).
- `javax.faces.*` y `javax.servlet.*` pasan a `jakarta.*` (#9).
- Managed beans (`@ManagedBean`) reemplazados por CDI (`@Named` con `@RequestScoped` y `@SessionScoped`) (#10).
- Namespaces XHTML y descriptores (`web.xml`, `faces-config.xml`) actualizados a Jakarta EE 10; se agrega `beans.xml` (#8, #11).
- `AccesoDatos` obtiene las conexiones de un pool JDBC del servidor por JNDI. Ya no contiene URL, usuario ni contraseña; el driver se mueve a `domain1/lib` y sale del WAR (#16).
- `usuario`: la columna `tipo` se sustituye por `rol` (`ADMIN` o `CLIENTE`) y `psswd` pasa de `varchar(12)` a `varchar(255)` para el hash. `llenado.sql` ya trae las contraseñas con hash (#25).
- `Identificado` y `LoginJB` leen y establecen la identidad mediante `SecurityContext` en lugar de comparar contraseñas en texto plano (#25).

### Corregido
- **Inyección SQL**: `Usuario`, `Cliente` y `Articulo` usan `PreparedStatement` con parámetros; ya no hay SQL concatenado. Los apóstrofes en nombres y descripciones se guardan correctamente (#15).
- `Cliente.insertar` estaba roto (`tipo=1` dentro de `VALUES` y 8 valores para 7 columnas); ahora inserta usuario y cliente en una sola transacción (#15, #19).
- Patrón de fecha `YYYY` a `yyyy`, zona horaria explícita (`America/Mexico_City`) y eliminación de la compensación de +1 día al modificar (#13).
- Rutas de imágenes relativas que fallaban bajo `/faces/` (`Strategy not found for viewId`) (#12).
- Al modificar un artículo se mostraba el de una edición anterior no guardada: el bean ahora descarta el artículo en sesión al elegir cada operación (#12).
- No se podía modificar un artículo con existencia 0 (#12).
- APIs deprecadas eliminadas: constructores de wrappers, `Class.newInstance`, `finalize` (#5).
- `llenado.sql`: la clave del cliente de prueba (`opp`) no coincidía con la de `usuario` (`opp026`), por lo que ese cliente no podía iniciar sesión (#2).

### Eliminado
- Binarios generados (`build/`, `dist/`, `.class`, `target/`), `nbproject/` y archivos de IDE (#1).
- `FiltroAcceso`: filtro de acceso que nunca estuvo registrado y queda sustituido por Jakarta Security (#27).
- `Usuario.buscarCvePwd` y `Cliente.buscarCvePwd`: comparaban la contraseña en texto plano (#25).

### Pendiente
- Pasar la base a UTF-8 y el precio a `numeric` (#21).
- Limpieza de plantillas: `${}` a `#{}`, `class` a `styleClass`, y los dos avisos `SEVERE` al abrir el login por `rendered` dentro de `f:validateLength` (#12).
- Reglas de navegación para los resultados `failure` y `error` en `faces-config.xml`: hoy un fallo de guardado deja un aviso naranja de Faces (#12).
- Traducir al español los mensajes de validación de JSF.
- Checklist de verificación final en GlassFish (#14).
