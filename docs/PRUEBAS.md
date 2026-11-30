# Pruebas y verificaciones

Última verificación registrada: 29 de noviembre de 2026.

## Backend

La suite se ejecutó con MySQL 8.0.46 y la cuenta de aplicación preparada por el script de instalación. Se usó una base independiente de los datos de la aplicación.

Resultado: **30 pruebas ejecutadas, 0 fallos, 0 errores y 0 omitidas**.

| Clase de prueba | Casos ejecutados | Cobertura principal |
| --- | --- | --- |
| `BackendColegioApplicationTests` | 1 | Carga del contexto |
| `AuthControllerTest` | 2 | Login, acceso por rol, credenciales incorrectas y usuario inactivo |
| `UsuarioControllerTest` | 2 | CRUD, DNI, roles, duplicados y ausencia de contraseña en respuestas |
| `AlumnoControllerTest` | 2 | Ficha, edición, baja, rol incorrecto, fecha futura y duplicados |
| `DocenteControllerTest` | 2 | Ficha, edición, baja, rol incorrecto y duplicados |
| `SeccionControllerTest` | 2 | CRUD, capacidad y registros inexistentes |
| `CursoControllerTest` | 2 | CRUD y validación de la sección |
| `MatriculaControllerTest` | 2 | Cupo, reactivación y validación de alumno y sección |
| `AsignacionControllerTest` | 2 | Varios docentes por curso, duplicados, reactivación y curso inactivo |
| `CalificacionControllerTest` | 5 | Límite de tres notas, promedio, rango 0–20, permisos y registros simultáneos |
| `RegistroAcademicoTest` | 8 | Registro y edición completos de ambos perfiles, validaciones, duplicados, rol y reversión ante fallo |

Los ocho casos de registro académico corresponden a cuatro pruebas parametrizadas, ejecutadas para alumno y docente.

### Alcance

Las pruebas utilizan Spring Boot Test y MockMvc. La clase de autenticación incluye la cadena de seguridad; las pruebas de los módulos desactivan los filtros HTTP y verifican sus controladores y servicios. Las comprobaciones de calificaciones establecen la sesión para probar los permisos del servicio.

La prueba concurrente parte de dos notas y envía dos registros simultáneos: uno devuelve 201, el otro 409, y el total permanece en tres. Las pruebas de reversión comprueban que un fallo al guardar la ficha no deje un usuario creado.

### Repetir la suite

Desde `backend_colegio`, con MySQL iniciado y permisos sobre `colegio_test`:

```bash
DB_NAME=colegio_test ./mvnw test
```

En Windows CMD:

```bat
set DB_NAME=colegio_test
mvnw.cmd test
```

El SQL completo de instalación, entregado por separado, incluye la preparación de la base de pruebas. Si la instalación se hizo con una versión anterior del script, debe ejecutarse nuevamente para crear esa base y conceder los permisos.

Los reportes se generan en `target/surefire-reports/`. Son resultados locales de compilación y no forman parte del código fuente.

## Frontend

Se comprobó la compilación mediante `npm run build`. La salida se generó correctamente, con una advertencia de optimización por SweetAlert2 como dependencia CommonJS.

No hay una suite automatizada del frontend configurada en `angular.json`. La compilación no sustituye la revisión de navegación, formularios y permisos en el navegador.

## Migración de datos y arranque

Se importó el respaldo convertido a MySQL y se compararon los datos de las nueve tablas con el respaldo de origen. Coincidieron los registros, identificadores, fechas y hashes de contraseñas.

| Tabla | Registros comprobados en la migración |
| --- | --- |
| rol | 3 |
| usuario | 17 |
| docente | 5 |
| alumno | 11 |
| seccion | 3 |
| curso | 9 |
| matricula | 11 |
| asignacion_curso | 9 |
| nota_curso | 16 |

Estas cantidades describen el respaldo migrado; pueden cambiar al utilizar la aplicación.

La API inició correctamente con la base MySQL local. Una petición HTTP sin token a `/api/usuarios` devolvió 401.

## Revisión funcional para la entrega

El recorrido completo de los tres roles en navegador y sus capturas aún debe completarse. Debe comprobar registro y edición de alumnos y docentes, cuentas existentes sin ficha, matrícula, asignación, notas, promedio, sesión vencida y accesos denegados.

El documento PDF de entrega debe incorporar los resultados disponibles y las evidencias obtenidas durante esa revisión.
