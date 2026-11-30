# Backend colegio

API de gestión académica con Spring Boot 4, Java 21 y MySQL 8. El frontend Angular está en `../fronted-colegio`. No requiere Docker.

## Documentación

La documentación técnica está en `docs/`: [arquitectura](docs/ARQUITECTURA.md), [modelo de datos](docs/BASE_DATOS.md), [reglas de negocio](docs/REGLAS_NEGOCIO.md) y [pruebas](docs/PRUEBAS.md).

## Requisitos

- JDK 21 o superior.
- MySQL Server 8.0 o superior, iniciado en el puerto 3306.
- Acceso a MySQL desde la terminal o MySQL Workbench.

## Instalar y cargar los datos

El frontend se distribuye en otro repositorio. El SQL único y la guía de instalación con los accesos de la aplicación se entregan por WhatsApp, en el paquete `entrega-whatsapp.zip`.

Descomprime el paquete y sigue `INSTALACION.txt`. Allí se indica cómo ejecutar el único archivo `colegio.sql` con una cuenta administradora de MySQL e iniciar ambos proyectos. El SQL crea las bases, el usuario de conexión, las tablas y los datos. La base de la aplicación debe estar vacía o no existir. El SQL y las instrucciones privadas están excluidos de este repositorio.

## Ejecutar

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

En Windows:

```bat
mvnw.cmd spring-boot:run
```

La API queda en `http://localhost:8080`. Después inicia el frontend con `npm install` y `npm start` desde su propia carpeta.

Configuración predeterminada: MySQL en `localhost:3306`, base `colegio`, usuario y contraseña `colegio`. Se puede personalizar con variables de entorno o con la configuración de ejecución del IDE:

| Variable | Valor predeterminado | Uso |
| --- | --- | --- |
| `DB_HOST` | `localhost` | Servidor MySQL |
| `DB_PORT` | `3306` | Puerto MySQL |
| `DB_NAME` | `colegio` | Base de datos |
| `DB_USER` | `colegio` | Usuario MySQL |
| `DB_PASSWORD` | `colegio` | Contraseña MySQL |
| `DB_URL` | URL JDBC construida con host, puerto y base | Opcional; reemplaza la URL completa |
| `JWT_SECRET` | Clave de prueba local | Clave para firmar JWT |
| `JWT_EXPIRATION_MS` | `7200000` | Duración del token, en milisegundos |

Las variables se leen del entorno del proceso. Un archivo `.env` no se carga automáticamente.

Hibernate usa `ddl-auto=update`. Si no importas el respaldo, crea las tablas y los tres roles al arrancar, pero no crea una cuenta de administrador. Los accesos a las cuentas incluidas en el respaldo están en las instrucciones entregadas por separado.

El login es `POST /api/auth/login` con correo y contraseña. Las otras rutas requieren `Authorization: Bearer <token>`.

## Pruebas

Con MySQL iniciado y una base destinada a pruebas:

```bash
DB_NAME=colegio_test ./mvnw test
```

El SQL completo de instalación entregado por separado crea `colegio_test` y concede permisos a `colegio`. Si utilizas otra cuenta, concede esos permisos con tu administrador MySQL. En Windows configura `DB_NAME` en el IDE o usa `set DB_NAME=colegio_test` en CMD y ejecuta `mvnw.cmd test`. Las pruebas requieren MySQL real y comprueban también las transacciones y los registros simultáneos de notas.

## Registro y edición de perfiles

El frontend utiliza `POST /api/alumnos/registro` y `POST /api/docentes/registro` para crear una cuenta junto con su ficha. La edición completa usa `PUT /api/alumnos/{id}/registro` y `PUT /api/docentes/{id}/registro`. Cada operación se ejecuta dentro de una transacción y el servidor determina el rol.

Los endpoints originales con `idUsuario` permiten completar cuentas existentes sin ficha. Los contratos y permisos de cada recurso están en [Arquitectura y API REST](docs/ARQUITECTURA.md).

## Actualizar el respaldo para compartir

Desde `backend_colegio`, ejecuta:

```bash
mysqldump -h 127.0.0.1 -P 3306 -u colegio -p --default-character-set=utf8mb4 --single-transaction --quick --no-tablespaces --set-gtid-purged=OFF --skip-add-drop-table --skip-add-locks --skip-lock-tables --hex-blob --column-statistics=0 --result-file=colegio-nuevo.sql colegio
```

Ingresa la contraseña de conexión MySQL. `--result-file` guarda el archivo con la codificación de MySQL y permite usar el mismo comando en Windows y Linux.

El archivo contiene estructura y datos. No exporta las cuentas internas de MySQL: la cuenta de conexión se prepara con el SQL completo de instalación entregado por separado; las cuentas de la aplicación sí están incluidas en la tabla `usuario`.

Conserva el respaldo anterior y, tras comprobar el archivo nuevo, reemplaza `colegio.sql` para compartirlo con el equipo. El archivo está destinado a una base vacía y no incorpora instrucciones DROP TABLE. Cada computadora mantendrá su propia copia de los datos después de la importación.
