# Registro de Cambios (Changelog)
Todos los cambios notables de OptiTour se documentarán en este archivo.

El formato está basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/),
y este proyecto se adhiere a [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.1.0] - 2026-12-10
### Añadido
- **Autenticación y seguridad:** Sistema completo de registro e inicio/cierre de sesión basado en JWT y Spring Security, con control de acceso por roles (`ANONYMOUS`, `USER`, `ADMIN`) y conexión segura mediante HTTPS (puerto `443`).
- **Gestión de usuarios y administración:** Edición de datos de perfil, cambio de contraseña y borrado de cuenta para usuarios registrados; panel de administración con listado paginado, creación de nuevas cuentas de administrador y bloqueo/desbloqueo de usuarios.
- **Gestión de Puntos de Interés (POIs) y Tours:** Operaciones CRUD completas para POIs y Tours públicos (exclusivo de administradores), incluyendo carga de imágenes en base de datos, paginación en listas de objetos y visualización de ubicaciones y rutas sobre mapa interactivo.
- **Interfaz de usuario (Frontend):** Maquetación *responsive* completa en React + TypeScript con validación de formularios en cliente y servidor y páginas de error personalizadas.
- **Empaquetado y Entrega Continua (Docker / CD):** `Dockerfile` multi-etapa unificado para cliente y servidor, archivos `docker-compose.yml` y `docker-compose-dev.yml`, y flujos automatizados en GitHub Actions para publicar tanto la imagen Docker como el artefacto OCI en DockerHub.
- **Pruebas y Documentación:** Ampliación de la suite de pruebas unitarias, de integración y E2E superando el 70 % de cobertura en backend y frontend, actualización de la documentación OpenAPI (`/docs/api`) y actualización del `README.md` y `AI_USAGE.md`.

## [0.0.1] - 2026-09-09
### Añadido
- Inicialización del servidor backend monolítico con Spring Boot, configurado con Java 25 y el conector de MySQL.
- Creación del esqueleto de la SPA en el frontend usando React, TypeScript y Vite.
- Funcionalidad mínima implementada: conexión entre cliente, servidor y base de datos para mostrar datos básicos de la entidad `Tour`.
- Implementación de la batería de pruebas automáticas (unitarias, integración y E2E) mediante JUnit, Vitest, Testcontainers, Rest Assured y Selenium.
- Configuración de flujos de Integración Continua (CI) en GitHub Actions para el control de calidad básico y completo.
- Generación de la documentación interactiva de la API REST mediante OpenAPI (`api-docs.yaml` y `api-docs.html`).
- Creación y actualización de la documentación principal del proyecto en `README.md` (Fases 1 y 2).
- Creación del archivo `AI_USAGE.md` para el registro transparente del uso de Inteligencia Artificial durante el desarrollo.