# Reglas de negocio

## Usuarios y acceso

- Los roles son `ADMIN`, `DOCENTE` y `ALUMNO`.
- El DNI contiene ocho dígitos y es único. El correo también es único y se normaliza a minúsculas, sin espacios en los extremos.
- Los nombres y apellidos son obligatorios, con un máximo de 100 caracteres; el correo admite hasta 150.
- La contraseña tiene entre 8 y 72 caracteres. Se almacena como hash BCrypt y no se incluye en las respuestas REST.
- Los nuevos usuarios se crean activos. Una cuenta inactiva no puede iniciar sesión ni realizar solicitudes autenticadas.
- El cambio de rol se rechaza si resulta incompatible con una ficha existente de alumno o docente.
- El cierre de sesión descarta el token del cliente. El vencimiento predeterminado del JWT es de dos horas.

## Alumnos y docentes

El registro desde Alumnos o Docentes reúne los datos personales, las credenciales y la ficha en un solo formulario. El backend asigna el rol y guarda ambos registros en una transacción.

Un usuario solo puede tener una ficha de alumno o una de docente. No puede tener ambas ni duplicar una ficha. El código se genera automáticamente: `A-` seguido del identificador con un mínimo de cuatro dígitos para alumnos y `D-` para docentes.

La edición completa actualiza los datos personales y la ficha. Una contraseña omitida mediante `null` conserva el hash actual. El estado se mantiene; las bajas y reactivaciones se administran por separado.

Las cuentas activas existentes del rol correspondiente y sin ficha pueden seleccionarse para completar el registro. Sus credenciales se conservan.

| Perfil | Datos específicos |
| --- | --- |
| Alumno | DNI del apoderado, teléfono y fecha de nacimiento |
| Docente | Especialidad, grado académico y teléfono |

El DNI del apoderado, si se informa, debe tener ocho dígitos. La fecha de nacimiento no puede ser futura. Estos datos específicos son opcionales; no se establece un límite de edad escolar.

## Secciones y cursos

- La sección tiene nombre, nivel, periodo académico, capacidad máxima y estado.
- El periodo académico es un **año de cuatro dígitos** (por ejemplo `2026`). Las matrículas se controlan por ese año: un alumno solo puede tener una matrícula activa por año.
- El nivel admite `PRIMARIA` o `SECUNDARIA`.
- La capacidad máxima debe ser al menos uno.
- Cada curso pertenece a una sección. Su creación o actualización exige una sección activa.
- La matrícula del alumno en una sección habilita la consulta de los cursos de esa sección.

## Matrículas

- Para crear una matrícula, el alumno y la sección deben estar activos.
- La pareja alumno-sección es única.
- Una matrícula activa repetida se rechaza. Si la matrícula existente está inactiva, se reactiva y actualiza su fecha.
- Solo las matrículas activas ocupan cupo. La creación y la reactivación comprueban la capacidad disponible.
- Dar de baja una matrícula libera cupo sin eliminar el historial.

## Asignaciones

- Para asignar un docente, su cuenta, el curso y la sección del curso deben estar activos.
- La pareja docente-curso es única. Un curso puede tener varios docentes asignados.
- Una asignación activa repetida se rechaza. Una asignación inactiva se reactiva al registrar nuevamente la misma pareja.
- La reactivación comprueba que el docente, el curso y su sección estén activos.
- Solo una asignación activa autoriza al docente a gestionar las notas del curso.

## Calificaciones

- La calificación está entre **0 y 20**, incluidos ambos extremos, con hasta dos decimales.
- La ponderación la fija el sistema según la posición de la calificación: la primera y la segunda valen **20 %** y la tercera **60 %**. El docente no la escribe; si el cliente la envía, se ignora. Entre las tres suman 100 %.
- El nombre de la evaluación es obligatorio y admite hasta 100 caracteres. No tiene una restricción de unicidad.
- Al eliminar una calificación, las restantes suben de posición y se reajustan sus ponderaciones (20, 20, 60 según el orden de registro).
- Cada alumno puede tener como máximo tres notas por curso.
- El registro exige un curso activo, un alumno activo, una matrícula activa en la sección del curso y un docente asignado.
- El backend bloquea la fila del curso durante el registro para que solicitudes simultáneas no superen el máximo de tres notas.
- El docente puede actualizar y eliminar notas de sus cursos asignados. La edición conserva el alumno y el curso de la nota original.
- El listado de notas del docente se limita a los cursos con asignación activa. El alumno solo puede consultar sus propias notas.

### Promedio

El promedio se calcula con las ponderaciones fijas de cada posición:

```text
promedio = suma(calificación × ponderación) / suma(ponderaciones)
```

El resultado se redondea a dos decimales con `HALF_UP`. En la interfaz, el **promedio final** solo se muestra cuando el alumno ya tiene las tres calificaciones; antes aparece como pendiente (por ejemplo, "Pendiente · 2 de 3"). Si no hay notas, se devuelve cantidad cero y promedio `null`. La consulta exige una matrícula activa.

Ejemplo: notas 10, 16 y 20 con ponderaciones 20, 20 y 60 producen un promedio de **17.20**.

En la interfaz se muestra “Aprobado” desde 11 y “Desaprobado” para valores menores. Las notas sin registrar se muestran como “Sin nota”.

## Bajas

| Recurso | Efecto de DELETE |
| --- | --- |
| Usuario | Desactiva la cuenta |
| Alumno o docente | Desactiva el usuario vinculado; conserva la ficha |
| Sección, curso, matrícula o asignación | Cambia el estado a inactivo |
| Calificación | Elimina físicamente la nota |

La baja de un recurso no elimina en cascada sus registros relacionados. Los roles se inicializan al arrancar y no disponen de una pantalla CRUD.
