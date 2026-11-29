# Trazabilidad de la rúbrica

Correspondencia entre los criterios de la evaluación final de Desarrollo de Interfaces 3 y las piezas implementadas. La rúbrica considera cinco criterios de hasta cuatro puntos cada uno. Esta tabla identifica evidencia técnica; la calificación corresponde a la revisión del docente.

## 1. Organización, pipe y directiva

| Evidencia | Ubicación |
| --- | --- |
| Backend separado por funcionalidad y capas | `src/main/java/com/colegio/modules/` |
| Frontend con funcionalidades, modelos, servicios y componentes | `src/app/features/`, `modelos/`, `servicios/` y `shared/` |
| Pipe de resultado de notas | `shared/resultado-nota.pipe.ts` |
| Pipe de paginación | `shared/paginar.pipe.ts` |
| Directiva de nota aprobada o desaprobada | `shared/resaltar-nota.directive.ts` |

Los pipes y la directiva se utilizan en las vistas. La interfaz emplea Bootstrap 5.3.

## 2. Rutas

Las rutas principales están en `src/app/app.routes.ts`; cada rol dispone de su propio archivo de rutas. `loadChildren` carga las funcionalidades y `loadComponent` sus pantallas.

| Ruta | Tipo y función |
| --- | --- |
| `/` | Redirección inicial según la sesión |
| `/login` | Pública, con LoginGuard |
| `/acceso-denegado` | Página de acceso denegado |
| `/no-encontrado` | Página 404 |
| `/admin/inicio` y rutas administrativas | Privadas para ADMIN |
| `/admin/usuarios/:id` | Detalle parametrizado de usuario |
| `/admin/cursos/:id` | Detalle parametrizado y anidado de curso |
| `/docente/inicio`, `/docente/cursos`, `/docente/calificaciones` | Privadas para DOCENTE |
| `/docente/cursos/:id` | Calificaciones de un curso |
| `/alumno/inicio`, `/alumno/cursos`, `/alumno/notas` | Privadas para ALUMNO |
| `/alumno/cursos/:id` | Notas del alumno en el curso |
| Ruta no registrada | Redirección a `/no-encontrado` |

La organización usa Angular standalone y archivos `Routes` por funcionalidad. No utiliza `RouterModule.forChild` ni módulos NgModule.

## 3. Guards

| Guard | Implementación |
| --- | --- |
| AuthGuard | Comprueba que exista una sesión vigente |
| RoleGuard | Comprueba que el rol corresponda a la ruta; redirige a acceso denegado |
| LoginGuard | Envía al inicio correspondiente a un usuario ya autenticado |
| InicioGuard | Resuelve el destino inicial por sesión y rol |

El layout y su menú se adaptan al rol. Spring Security y los servicios validan también los permisos en el servidor.

## 4. Consumo REST

| Servicio Angular | Operaciones utilizadas |
| --- | --- |
| `core/auth.service.ts` | POST de login |
| `servicios/usuario.service.ts` | GET, POST, PUT y DELETE |
| `servicios/curso.service.ts` | GET, POST, PUT y DELETE |
| Servicios de alumnos, docentes, secciones, matrículas y asignaciones | GET, POST, PUT y DELETE |
| `servicios/calificacion.service.ts` | CRUD y consulta de promedio |

Los servicios usan HttpClient y Observables. Los formularios consumen las respuestas mediante suscripciones; el dashboard agrupa solicitudes con `forkJoin`. `shared/mensaje-error.ts` interpreta las respuestas de error y el interceptor gestiona el 401 global de operaciones protegidas.

Los DELETE administrativos realizan bajas lógicas. DELETE de una calificación elimina físicamente el registro.

## 5. JWT

| Evidencia | Implementación |
| --- | --- |
| Login contra la API | `core/auth.service.ts` y módulo `auth` del backend |
| Persistencia de sesión | `core/sesion.service.ts`, con `sessionStorage` |
| Adición del token a solicitudes | `core/auth.interceptor.ts` |
| Vencimiento de sesión | `tokenVigente()` y validación JWT en el backend |
| Respuesta 401 | Limpieza de sesión y navegación al login |
| Contraseñas cifradas | BCrypt en `UsuarioService` y comparación en `AuthService` |

La clave JWT es configurable mediante `JWT_SECRET`; actualmente existe un valor local de desarrollo en `application.properties`.

## Evidencias y entrega

La implementación de estos elementos se comprobó mediante revisión de código, compilación del frontend y pruebas del backend. Los resultados están en [Pruebas](PRUEBAS.md). La revisión completa de los tres roles en navegador y sus capturas forma parte del cierre de la entrega.

| Entregable | Estado |
| --- | --- |
| SPA con login, roles y consumo REST | Implementada |
| README del frontend y backend | Disponibles |
| Respaldo SQL para MySQL | Disponible en `../colegio.sql` |
| PDF con rutas, guards, servicios, enlace al repositorio y pruebas funcionales | Por completar |
| Enlace definitivo del repositorio y acceso del docente | Por comprobar |

El estado de cierre está en [Estado del proyecto](PLAN_DESARROLLO.md).
