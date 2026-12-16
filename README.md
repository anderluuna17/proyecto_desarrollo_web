# proyectoUII · SOFT W-LEARN

Tienda de software en línea (catálogo, login con roles, registro de clientes, alta/modificación/baja de artículos) hecha con JavaServer Faces y PostgreSQL.

Proyecto original de 2012 (Java 6, JSF 2.1, Tomcat 7, NetBeans/Ant) migrado a **Java 17, Jakarta EE 10 y GlassFish 7**, con autenticación por roles mediante **Jakarta Security**. Los cambios están en [CHANGELOG.md](CHANGELOG.md).

## Requisitos

| Herramienta | Versión | Notas |
|---|---|---|
| JDK | 17 | Compilación con `release 17` |
| Maven | 3.9 o superior | |
| Eclipse GlassFish | 7.0.x o 7.1 (Jakarta EE 10) | GlassFish 8 requiere Java 21: no usarlo |
| PostgreSQL | 14 o superior | |
| Git | cualquiera | |

Comprueba que `java -version` responde 17: GlassFish usa el `java` del `PATH` (o `JAVA_HOME`).

## 1. Base de datos

Los scripts están en `script/` y están guardados en **LATIN1**, por lo que la base se crea en esa codificación y se carga con el mismo cliente.

```bash
# Crear la base (como superusuario de PostgreSQL; con Homebrew en macOS el
# superusuario suele ser tu usuario del sistema: ajusta -U si "postgres" no existe)
createdb -U postgres -T template0 -E LATIN1 --locale=C tiendasw

# Tablas y usuario de aplicación (usrtiendasw)
psql -U postgres -d tiendasw -v ON_ERROR_STOP=1 -f script/creacion.sql

# Datos de prueba (artículos y usuarios; las contraseñas ya van con hash)
PGCLIENTENCODING=LATIN1 psql -U postgres -d tiendasw -v ON_ERROR_STOP=1 -f script/llenado.sql
```

**Si ya tenías una base creada con la versión anterior** (tabla `usuario` con la columna `tipo` y contraseñas en texto plano), no la rehagas: haz un respaldo y migra.

```bash
pg_dump -U postgres tiendasw > respaldo.sql
psql -U postgres -d tiendasw -f script/migracion_roles.sql
```

La migración cambia `tipo` por `rol` (`ADMIN` o `CLIENTE`) y pone hash a `admin` y `opp026` (contraseña `123456`). Cualquier otro usuario con contraseña en texto plano debe volver a registrarse en la aplicación, o se le genera el hash con `java script/HashPassword.java <contraseña>` y se actualiza con un `UPDATE`.

## 2. Compilación

```bash
cd proyectoUII
mvn clean package
```

Genera `proyectoUII/target/proyectoUII.war` y deja el driver de PostgreSQL en el repositorio local de Maven (`~/.m2`), que se usa en el paso siguiente.

## 3. Servidor: driver y pool de conexiones

La aplicación **no lleva URL ni contraseña de base de datos en el código**: usa un recurso JDBC de GlassFish con nombre JNDI `jdbc/tiendasw`. El driver de PostgreSQL vive en el servidor (`domain1/lib`), no dentro del WAR.

Con el paso 2 hecho, el driver ya está en `~/.m2`. Desde la raíz del repositorio:

```bash
DRIVER_JAR=~/.m2/repository/org/postgresql/postgresql/42.7.4/postgresql-42.7.4.jar \
GLASSFISH_HOME=<ruta a glassfish7> \
./script/configurar_glassfish.sh        # pide la contraseña del usuario usrtiendasw

<GLASSFISH_HOME>/bin/asadmin restart-domain   # necesario la primera vez, para cargar el driver
<GLASSFISH_HOME>/bin/asadmin ping-connection-pool tiendaswPool   # debe responder "executed successfully"
```

El script crea el pool `tiendaswPool` y el recurso `jdbc/tiendasw`. Si PostgreSQL no está en `localhost:5432` o el usuario es otro, se ajusta con las variables `DB_HOST`, `DB_PORT`, `DB_NAME` y `DB_USER` (ver el encabezado del script).

## 4. Despliegue

```bash
<GLASSFISH_HOME>/bin/asadmin start-domain
<GLASSFISH_HOME>/bin/asadmin deploy --force=true --contextroot proyectoUII proyectoUII/target/proyectoUII.war
```

Abrir <http://localhost:8080/proyectoUII/faces/index.xhtml> e iniciar sesión con las credenciales de abajo. La consola de administración de GlassFish está en <http://localhost:4848> (no es la aplicación).

## Credenciales de prueba

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| `admin` | `123456` | `ADMIN` | Ver el catálogo y agregar, modificar y eliminar artículos |
| `opp026` | `123456` | `CLIENTE` | Ver el catálogo y comprar; no accede a la edición de artículos |

Además, cualquier persona puede crear una cuenta de cliente desde **Registro**. Estas credenciales son solo para pruebas.

## Seguridad

- **Roles:** Jakarta Security con un `IdentityStore` de base de datos (`modelo/seguridad/`). El rol sale de la columna `usuario.rol`.
- **Contraseñas:** se guardan con hash PBKDF2 (SHA-256, 210 000 iteraciones, sal aleatoria). Nunca en texto plano.
- **Edición de artículos:** solo el rol `ADMIN`. Se exige en tres capas: la URL (`web.xml`), las páginas (`oIdentificado.administrador`) y el guardado (`EdicionArticulo`).
- **SQL:** todas las consultas usan `PreparedStatement`; no hay SQL concatenado.
- **Credenciales de base de datos:** viven en el pool de GlassFish, no en el repositorio.

## Pantallas y flujos para verificar

1. Inicio (`index.xhtml`) sin sesión.
2. Registro de un cliente nuevo e inicio de sesión con esa cuenta.
3. Login y logout como administrador y como cliente. Una contraseña incorrecta muestra un mensaje.
4. Catálogo (`consultarCatalogo.xhtml`) como anónimo, cliente y administrador: solo el administrador ve Agregar, Modificar y Eliminar.
5. Administrador: agregar, modificar y eliminar (baja lógica) un artículo. Probar un nombre con apóstrofe, por ejemplo `O'Reilly`.
6. Cliente: abrir `/proyectoUII/faces/articuloEdicion.xhtml` debe dar error 403; sin sesión redirige al login.

## Estructura del repositorio

```
├── proyectoUII/
│   ├── pom.xml
│   └── src/main/
│       ├── java/modelo/         # modelo, acceso a datos, beans (jbs), validadores, seguridad
│       └── webapp/              # páginas XHTML, plantillas, CSS, imágenes, WEB-INF
└── script/
    ├── creacion.sql             # esquema
    ├── llenado.sql              # datos de prueba (contraseñas con hash)
    ├── migracion_roles.sql      # migra una base existente a roles y hashes
    ├── configurar_glassfish.sh  # crea el pool JDBC jdbc/tiendasw
    └── HashPassword.java        # genera el hash de una contraseña
```

## Limitaciones conocidas

- La base sigue en LATIN1 y el precio es `real`: pendiente pasar a UTF-8 y `numeric`.
- Quedan pendientes de limpieza en las plantillas: expresiones `${}` por `#{}`, el atributo `class` por `styleClass` y dos avisos `SEVERE` en el log al abrir el login (`rendered` dentro de `f:validateLength`). No afectan al funcionamiento.
- Algunos mensajes de validación de JSF salen en inglés.

## Estado por fase

| Fase | Contenido | Estado |
|---|---|---|
| 1 | Informe previo y plan en issues de GitHub | Entregado |
| 2 | Migración a Java 17, Jakarta EE y CDI sobre GlassFish 7 | Hecha; quedan los pendientes de limpieza anteriores |
| 3 | Extensión funcional: roles con Jakarta Security | Hecha |
| 4 | README y changelog | Este archivo y `CHANGELOG.md` |

## Créditos

 Migración y extensión: Ander Arturo Luna Díaz.
