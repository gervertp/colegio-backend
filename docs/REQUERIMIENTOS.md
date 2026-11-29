# Requerimientos del sistema

Sistema de gestión académica para el curso Desarrollo de Interfaces 3. Incluye una SPA Angular, autenticación JWT, acceso por roles y consumo de una API REST.

## Roles

| Rol | Funciones |
| --- | --- |
| ADMIN | Administrar usuarios y estructura académica, registrar alumnos y docentes, gestionar matrículas y asignaciones y consultar cantidades generales |
| DOCENTE | Consultar sus cursos y alumnos, gestionar calificaciones y consultar promedios |
| ALUMNO | Consultar sus cursos, notas y promedios |

## Requerimientos funcionales

| Código | Requerimiento |
| --- | --- |
| RF-01 | Iniciar sesión mediante correo y contraseña y recibir un JWT |
| RF-02 | Rechazar credenciales incorrectas y cuentas inactivas |
| RF-03 | Cerrar sesión y controlar el vencimiento de la sesión |
| RF-04 | Redirigir al usuario según su rol y restringir la navegación |
| RF-05 | Gestionar usuarios, sus datos, contraseñas y estado |
| RF-06 | Registrar y editar la cuenta y ficha de un alumno en una misma operación |
| RF-07 | Registrar y editar la cuenta y ficha de un docente en una misma operación |
| RF-08 | Completar fichas para cuentas existentes sin duplicar usuarios |
| RF-09 | Gestionar secciones, niveles, periodos académicos y capacidad |
| RF-10 | Gestionar cursos vinculados a una sección |
| RF-11 | Matricular alumnos, comprobar cupo y reactivar matrículas existentes |
| RF-12 | Asignar docentes a cursos y reactivar asignaciones existentes |
| RF-13 | Mostrar cantidades de registros de los módulos administrativos |
| RF-14 | Limitar al docente a la consulta de sus cursos y alumnos |
| RF-15 | Crear, consultar, editar y eliminar calificaciones de los cursos asignados |
| RF-16 | Limitar las notas a tres por alumno y curso y validar el rango de 0 a 20 |
| RF-17 | Calcular el promedio ponderado de las notas registradas |
| RF-18 | Limitar al alumno a sus cursos, calificaciones y promedios |
| RF-19 | Buscar y paginar los listados desde la interfaz |
| RF-20 | Mostrar mensajes de validación y errores HTTP |

## Requerimientos técnicos

| Código | Requerimiento e implementación |
| --- | --- |
| RT-01 | Angular 22 con componentes standalone, modelos, servicios y funcionalidades separadas |
| RT-02 | Formularios reactivos con validación en cliente y servidor |
| RT-03 | Rutas públicas, privadas, anidadas y parametrizadas, con carga diferida y página 404 |
| RT-04 | AuthGuard, RoleGuard y LoginGuard, con acceso denegado y redirección por rol |
| RT-05 | HttpClient y Observables; servicios separados por entidad con GET, POST, PUT y DELETE |
| RT-06 | Interceptor JWT y tratamiento centralizado de errores de autenticación |
| RT-07 | Pipes propios para notas y paginación, y directiva para resaltar calificaciones |
| RT-08 | Spring Boot 4.2.0, compilación para Java 21, Maven y MySQL 8 |
| RT-09 | Monolito modular con DTO, servicios, entidades y repositorios JPA |
| RT-10 | BCrypt para contraseñas y autorización del backend por rol y recurso |
| RT-11 | Nueve tablas con claves foráneas y restricciones de unicidad |
| RT-12 | Transacciones para operaciones compuestas y registro simultáneo de notas |
| RT-13 | Respuestas de error consistentes y CORS para Angular local |
| RT-14 | Ejecución local sin Docker, con configuración en application.properties y sustitución por variables de entorno |

La interfaz utiliza Bootstrap 5.3. Hibernate crea o actualiza el esquema mediante `ddl-auto=update`. La base incluye códigos de alumno y docente y el nivel de la sección.

## Entregables

- Código del frontend y backend, y respaldo SQL de MySQL.
- README de instalación y ejecución.
- Documento PDF con rutas, guards, servicios REST, enlace al repositorio y resultados de pruebas funcionales.
- Repositorio accesible para la revisión del docente.

La correspondencia con los criterios del curso está en [Trazabilidad de la rúbrica](RUBECA_TRAZABILIDAD.md). El estado de los entregables se registra en [Estado del proyecto](PLAN_DESARROLLO.md).

## Fuera del alcance actual

Recuperación de contraseña, verificación por correo, refresh tokens, revocación de tokens, pagos, mensajería, exportación de reportes, aplicación móvil y despliegue en producción. OpenAPI y Swagger no forman parte de la implementación actual.
