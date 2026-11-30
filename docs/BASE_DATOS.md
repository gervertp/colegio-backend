# Base de datos

Motor: MySQL 8 con tablas InnoDB y codificación utf8mb4. El esquema contiene nueve tablas y puede importarse desde `colegio.sql` o crearse mediante Hibernate con `ddl-auto=update`.

## Tipos

| Modelo original | MySQL / JPA |
| --- | --- |
| INTEGER PK | `INT AUTO_INCREMENT` / `Integer`, `GenerationType.IDENTITY` |
| VARCHAR(n) | `varchar(n)` |
| TEXT | `text` |
| BOOLEAN | `BIT(1)` / `Boolean` |
| DATE | `date` |
| TIMESTAMP | `DATETIME(6)` / `LocalDateTime` |
| NUMERIC(5,2) | `DECIMAL(5,2)` |

## rol

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_rol | INTEGER | PK |
| nombre_rol | VARCHAR(50) | único, no nulo |
| descripcion | TEXT | |

Valores: `ADMIN`, `DOCENTE`, `ALUMNO`.

## usuario

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_usuario | INTEGER | PK |
| dni | VARCHAR(8) | único, no nulo |
| nombre | VARCHAR(100) | no nulo |
| apellido | VARCHAR(100) | no nulo |
| email | VARCHAR(150) | único, no nulo |
| password_hash | VARCHAR(255) | no nulo, nunca en JSON de respuesta |
| estado | BIT(1) | no nulo |
| fecha_creacion | DATETIME(6) | no nulo |
| id_rol | INTEGER | FK a rol, no nulo |

## docente

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_docente | INTEGER | PK, autoincremental |
| id_usuario | INTEGER | FK a usuario, único, no nulo |
| codigo | VARCHAR(10) | único, no nulo; generado a partir del identificador |
| especialidad | VARCHAR(150) | |
| grado_academico | VARCHAR(100) | |
| telefono | VARCHAR(20) | |

## alumno

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_alumno | INTEGER | PK, autoincremental |
| id_usuario | INTEGER | FK a usuario, único, no nulo |
| codigo | VARCHAR(10) | único, no nulo; generado a partir del identificador |
| dni_apoderado | VARCHAR(8) | |
| telefono | VARCHAR(20) | |
| fecha_nacimiento | DATE | |

## seccion

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_seccion | INTEGER | PK |
| nombre_seccion | VARCHAR(50) | no nulo |
| nivel | VARCHAR(20) | no nulo; PRIMARIA o SECUNDARIA |
| periodo_academico | VARCHAR(20) | no nulo |
| capacidad_maxima | INTEGER | no nulo, mayor que cero |
| estado | BIT(1) | no nulo |

`periodo_academico` vive en la sección. La matrícula no tiene periodo propio.

## curso

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_curso | INTEGER | PK |
| id_seccion | INTEGER | FK a seccion, no nulo |
| nombre | VARCHAR(150) | no nulo |
| descripcion | TEXT | |
| estado | BIT(1) | no nulo |
| fecha_creacion | DATETIME(6) | no nulo |

## matricula

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_matricula | INTEGER | PK |
| id_alumno | INTEGER | FK a alumno, no nulo |
| id_seccion | INTEGER | FK a seccion, no nulo |
| fecha_matricula | DATE | no nulo |
| estado | BIT(1) | no nulo |

Restricción única compuesta: `(id_alumno, id_seccion)`.

## asignacion_curso

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_asignacion | INTEGER | PK |
| id_docente | INTEGER | FK a docente, no nulo |
| id_curso | INTEGER | FK a curso, no nulo |
| estado | BIT(1) | no nulo |
| fecha_asignacion | DATETIME(6) | no nulo |

Restricción única compuesta: `(id_docente, id_curso)`. No implica un solo docente por curso.

## nota_curso

| Columna | Tipo | Restricción |
| --- | --- | --- |
| id_nota | INTEGER | PK |
| id_curso | INTEGER | FK a curso, no nulo |
| id_alumno | INTEGER | FK a alumno, no nulo |
| nombre_evaluacion | VARCHAR(100) | no nulo |
| calificacion | NUMERIC(5,2) | no nulo |
| ponderacion | NUMERIC(5,2) | no nulo |
| fecha_registro | DATETIME(6) | no nulo |

El máximo de tres notas por alumno y curso se valida en servicio. Una restricción SQL de cantidad no cabe en una clave única simple. No hay columna `estado`.

## Relaciones

```text
rol 1──* usuario 1──0..1 docente
                 1──0..1 alumno

seccion 1──* curso 1──* asignacion_curso *──1 docente
        1──* matricula *──1 alumno

curso 1──* nota_curso *──1 alumno
```

- Un usuario puede no tener ficha, como ocurre con un administrador. Los servicios impiden que una misma cuenta tenga ficha de alumno y docente a la vez.
- El curso se ofrece dentro de una sección.
- La matrícula habilita al alumno para todos los cursos de esa sección.
- La nota exige alumno y curso. La regla de matrícula se comprueba en servicio: el alumno debe estar matriculado en `curso.id_seccion`.

## Reglas aplicadas por los servicios

- Tope de tres notas por alumno y curso, con bloqueo de la fila del curso durante el registro.
- Cupo de la sección.
- Coherencia entre rol y perfil (alumno o docente).
- Docente autorizado solo sobre sus asignaciones.
- Alumno consultando solo sus datos.
- Promedio. No hay columna ni tabla de promedio; se calcula al consultar.

## Riesgos de `ddl-auto=update`

- No revierte columnas ni renombra con seguridad. Un cambio de nombre crea otra columna y conserva la anterior.
- Las claves únicas deben declararse en las entidades desde el primer arranque. Agregarlas después puede fallar si ya hay duplicados.
- El esquema de desarrollo y el de otro equipo pueden divergir.
- No sustituye un script final si el docente pide el SQL de creación.

## Importación y respaldos

`colegio.sql`, entregado por WhatsApp y excluido del repositorio, contiene el esquema y los datos exportados de MySQL. Debe importarse en una base vacía antes del primer arranque. Los identificadores y hashes BCrypt se conservan; los nuevos registros utilizan AUTO_INCREMENT.

El mismo archivo crea las bases locales, selecciona la base de la aplicación y concede permisos al usuario del proyecto. Se ejecuta con una cuenta administradora de MySQL. Los archivos de PostgreSQL de `../backups/` son históricos y no se utilizan en la ejecución actual.

La configuración predeterminada usa `localhost:3306`, base `colegio`. Las instrucciones completas están en el [README del backend](../README.md).
