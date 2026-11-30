# Ayuda de ejecución

El [README del backend](README.md) describe la ejecución. La instalación completa, los SQL y los accesos se entregan por WhatsApp en `entrega-whatsapp.zip`.

## Problemas frecuentes

| Mensaje o síntoma | Comprobación |
| --- | --- |
| `Communications link failure` o conexión rechazada | Iniciar MySQL y comprobar `DB_HOST`, `DB_PORT` y el puerto 3306 |
| `Access denied for user` | Revisar usuario, contraseña y permisos; solicitar el SQL completo de instalación y ejecutarlo con una cuenta administradora sobre una base vacía si falta la preparación |
| `Unknown database 'colegio'` | Crear la base con el script de preparación |
| Error al importar `colegio.sql` por tablas existentes | Importar en una base vacía; no ejecutar el respaldo sobre tablas ya creadas |
| Puerto 8080 ocupado | Detener la ejecución anterior del backend o configurar otro puerto y actualizar `apiUrl` en Angular |
| Respuesta 401 en `/api/usuarios` desde el navegador | La ruta requiere un JWT; iniciar sesión desde Angular |
| Respuesta 403 con sesión iniciada | Comprobar el rol y el alcance del recurso solicitado |
| Pantalla de login sin conexión con el servidor | Comprobar que la API esté iniciada y que Angular apunte al puerto correcto |
| Contraseña aleatoria en la consola de Spring | Usar las cuentas de la base mediante `/api/auth/login`; esa contraseña no corresponde al login de Angular |
| Aviso de versión de Node al instalar o compilar | Usar una de las versiones compatibles indicadas en el README del frontend |

## Ejecución desde IntelliJ IDEA

Abrir `pom.xml` como proyecto Maven, seleccionar un JDK 21 o superior y ejecutar `BackendColegioApplication`. Después de cambiar dependencias, recargar el proyecto Maven.

Las variables de entorno son opcionales y pueden configurarse en **Run → Edit Configurations → Environment variables**. El proyecto tiene valores locales en `application.properties` y no carga archivos `.env` automáticamente.

La API utiliza MySQL local. Los archivos de PostgreSQL de `backups/` se conservan como respaldo y Docker no es necesario para iniciar el proyecto.
