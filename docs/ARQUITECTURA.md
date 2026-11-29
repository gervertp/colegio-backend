# Arquitectura y API REST

El sistema está compuesto por una SPA Angular, una API REST Spring Boot y una base MySQL. El backend es un monolito modular organizado por funcionalidad.

## Tecnologías

| Capa | Tecnologías utilizadas |
| --- | --- |
| Frontend | Angular 22, TypeScript 6, componentes standalone, Reactive Forms, HttpClient, RxJS y signals |
| Interfaz | Bootstrap 5.3, Bootstrap Icons y SweetAlert2 |
| Backend | Spring Boot 4.2.0, Java 21 como versión de compilación y Maven Wrapper |
| Persistencia | Spring Data JPA, Hibernate y MySQL Connector/J |
| Seguridad | Spring Security, JWT con JJWT y BCrypt |
| Validación | Jakarta Validation y validadores de formularios Angular |
| Pruebas | JUnit, Spring Boot Test y MockMvc |

## Backend

El paquete principal es `com.colegio`.

```text
src/main/java/com/colegio/
├── BackendColegioApplication.java
├── modules/
│   ├── auth/
│   ├── usuario/
│   ├── alumno/
│   ├── docente/
│   ├── seccion/
│   ├── curso/
│   ├── matricula/
│   ├── asignacion/
│   └── calificacion/
└── shared/
    ├── exception/
    └── security/
```

Los módulos de negocio separan controladores, DTO, servicios, entidades y repositorios. Los controladores reciben y validan solicitudes; los servicios aplican las reglas y delimitan las transacciones; los repositorios acceden a MySQL. Las respuestas usan DTO para evitar exponer entidades o contraseñas cifradas.

El registro completo de un alumno o docente crea su usuario y ficha en una misma transacción. Si falla una operación, se revierte el conjunto. La edición completa mantiene esa misma separación de datos dentro de una sola solicitud.

## Frontend

```text
src/app/
├── core/          # Sesión, autenticación, guards e interceptor
├── features/
│   ├── admin/
│   ├── docente/
│   └── alumno/
├── layout/        # Estructura y menú por rol
├── modelos/       # Interfaces de las entidades
├── pages/         # Login, acceso denegado y página 404
├── servicios/     # Consumo REST por entidad
└── shared/        # Formularios compartidos, pipes, directiva y paginación
```

Las funcionalidades se cargan mediante `loadChildren`; sus pantallas usan `loadComponent`. Los formularios son reactivos. Los servicios HTTP devuelven Observables y los componentes mantienen el estado de la vista con signals.

El inicio del administrador reúne las listas de siete módulos con `forkJoin` y muestra sus cantidades. Esos totales incluyen registros activos e inactivos.

## Autenticación y permisos

1. Angular envía correo y contraseña a `POST /api/auth/login`.
2. El backend busca al usuario, compara el hash BCrypt y comprueba que esté activo.
3. La respuesta incluye el JWT, el rol, los datos básicos y `expiraEn`, expresado en milisegundos.
4. Angular guarda la sesión en `sessionStorage` y redirige al inicio del rol correspondiente.
5. El interceptor agrega `Authorization: Bearer <token>`. Ante un 401 de una operación protegida, limpia la sesión y vuelve al login.
6. El filtro del backend valida el JWT y consulta al usuario en la base. El estado y el rol actuales determinan el acceso.

`AuthGuard` comprueba la sesión y su vencimiento; `RoleGuard` verifica el rol de la ruta; `LoginGuard` redirige al usuario ya autenticado. `InicioGuard` resuelve la ruta inicial. Los servicios del backend también restringen los recursos concretos que puede consultar cada rol.

La sesión dura dos horas de manera predeterminada. El cierre de sesión elimina el token del cliente; no existe una lista de revocación. Una cuenta desactivada es rechazada por el filtro en las solicitudes siguientes.

## API REST

Prefijo: `/api`. Las rutas protegidas requieren JWT.

| Recurso | Operaciones | Acceso |
| --- | --- | --- |
| `/auth/login` | POST | Público |
| `/usuarios` y `/usuarios/{id}` | POST, GET, PUT y DELETE | ADMIN |
| `/alumnos` y `/alumnos/{id}` | POST, GET, PUT y DELETE | ADMIN; DOCENTE puede consultar alumnos de sus cursos |
| `/docentes` y `/docentes/{id}` | POST, GET, PUT y DELETE | ADMIN |
| `/secciones` y `/secciones/{id}` | POST, GET, PUT y DELETE | ADMIN |
| `/cursos` y `/cursos/{id}` | POST, GET, PUT y DELETE | ADMIN; DOCENTE y ALUMNO pueden consultar sus cursos |
| `/matriculas` y `/matriculas/{id}` | POST, GET, PUT y DELETE | ADMIN |
| `/asignaciones` y `/asignaciones/{id}` | POST, GET, PUT y DELETE | ADMIN; DOCENTE tiene acceso GET |
| `/calificaciones` y `/calificaciones/{id}` | POST, GET, PUT y DELETE | DOCENTE gestiona notas de sus cursos; ADMIN y ALUMNO tienen acceso GET según alcance |
| `/calificaciones/promedio` | GET con `idAlumno` e `idCurso` | ADMIN, DOCENTE asignado o ALUMNO propietario |

Las colecciones admiten POST y GET; las rutas con identificador admiten GET, PUT y DELETE. `GET /alumnos?idCurso=...` filtra por el curso. `GET /calificaciones` admite `idAlumno` e `idCurso` y aplica los permisos del usuario.

### Registro y edición completos

| Método | Ruta | Resultado |
| --- | --- | --- |
| POST | `/api/alumnos/registro` | Crea usuario con rol ALUMNO y su ficha |
| PUT | `/api/alumnos/{id}/registro` | Actualiza datos personales y ficha |
| POST | `/api/docentes/registro` | Crea usuario con rol DOCENTE y su ficha |
| PUT | `/api/docentes/{id}/registro` | Actualiza datos personales y ficha |

Ejemplo de registro de alumno:

```json
{
  "usuario": {
    "dni": "12345678",
    "nombre": "María",
    "apellido": "Pérez",
    "email": "maria@example.com",
    "password": "Ejemplo1234"
  },
  "ficha": {
    "dniApoderado": "87654321",
    "telefono": "999888777",
    "fechaNacimiento": "2010-05-20"
  }
}
```

Para docentes, `ficha` contiene `especialidad`, `gradoAcademico` y `telefono`. El servidor determina el rol. Al editar, `password: null` conserva la contraseña y se mantiene el estado de la cuenta.

Los POST originales de alumnos y docentes reciben `idUsuario` y permiten completar una cuenta existente sin ficha. Los PUT originales modifican únicamente los datos de la ficha.

### Errores

El backend usa un formato común con `estado`, `error` y, cuando corresponde, `campos`. Los principales códigos son 400 para validación, 401 para sesión inválida, 403 para falta de permiso, 404 para recurso inexistente y 409 para conflictos como duplicados o cupo completo.

Angular muestra los errores mediante `mensajeError` y los avisos compartidos. El interceptor centraliza los errores 401 de las peticiones protegidas.

## Configuración

MySQL se configura en `src/main/resources/application.properties`, con valores locales y sustitución mediante variables de entorno. El frontend define `apiUrl` en `src/environments/environment.ts`.

CORS permite `http://localhost:4200` y `http://127.0.0.1:4200`. Hibernate utiliza `ddl-auto=update`. La instalación y la importación de datos están descritas en el [README del backend](../README.md).
