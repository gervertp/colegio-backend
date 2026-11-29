# Estado del proyecto

Estado revisado al 29 de noviembre de 2026.

## Implementación

| Área | Estado y evidencia |
| --- | --- |
| Persistencia | Nueve entidades y repositorios JPA; esquema y respaldo SQL de MySQL |
| Autenticación | Login con BCrypt, JWT y comprobación del estado de la cuenta |
| Administración | Usuarios, alumnos, docentes, secciones, cursos, matrículas y asignaciones |
| Registro académico | Alta y edición de usuario y ficha desde un solo formulario, con transacción |
| Docente | Consulta de cursos y alumnos; CRUD de calificaciones y consulta de promedio |
| Alumno | Consulta de cursos, notas y promedios propios |
| Navegación | Rutas por rol, carga diferida, guards, rutas parametrizadas, acceso denegado y 404 |
| Integración HTTP | Servicios por entidad, interceptor JWT y mensajes de error compartidos |
| Componentes compartidos | Formulario de cuenta, paginación, pipes y directiva de notas |
| Instalación | MySQL local sin Docker, scripts de preparación y README de ambos proyectos |

## Verificaciones realizadas

- Compilación de Angular con `npm run build`. Existe una advertencia de optimización por la dependencia CommonJS de SweetAlert2.
- Suite del backend sobre MySQL 8: 30 pruebas, sin fallos, errores ni omisiones.
- Importación del respaldo y comparación de los registros de las nueve tablas, incluidos identificadores, fechas y hashes de contraseña.
- Arranque de la API conectada a MySQL local y comprobación HTTP de una ruta protegida sin token, con respuesta 401.

Los resultados y el alcance de las pruebas están detallados en [Pruebas](PRUEBAS.md).

## Trabajo de cierre

| Actividad | Estado |
| --- | --- |
| Recorrer en navegador los flujos completos de administrador, docente y alumno, y guardar evidencias | Por completar |
| Preparar el PDF de entrega con rutas, guards, servicios y pruebas | Por completar |
| Incorporar el enlace definitivo del repositorio y comprobar el acceso del docente | Por completar |
| Revisar el entregable grupal y realizar el envío | Por completar |

El recorrido manual debe incluir registro y edición completos de alumnos y docentes, cuentas existentes sin ficha, matrículas, asignaciones, notas de 0 a 20, promedio, cierre de sesión y acceso con distintos roles.

## Configuración de desarrollo

Las credenciales locales y la clave JWT tienen valores de desarrollo en `application.properties`; pueden reemplazarse con variables de entorno. El sistema no utiliza `.env` de forma automática.

El respaldo MySQL se importa antes del primer arranque y sobre una base vacía. Los archivos de PostgreSQL en `backups/` se conservan como respaldo histórico y no forman parte de la ejecución actual.
