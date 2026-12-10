# OptiTour: Una aplicación web para la optimización de rutas turísticas

## Autores

| Rol    | Nombre                  |
| :----- | :---------------------- |
| Alumno | Marcos Hernández Martín |
| Tutor  | Michel Maes Bermejo     |

## Índice <!-- omit in toc -->

- [OptiTour: Una aplicación web para la optimización de rutas turísticas](#optitour-una-aplicación-web-para-la-optimización-de-rutas-turísticas)
  - [Autores](#autores)
  - [Descripción general](#descripción-general)
  - [Funcionalidad de la versión 0.1](#funcionalidad-de-la-versión-01)
    - [Funcionalidades detalladas de la versión 0.1](#funcionalidades-detalladas-de-la-versión-01)
      - [Vídeo demostrativo (Versión 0.1)](#vídeo-demostrativo-versión-01)
      - [Listado de tours en la página principal](#listado-de-tours-en-la-página-principal)
      - [Consulta de detalle de puntos de interés](#consulta-de-detalle-de-puntos-de-interés)
      - [Creación de puntos de interés](#creación-de-puntos-de-interés)
      - [Consulta de detalle de tour](#consulta-de-detalle-de-tour)
      - [Registro de usuario](#registro-de-usuario)
      - [Inicio de Sesión](#inicio-de-sesión)
      - [Cierre de sesión](#cierre-de-sesión)
      - [Validación de formularios](#validación-de-formularios)
      - [Modificación de datos del perfil](#modificación-de-datos-del-perfil)
      - [Gestión de Tours](#gestión-de-tours)
      - [Registro de administrador](#registro-de-administrador)
      - [Bloqueo de usuarios](#bloqueo-de-usuarios)
      - [Panel de administración](#panel-de-administración)
  - [Objetivos](#objetivos)
    - [Objetivos funcionales](#objetivos-funcionales)
    - [Objetivos técnicos](#objetivos-técnicos)
  - [Metodología](#metodología)
    - [Fases del desarrollo](#fases-del-desarrollo)
    - [Diagrama de Gantt](#diagrama-de-gantt)
    - [Funcionalidades detalladas](#funcionalidades-detalladas)
- [Análisis](#análisis)
  - [Diseño de las pantallas](#diseño-de-las-pantallas)
    - [Sistema público y autenticación](#sistema-público-y-autenticación)
      - [Pantalla principal](#pantalla-principal)
      - [Iniciar sesión](#iniciar-sesión)
      - [Registro de usuario](#registro-de-usuario-1)
      - [Detalle de tour público sin iniciar sesión](#detalle-de-tour-público-sin-iniciar-sesión)
      - [Detalle de punto de interés](#detalle-de-punto-de-interés)
    - [Usuario registrado](#usuario-registrado)
      - [Detalle de tour para usuario registrado](#detalle-de-tour-para-usuario-registrado)
      - [Creación de tour](#creación-de-tour)
      - [Perfil de usuario](#perfil-de-usuario)
      - [Lista de amigos](#lista-de-amigos)
      - [Lista de grupos](#lista-de-grupos)
      - [Detalle de grupo](#detalle-de-grupo)
      - [Listado de tours inscritos](#listado-de-tours-inscritos)
      - [Notificaciones](#notificaciones)
      - [Historial de compras](#historial-de-compras)
    - [Administrador](#administrador)
      - [Gestión de usuarios](#gestión-de-usuarios)
      - [Gestión de puntos de interés](#gestión-de-puntos-de-interés)
      - [Gestión de facturas](#gestión-de-facturas)
    - [Navegación general](#navegación-general)
  - [Entidades y Relaciones](#entidades-y-relaciones)
  - [Permisos de usuarios](#permisos-de-usuarios)
  - [Imágenes](#imágenes)
  - [Gráficos](#gráficos)
  - [Tecnología complementaria](#tecnología-complementaria)
  - [Algoritmo o consulta avanzada](#algoritmo-o-consulta-avanzada)
- [Guía de desarrollo](#guía-de-desarrollo)
  - [Introducción](#introducción)
    - [Arquitectura](#arquitectura)
      - [Modelado de datos](#modelado-de-datos)
      - [Arquitectura del backend](#arquitectura-del-backend)
      - [Arquitectura del frontend](#arquitectura-del-frontend)
    - [Uso de la API REST](#uso-de-la-api-rest)
    - [Ejecución y edición de código](#ejecución-y-edición-de-código)
    - [Ejecución del artefacto OCI a partir de Docker compose](#ejecución-del-artefacto-oci-a-partir-de-docker-compose)
      - [Requisitos previos e instalación](#requisitos-previos-e-instalación)
      - [Acceso a la aplicación web](#acceso-a-la-aplicación-web)
      - [Ejecutar una versión específica](#ejecutar-una-versión-específica)
      - [Datos de ejemplo](#datos-de-ejemplo)
      - [Gestión de los datos de ejemplo y persistencia de la base de datos](#gestión-de-los-datos-de-ejemplo-y-persistencia-de-la-base-de-datos)
    - [Despliegue en servidor externo o proveedor Cloud](#despliegue-en-servidor-externo-o-proveedor-cloud)
    - [Uso de herramientas](#uso-de-herramientas)
    - [Ejecución de las pruebas](#ejecución-de-las-pruebas)

## Descripción general

OptiTour es una aplicación web colaborativa para la optimización de rutas turísticas, en la que los usuarios pueden organizar tours grupales. Los tours vienen conformados por una serie de puntos de interés, entre los que se pueden encontrar museos, monumentos, etc.; la aplicación web calcula la ruta óptima para recorrer dichos puntos de interés. Estos cálculos se realizan mediante los datos obtenidos a partir de una API externa consultada por el servidor, que proporciona la información necesaria para ofrecer la ruta óptima.

El desarrollo de esta aplicación se realiza en el contexto del Trabajo de Grado del Grado en Ingeniería del software, en la Escuela Técnica Superior de Ingeniería Informática de la Universidad Rey Juan Carlos

## Funcionalidad de la versión 0.1
La versión 0.1 de la aplicación incluye, de manera general, todas las funcionalidades básicas descritas en el apartado de [Funcionalidades Detalladas](#funcionalidades-detalladas). Se puede decir que se trata del Producto Mínimo Viable de la aplicación. Principalmente, las funcionalidades implementadas en esta versión se tratan de las operaciones CRUD (creación, lectura, edición y borrado) de cada una de las entidades que la aplicación maneja: cración, listado y consulta, edición y borrado para las entidades de Usuario, Punto de interés, y Tour. Se adjuntan algunas capturas de pantalla de la aplicación en esta versión:

![tour-builder](docs/images/screenshots/tour-builder.png)

![poi-form](docs/images/screenshots/poi-form.png)

![signup-form](docs/images/screenshots/signup-form.png)

![tour-detail](docs/images/screenshots/tour-detail.png)

Asimismo, se incluye en esta versión la posibilidad de iniciar sesión en la aplicación, para poder utilizarla ya sea como usuario registrado o como administrador. Además, para que los usuarios puedan realizar las operaciones antes descritas, se incluye como novedad la primera versión de la interfaz gráfica de usuario de OptiTour.

![index](docs/images/screenshots/index.png)

En siguientes versiones, se esperan incluir todas las [Funcionalidades Detalladas](#funcionalidades-detalladas). En la siguiente versión, se espera implementar todas las funcionalidades intermedias, centradas en la interacción entre usuarios, tales como la implementación de la lista de amigos, de grupos, la posibilidad de crear tours privados para compartirlos con amigos y familiares, o la implementación del sistema de notificaciones o de búsqueda por filtros. En versiones posteriores, se espera incluir las funcionalidades avanzadas, tales como el algoritmo de optimización de rutas, notificaciones a través de Telegram, pagos mediante pasarela externa e implementación de un motor de búsqueda más avanzado.

*La aplicación continúa en desarrollo para mejorar y expandir las funcionalidades aquí expuestas.*

### Funcionalidades detalladas de la versión 0.1

#### Vídeo demostrativo (Versión 0.1)

Se puede ver la demostración en vídeo de las funcionalidades principales en YouTube:

https://www.youtube.com/watch?v=y1otuZjRHTI

#### Listado de tours en la página principal

![index-tours](docs/images/screenshots/index-tours.png)

En la página principal, es posible listar todos los tours como usuario anónimo. Al cargar la página aparecen dos filas de 4 tours. El listado cuenta con un botón de cargar más, que carga una fila de un máximo de 4 elementos más hasta agotar la lista.

#### Consulta de detalle de puntos de interés

![poi-detail](docs/images/screenshots/poi-detail.png)

Para cualquier usuario, registrado o no, puede visualizar el detalle de un punto de interés. En esta página se puede ver información como el nombre del lugar, un carrusel de imágenes, descripción del punto de interés e información relacionada con la ubicación: ciudad, dirección y coordenadas acompañadas del punto de interés marcado en el mapa. También se puede consultar en qué tours públicos aparece este punto de interés.

#### Creación de puntos de interés

![poi-create](docs/images/screenshots/poi-create.png)

Los usuarios con permisos de administración son los únicos que pueden crear, eliminar y borrar puntos de interés. Pueden hacerlo a través de este formulario.

#### Consulta de detalle de tour

![tour-detail](docs/images/screenshots/tour-detail.png)

Cualquier usuario, registrado o no, puede visualizar el detalle de un tour. En esta página, pueden consultarse el nombre del tour, un carrusel de imágenes, una descripción, el precio (que será utilizado posteriormente para la implementación de la pasarela de pago), y los puntos de interés que se visitarán en dicho tour, acompañados de un mapa que marca las posiciones de cada uno de los puntos de interés listados.

#### Registro de usuario

![signup-form](docs/images/screenshots/signup-form.png)

Cualquier usuario no registrado puede registrarse mediante este formulario. Los usuarios se identifican por su correo electrónico, e interactuarán entre ellos (lista de amigos, gurpos, etc) mediante el nombre de usuario en versiones posteriores. Opcionalmente, puede añadir una imagen de perfil y un número de teléfono que será utilizado para las notificaciones a través de Telegram en versiones posteriores.

Si un usuario anónimo desea usar funcionalidades de usarios registrados, deberá rellenar este formulario para crear una cuenta de usuario en OptiTour.

#### Inicio de Sesión

![login](docs/images/screenshots/login.png)

Cuando un usuario registrado quiera acceder a su cuenta, puede identificarse en el sistema mediante el correo electrónico que utilizó durante su registro y la contraseña que escogió en dicho proceso. Una vez pulse el botón "Acceder", el usuario volverá automáticamente a la página en la que se encontraba y tendrá los permisos que su cuenta le proporcione (ya sean de usuario registrado o de administrador). 

El panel de la izquierda muestra el logo de OptiTour sobre una imagen aleatoria referente a un tour o punto de interés existente en la base de datos.

#### Cierre de sesión

![logout](docs/images/screenshots/logout.png)

De la misma manera que un usuario puede iniciar sesión, también puede cerrarla. Se encuentran botones para ello tanto en el botón "Página personal" del navbar como en el footer de la aplicación. Al pulsarlo, el usuario pierde la sesión, y con ella los permisos que le otorgaba su cuenta de usuario. Para recuperarlos, deberá iniciar sesión de nuevo.

#### Validación de formularios

![signup-validation](docs/images/screenshots/signup-validation.png)

![poi-create-validation](docs/images/screenshots/poi-create-validation.png)

![tour-create-validation](docs/images/screenshots/tour-create-validation.png)

Todos los formularios tienen una doble capa de validación: el cliente web no permite enviar los formularios en caso de contener errores (incluso si se usan las devtools del navegador para eliminar el disabled del botón). No obstante, para mayor seguridad, el backend tiene su propio sistema de validación de campos, por lo que las reglas para crear nuevos objetos quedan unificadas. 

#### Modificación de datos del perfil

![profile](docs/images/screenshots/profile.png)

Los usuarios tienen 3 opciones para modificar su cuenta de usuario:

![user-edit](docs/images/screenshots/user-edit.png)

Cualquier usuario registrado puede cambiar cualquier información visible de su perfil.

![pass-change](docs/images/screenshots/pass-change.png)

También pueden cambiar su contraseña. Se decide dejarlo separado del resto de información, ya que por seguridad se pide la contraseña antigua, y dejar todo en la misma pantalla sería introducir demasiados campos en un mismo formulario.

![user-delete](docs/images/screenshots/user-delete.png)

Los usuarios pueden eliminar su cuenta. Se implementa este formulario para evitar borrados accidentales. Por un lado, el usuario debe introducir su contraseña, protegiendo el borrado de terceras personas, y debe marcar una casilla de confirmación. De este modo, podemos asegurarnos de que si se produce el borrado de una cuenta de usuario, el usuario lo estará haciendo a conciencia.

#### Gestión de Tours

![tour-manager](docs/images/screenshots/tour-manager.png)

Los administradores pueden listar, editar, consultar el detalle y borrar cualquier tour. Pueden hacer esto desde el Panel Gestor de Tours, el cual se ve en la imagen anterior. Se incluyen imágenes adicionales del borrado y edición:

![tour-builder](docs/images/screenshots/tour-builder.png)

![tour-delete](docs/images/screenshots/tour-delete.png)

#### Registro de administrador

![admin-create](docs/images/screenshots/admin-create.png)

Los usuarios administradores pueden crear otras cuentas de administración. Para ello, rellenarán un formulario similar al de alta de usuario, y una nueva cuenta con permisos de administración será creada.

#### Bloqueo de usuarios

![user-block](docs/images/screenshots/user-block.png)

![blocked-login](docs/images/screenshots/blocked-login.png)

Los administradores pueden listar todos los usuarios dados de alta en la plataforma, y bloquearlos si incumplen las normas de la aplicación. Cuando un administrador bloquée una cuenta de usuario, dicho usuario no podrá iniciar sesión aunque introduzca sus credenciales correctamente. 
Se ha decidido no permitir el bloqueo a otras cuentas de administrador, dado que si solo existe un único administrador y se bloquea a sí mismo, será imposible volver a usar cuentas de administrador en un uso normal de la aplicación. Además, se presupone que un administrador nunca haría un uso indebido de la aplicación. 

#### Panel de administración

![admin-panel-button](docs/images/screenshots/admin-panel-button.png)

Los administradores tienen acceso al Panel de Administración. Se trata de una página reservada que permite:

![user-manager](docs/images/screenshots/user-manager.png)

Consultar estadísitcas sobre los usuarios registrados, bloquearlos, ver sus perfiles y crear nuevas cuentas de administración, como ya se ha visto anteriormente.

![tour-manager](docs/images/screenshots/tour-manager.png)

Listar, editar, consultar y eliminar todos los tours almacenados en el sistema.

![poi-manager](docs/images/screenshots/poi-manager.png)

Consultar estadísticas sobre los puntos de interés almacenados en el sistema, crear nuevos puntos de interés, editarlos, consultarlos y borrarlos.

Notar que, aunque se usa paginación en los tres paneles de gestión, en este caso se usa un sistema de barra de páginas. Esta decisón se tomó por diseño, al notar que para ver el último elemento de la lista era necesario pulsar el botón "Cargar más" demasiadas veces.

## Objetivos

### Objetivos funcionales

El principal objetivo de OptiTour es brindar a los usuarios una herramienta colaborativa que les permita organizar viajes en grupo. Se busca simplificar la toma de decisiones grupal, mostrando a los usuarios lugares de interés que puedan visitar y cómo recorrerlos todos de manera eficiente, de modo que los usuarios puedan centrarse en disfrutar de los lugares que visitan en lugar de discutir acerca de las rutas a tomar.

* **Gestión de perfiles de usuario:** Registro, inicio y cierre de sesión y gestión del perfil.
* **Exploración de puntos de interés:** Búsqueda y visualización de información sobre lugares turísticos.
* **Planificación colaborativa:** Creación de grupos privados para que los usuarios organicen viajes de manera conjunta, o posibilidad de unirse a grupos públicos.
* **Generación de rutas optimizadas:** Algoritmo que resuelve un Problema del Viajante para ordenar los puntos de interés de modo que el tiempo que se dedica a los trayectos entre estos sea mínimo.
* **Catálogo público de tours:** Listado de tours publicados por el administrador de la aplicación, de modo que tanto grupos privados como públicos puedan unirse.
* **Gestión de tours privados:** Creación de tours personalizados, de manera exclusiva para grupos privados, donde los usuarios eligen los puntos de interés, en lugar de ser una selección predefinida.

### Objetivos técnicos

OptiTour será una aplicación web de arquitectura SPA, que se conectará a un backend monolítico que expondrá una API REST. El sistema se empaquetará para su despliegue mediante contenedores Docker, gestionando el ciclo de vida mediante herramientas de Integración Continua (CI) y Despliegue Continuo (CD).

* **Frontend:** Desarrollo de una SPA (Single Page Application) mediante la librería React (con TypeScript).
* **Backend:** Construcción de una API REST mediante el framework de Java Spring Boot.
* **Persistencia:** Almacenamiento de datos con una base de datos relacional MySQL.
* **Control de Calidad:** Implementación de test automáticos (unitarios y E2E) mediante librerías como JUnit o Selenium.
* **Contenedores:** Empaquetado de la aplicación mediante Docker y uso de Docker Compose para orquestación.
* **API externa:** Llamadas desde el servidor a un servicio externo que proporcione los datos necesarios para la optimización de rutas.
* **Pasarela de pago:** Integración de la pasarela Stripe para transacciones económicas dentro de la aplicación.
* **Notificaciones:** Integración de un sistema de mensajería instantánea.
* **Búsqueda textual avanzada:** Implementación de un motor de búsqueda avanzado para puntos de interés y tours.
* **Despliegue en Cloud:** Mediante Azure.
* **Despliegue continuo:** Mediante GitHub Actions.

## Metodología

El proyecto se desarrollará siguiendo una metodología iterativa e incremental. El trabajo se organizará en las siguientes fases a lo largo del curso académico:

### Fases del desarrollo

* **Fase 1: Definición de funcionalidades (15 de septiembre):** Se describirá la funcionalidad general y detallada.
* **Fase 2: Repositorio, pruebas y CI (15 de octubre):** Configuración de las tecnologías y herramientas de desarrollo con controles de calidad que se realizan de forma periódica.
* **Fase 3: Versión 0.1 - Funcionalidad básica y Docker (15 de diciembre):** Desarrollo iterativo e incremental de la aplicación. Al final de esta fase se publicará una versión (release).
* **Fase 4: Versión 0.2 - Funcionalidad intermedia (1 de marzo):** Desarrollo iterativo e incremental de la aplicación. Al final de esta fase se publicará una versión (release).
* **Fase 5: Versión 1.0 - Funcionalidad avanzada (15 de abril):** Desarrollo iterativo e incremental de la aplicación. Al final de esta fase se publicará una versión (release).
* **Fase 6: Memoria (15 de mayo):** Escritura de la memoria.
* **Fase 7: Defensa (15 de junio):** Preparación de la presentación.

### Diagrama de Gantt

```mermaid
gantt
    title Planificación del TFG - OptiTour
    dateFormat  YYYY-MM-DD
    axisFormat  %b %Y

    section Diseño
    Fase 1 - Definición de funcionalidades y pantallas :a1, 2026-07-01, 2026-09-15

    section Infraestructura
    Fase 2 - Repositorio, pruebas y CI               :a2, 2026-09-16, 2026-10-15

    section Desarrollo (Iterativo)
    Fase 3 - V0.1 Básica y Docker                  :a3, 2026-10-16, 2026-12-15
    Fase 4 - V0.2 Intermedia                       :a4, 2026-12-16, 2027-03-01
    Fase 5 - V1.0 Avanzada                         :a5, 2027-03-02, 2027-04-15
    section Cierre
    Fase 6 - Memoria                                 :a6, 2027-04-16, 2027-05-15
    Fase 7 - Defensa                                 :a7, 2027-05-16, 2027-06-15
```

### Funcionalidades detalladas

A continuación se presentan las funcionalidades detalladas, organizadas en una tabla según sean básicas, intermedias o avanzadas:

| Tipo           | Funcionalidad                                    | Implementada | Usuario       | Descripción                                                                                                                                                                                                                                                                                                                                                                                                                             |
| :------------- | :----------------------------------------------- | :----------- | :------------ | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Básica**     | Listado de tours públicos en la página principal | Sí           | Anónimo       | Listado de tours públicos destacados en la página principal. Para ver todos los tours, existe un botón de cargar más                                                                                                                                                                                                                                                                                                                    |
| **Básica**     | Consulta de detalle de puntos de interés         | Sí           | Anónimo       | Visualización en detalle de los datos de los puntos de interés que contienen los tour, incluyendo nombre, descripicón, datos de ubicación, imágenes y tours en los que se visita.                                                                                                                                                                                                                                                       |
| **Básica**     | Creación de puntos de interés                    | Sí           | Administrador | Creación de nuevos puntos de interés por parte de un administrador para poder ser incluidos en los tour                                                                                                                                                                                                                                                                                                                                 |
| **Básica**     | Consulta de detalle de tour                      | Sí           | Anónimo       | Consulta de la página de detalle de un tour, incluyendo nombre, descripción, precio, lista de puntos de interés e imágenes.                                                                                                                                                                                                                                                                                                             |
| **Básica**     | Registro de usuario                              | Sí           | Anónimo       | Registro de nuevas cuentas de usuario.                                                                                                                                                                                                                                                                                                                                                                                                  |
| **Básica**     | Inicio de sesión                                 | Sí           | Anónimo       | Identificación de usuarios ya registrados.                                                                                                                                                                                                                                                                                                                                                                                              |
| **Básica**     | Cierre de sesión                                 | Sí           | Registrado    | Finalización segura de la sesión activa del usuario.                                                                                                                                                                                                                                                                                                                                                                                    |
| **Básica**     | Validación de formularios                        | Sí           | Todos         | Validación en cliente y servidor de todos los campos.                                                                                                                                                                                                                                                                                                                                                                                   |
| **Básica**     | Modificación de datos de perfil                  | Sí           | Registrado    | Edición de los datos asociados a la cuenta de usuario. Se separa en edición de la información del perfil, edición de la contraseña y borrado de la cuenta.                                                                                                                                                                                                                                                                              |
| **Básica**     | Gestión de tours                                 | Sí           | Administrador | Adición, eliminación y edición de tours públicos. Los tours públicos pueden ser visualizados por todos los usuarios.                                                                                                                                                                                                                                                                                                                    |
| **Básica**     | Registro de administrador                        | Sí           | Administrador | Creación de nuevas cuentas de administración. La primera cuenta vendrá grabada en el código fuente y se recomienda cambiar su contraseña en el primer inicio de sesión. Desde esta primera cuenta pueden crearse más usuarios de administración.                                                                                                                                                                                        |
| **Básica**     | Bloqueo de usuarios                              | Sí           | Administrador | Bloqueo de usuarios que hagan un mal uso  de la plataforma, limitando el uso de la misma como usuario registrado.                                                                                                                                                                                                                                                                                                                       |
| **Básica**     | Panel de administrador                           | Sí           | Administrador | Página especial para administradores donde se encuentran los paneles gestores de usuarios, puntos de interés y tours, donde se incluyen las operaciones CRUD de cada una de estas entidades.                                                                                                                                                                                                                                            |
| **Intermedia** | Lista de amigos                                  | No           | Registrado    | Registro y eliminación de amigos en la lista. Gestión de solicitudes de amistad.                                                                                                                                                                                                                                                                                                                                                        |
| **Intermedia** | Creación de grupos privados                      | No           | Registrado    | Creación de grupos de usuarios a partir de la lista de amigos. El usuario creador del grupo pasa a ser su líder, con permisos para gestionar miembros y apuntar al grupo a tours. Otros miembros pueden solicitar asumir ese rol desde el detalle del grupo.                                                                                                                                                                            |
| **Intermedia** | Creación de grupos públicos                      | No           | Administrador | Creación de nuevos grupos turísticos públicos, a los que cualquier usuario puede unirse.                                                                                                                                                                                                                                                                                                                                                |
| **Intermedia** | Creación de tours privados                       | No           | Registrado    | Registro de un nuevo tour privado a partir de una lista de puntos de interés.                                                                                                                                                                                                                                                                                                                                                           |
| **Intermedia** | Notificaciones                                   | No           | Registrado    | Recepción de notificaciones en la plataforma (solicitudes de amistad, nuevos tours, etc.)                                                                                                                                                                                                                                                                                                                                               |
| **Intermedia** | Búsqueda por filtros                             | No           | Anónimo       | Filtrado de tours por precio, duración o tipo.                                                                                                                                                                                                                                                                                                                                                                                          |
| **Avanzada**   | Cálculo de ruta óptima                           | No           | Registrado    | Cálculo, mediante un algoritmo, de la ruta óptima dentro de los lugares de interés de un tour. Se realiza automáticamente durante la creación de un tour, pero puede actualizarse el resultado por si la ruta cambia con el tiempo según los datos (condiciones de tráfico, obras, etc). Estos datos se obtienen desde una API externa. Se puede calcular la ruta óptima tanto para realizarla caminando como para realizarla en coche. |
| **Avanzada**   | Pago de tours premium                            | No           | Registrado    | Pago mediante la pasarela de pago de stripe de tours públicos premium.                                                                                                                                                                                                                                                                                                                                                                  |
| **Avanzada**   | Notificaciones por mensajería                    | No           | Registrado    | Recepción de notificaciones a través de servicio de mensajería externo.                                                                                                                                                                                                                                                                                                                                                                 |
| **Avanzada**   | Búsqueda de tours                                | No           | Anónimo       | Uso el motor de búsqueda avanzado para encontrar tours.                                                                                                                                                                                                                                                                                                                                                                                 |

# Análisis

## Diseño de las pantallas
### Sistema público y autenticación

#### Pantalla principal
![Pantalla principal](docs/wireframes/index.png)

Página principal de la plataforma. Muestra un carrusel de imágenes de tours destacados a modo de portada. Todos los tours públicos pueden consultarse en la lista inferior. Por su parte, se puede utilizar la barra superior para realizar búsquedas de texto avanzadas, para encontrar tanto tours como puntos de interés.

#### Iniciar sesión
![Iniciar sesión](docs/wireframes/login.png)

Formulario de inicio de sesión. El inicio de sesión se lleva a cabo mediante correo electrónico y contraseña. Contiene enlaces al registro y de vuelta a la página principal.

#### Registro de usuario
![Registro de usuario](docs/wireframes/signup.png)

Formulario para registrar una nueva cuenta de usuario. Permite enviar imagen de perfil, correo electrónico, número de teléfono, nombre y apellidos, así como establecer la contraseña. Contiene enlaces al inicio de sesión y de vuelta a la página principal.

#### Detalle de tour público sin iniciar sesión
![Detalle de tour público sin iniciar sesión](docs/wireframes/tour_detail_anonymous.png)

Si el usuario no ha iniciado sesión, tiene permitido consultar los datos básicos del tour, así como la ruta óptima. También puede consultar grupos públicos para poder realizar el tour. No puede apuntarse al tour.

#### Detalle de punto de interés
![Detalle de punto de interés](docs/wireframes/point_of_interest_detail.png)

Todos los usuarios tienen los mismos permisos en esta página, debido a que los puntos de interés no pueden utilizarse por sí mismos sin incluirlos en un tour, por lo que se trata de una página meramente informativa que muestra los datos e imágenes de un punto de interés, así como los tours donde dicho punto de interés se visita.

### Usuario registrado

#### Detalle de tour para usuario registrado
![Detalle de tour para usuario registrado](docs/wireframes/tour_detail_logged.png)

Si el usuario ha iniciado sesión, puede consultar adicionalmente qué amigos suyos se han apuntado al tour, y qué grupos tiene en común, sin perder la posibilidad de consultar grupos públicos. Tiene permitido apuntarse al tour, y realizar el pago si el tour lo requiere.

#### Creación de tour
![Creación de tour](docs/wireframes/tour_create.png)

En la lista de la derecha, el usuario puede buscar, consultar y añadir puntos de interés a su tour privado.
A medida que el usuario los añade, se irán marcando los puntos de interés en el mapa interactivo. Una vez haya terminado, pulsará uno de los botones inferiores, según prefiera realizar la ruta caminando o en coche, y se mostrará la ruta óptima sobre el mapa interactivo. Se incluye un itinerario con 3 puntos de interés a modo de ejemplo, una vez el algoritmo haya sido ejecutado.

#### Perfil de usuario
![Perfil de usuario](docs/wireframes/profile.png)

Página que muestra los datos personales de la cuenta de usuario. Permite edición de información personal, de contraseña, y eliminación de la cuenta.

#### Lista de amigos
![Lista de amigos](docs/wireframes/friend_list.png)

Listado que muestra las cuentas de los perfiles amigos del usuario. Para enviar nuevas solicitudes de amistad, el usuario buscará el nombre su amigo en la barra superior. Cuando el otro usuario acepte la solicitud de amistad, ambos usuarios serán amigos mutuamente. Podrán consultarse los perfiles de los amigos y eliminarlos de su lista.

#### Lista de grupos
![Lista de grupos](docs/wireframes/group_list.png)

Listado que muestra los grupos en los que se encuentra incluido el usuario. Se podrán buscar los grupos por nombre, ver su detalle y crear un nuevo grupo. Solo podrán crearse nuevos grupos a partir de usuarios que consten en la lista de amigos. El usuario creador del grupo será su líder, rol que ofrece ventajas administrativas como incluir y eliminar usuarios o apuntar al grupo a tours.

#### Detalle de grupo
![Detalle de grupo](docs/wireframes/group_detail.png)

Página que muestra más información acerca de los grupos. Muestra los usuarios incluidos y la lista de tours a los que el grupo se ha apuntado. Permite al usuario abandonar el grupo y solicitar el rol de líder, ya que los grupos no limitan este rol a un único usuario.

#### Listado de tours inscritos
![Listado de tours públicos](docs/wireframes/tour_list.png)

Listado de tours inscritos a nivel individual. A diferencia del listado que aparece en el detalle de grupo, este listado muestra todos los tours inscritos, incluso si son de diferentes grupos. Permite crear un nuevo tour privado, para lo cual el usuario debe estar incluido en al menos un grupo.

#### Notificaciones
![Notificaciones](docs/wireframes/notifications.png)

Listado de notificaciones del usuario. Aquí se reciben las solicitudes de amistad, las invitaciones a grupos, inclusiones en tours, entre otra información relevante (por ejemplo, promociones, pagos correctos, inscripciones a tours públicos, etc.).

#### Historial de compras
![Historial de compras](docs/wireframes/purchase_list.png)

Listado de transacciones realizadas en la plataforma. Las transacciones económicas se utilizan para tours premium en los que OptiTour contrata personal de guía y se hace cargo de alojamiento, transporte, etc.

### Administrador

#### Gestión de usuarios
![Gestión de usuarios](docs/wireframes/admin_users.png)

Panel en el que el administrador puede consultar estadísticas generales sobre el uso de usuarios registrados de la plataforma. Además, puede bloquear y desbloquear a aquellos usuarios que incumplan las normas de la plataforma. Por otro lado, se pueden crear nuevas cuentas de administrador desde aquí, estando la primera cuenta de administración grabada en el código fuente y debiendo cambiar su contraseña en el primer inicio de sesión.

#### Gestión de puntos de interés
![Gestión de puntos de interés](docs/wireframes/admin_intererst_points.png)

Panel en el que el administrador puede consultar estadísticas generales de los puntos de interés, así como añadir, eliminar, editar y consultar puntos de interés.

#### Gestión de facturas
![Gestión de facturas](docs/wireframes/admin_bills.png)

Panel en el que el administrador puede consultar los resultados financieros de la plataforma, desde estadísticas generales hasta las transacciones específicas.

### Navegación general

La navegación de la aplicación parte de la pantalla principal, desde la que se accede al registro, al inicio de sesión, al listado de tours públicos y al detalle de un punto de interés.

Desde el listado de tours públicos se accede al detalle de cada tour. Si el usuario está autenticado, puede además consultar la versión ampliada del detalle, apuntarse al tour, realizar pagos cuando corresponda y acceder a la creación de tours privados.

La zona privada del usuario se concentra en el perfil, desde donde se accede a la gestión de amigos, grupos, notificaciones e historial de compras.

La zona de administración agrupa la gestión de usuarios, puntos de interés y facturas, manteniendo centralizadas las tareas de control de la plataforma.

## Entidades y Relaciones
Se presentan a continuación las entidades que conformarán el sistema. Se asume que todas las entidades tienen un atributo que las identifica unívocamente: 

| Entidad              | Atributos                                                                                                                                                                                                               | Relaciones                                                                                | Descripción                                                                                                                                                                                                                                                                                                                                          |
| :------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Usuario**          | • E-mail <br> • Contraseña <br> • Nombre de usuario <br> • Número de teléfono <br> • Foto de perfil <br> • Lista de amigos <br> • Lista de grupos <br> • Lista de notificaciones • Usuario activo <br> • Lista de roles | • Grupo - N:M <br> • Amigos - N:M (recursiva) <br> • Tour - N:M <br> • Notificación - 1:N | Cuenta de usuario registrado.                                                                                                                                                                                                                                                                                                                        |
| **Grupo** <br>       | • Lista de usuarios <br> • Lista de tours <br> • Usuario líder del grupo                                                                                                                                                | • Usuario - N:M <br> • Usuario - 1:M <br> • Tour - N:M                                    | Conjunto de usuarios que pueden contratar tours en conjunto o crear sus propios tour personalizados. La gestión (creación, borrado, definición de más líderes, inclusión y eliminación de usuarios de la lista de amigos) la lleva a cabo un usuario con el rol de "líder", siendo éste el usuario creador del grupo, con posibilidad de ampliación. |
| **Punto de interés** | • Nombre <br> • Descripción <br> • Ciudad <br> • Dirección <br> • Coordenadas <br> • Lista de imágenes <br>                                                                                                             | • Tour - N:M                                                                              | Lugar que a los usuarios del sistema les resulta interesante visitar. Es el elemento básico de los tour, siendo los destinos que el algoritmo utilizará para calcular las rutas.                                                                                                                                                                     |
| **Tour**             | • Nombre <br> • Descripción <br> • Lista de lugares de interés                                                                                                                                                          | • Punto de interés - N:M                                                                  | Conjunto de puntos de interés de la misma temática que se visitan en un orden definido por el sistema para poder recorrerlos en tiempo óptimo. Pueden ser públicos, publicados por un administrador, o privados, organizados por grupos de usuarios que solo dicho grupo puede ver.        • Precio (si es premium)                                  |
| **Notificación**     | • Título <br> • Cuerpo <br> • Leída/No leída                                                                                                                                                                            | • Usuario - N:1                                                                           | Mensajes que alertan al usuario acerca de novedades de su interés dentro de la plataforma. Por ejemplo, solicitudes de amistad, invitaciones a grupos o información sobre nuevos tours públicos.                                                                                                                                                     |
| **Transacción**      | • Concepto <br> • Importe <br> • Estado <br> • Fecha                                                                                                                                                                    | • Usuario - N:1                                                                           | Registro de una operación económica realizada por un usuario dentro de la plataforma.                                                                                                                                                                                                                                                                |

## Permisos de usuarios

| **Rol de usuario** | **Permisos**                                                                                                                                                                                                                                                                                                                                                                                           |
| :----------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Anónimo**        | • Visualización de la página principal. <br> • Consulta de catálogo de tours públicos y puntos de interés. <br> • Registro en la plataforma. <br> • Búsqueda de tours.                                                                                                                                                                                                                                 |
| **Registrado**     | • Gestión completa de su perfil (editar datos, foto) <br> • Gestión de lista de amigos (añadir, eliminar y consultar amigos) <br> • Creación y gestión (invitar a amigos, unirse, eliminar) de grupos de viaje privados. <br> • Creación y edición de tours privados personalizados. <br> • Recepción de notificaciones. <br> • Cálculo de rutas óptimas. <br> • Realización de pagos mediante Stripe. |
| **Administrador**  | • Gestión (creación, lectura, modificación y borrado) de puntos de interés y tours públicos. <br> • Creación de grupos turísticos públicos. <br> • Bloqueo y desbloqueo de usuarios. <br> • Acceso a estadísticas mediante panel de administración.                                                                                                                                                    |

## Imágenes

| **Entidad**          | **Descripción de las imágenes**                                |
| :------------------- | :------------------------------------------------------------- |
| **Usuario**          | • Una imagen de perfil por usuario                             |
| **Punto de interés** | • Una o varias imágenes que muestren el lugar turístico        |
| **Tour**             | • Una imagen de portada representativa del itinerario del tour |
| **Grupo**            | • Una imagen de icono de grupo                                 |

## Gráficos

Todos los gráficos se mostrarán en el panel de administrador.

| **Información a mostrar**                                                                                  | **Tipo de gráfico** |
| :--------------------------------------------------------------------------------------------------------- | :------------------ |
| **Ingresos:** Evolución de los ingresos generados por la plataforma a lo largo del tiempo.                 | Lineal              |
| **Cantidad de puntos de interés:** Evolución del número de puntos de interés disponibles en la plataforma. | Lineal              |
| **Usuarios activos vs bloqueados:** Comparación entre usuarios activos y usuarios bloqueados.              | Tarta               |
| **Evolución de usuarios:** Crecimiento o variación del número total de usuarios registrados.               | Lineal              |

## Tecnología complementaria

Como tecnología complementaria, la plataforma hará uso de la API externa de algún sistema de mapas (por ejemplo, Google Maps) para obtener los datos necesarios para optimizar las rutas de los tours. Asimismo, el sistema utilizará Telegram para enviar notificaciones a los usuarios que lo deseen.

## Algoritmo o consulta avanzada

Como ya se ha descrito anteriormente, el algoritmo avanzado de la aplicación consiste en un algoritmo de optimización de rutas entre varios puntos, tratándose más concretamente de la resolución de una variante Problema del Viajante. Estos cálculos se realizarán a partir de los datos obtenidos mediante la API externa escogida como tecnología complementaria. El algoritmo podrá ejecutarse en dos modalidades: para recorrer los puntos de interés caminando o en coche (ya que las aplicaciones de mapas suelen ofrecer estas rutas por separado). El algoritmo se ejecutará automáticamente una primera vez durante la creación del tour, pero el usuario podrá actualizar el resultado cuando el tour dé comienzo (ejecutando el algoritmo de nuevo) para tener en cuenta posibles obstáculos temporales como atascos, obras accidentes, etc.

# Guía de desarrollo

## Introducción

OptiTour se trata de una aplicación web SPA (Single Page Application). Esta clase de aplicaciones web se caracteriza por contener la interfaz de usuario en un único fichero HTML, que va cambiando según el usuario navega por la aplicación. Estas aplicaciones tienen una navegación más fluida, al no necesitar que el navegador refresque la página con cada interacción, ya que las peticiones al servidor se realizan en segundo plano.

En general, la arquitectura de OptiTour se divide en tres partes diferentes:

- **Cliente**: Se trata de la interfaz que utilizarán los usuarios desde su navegador.
- **Servidor**: Es la parte encargada de manipular y enviar los datos al cliente cuando los necesita. Funciona por medio de una API REST.
- **Base de Datos**: Sistema de persistencia utilizado para almacenar los datos de la aplicación de manera ordenada.

Actualmente, la aplicación se trata de un producto mínimo viable, encontrándose en su versión 0.1. Las funcionalidades implementadas se detallan en [Funcionalidad de la versión 0.1](#funcionalidades-detalladas-de-la-versión-01)

A continuación se presenta un resumen más detallado de las herramientas y tecnologías utilizadas durante el desarrollo:

- **Tipo**: Aplicación Web SPA
- **Tecnologías**
    - **Servidor (*Backend*)**: Lenguaje Java (https://www.java.com/es/) sobre el framework Spring Boot (https://spring.io/projects/spring-boot).
    - **Cliente (*Frontend*)**: Lenguaje TypeScript (https://www.typescriptlang.org/) con librería React (https://es.react.dev/).
        - **Enrutamiento**: React Router. (https://reactrouter.com/)
    - **Base de datos**: MySQL. (https://www.mysql.com/)
- **Herramientas**
    - **Editor de código**: Visual Studio Code. (https://code.visualstudio.com/)
    - **Extensiones auxiliares:**
        - Extension pack for Java. (Debugger for Java, Language Support for Java, Test Runner for Java) (https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-pack)
        - Debugger for Java. (https://marketplace.visualstudio.com/items?itemName=vscjava.vscode-java-debug)
        - Language Support for Java. (https://marketplace.visualstudio.com/items?itemName=redhat.java)
        - Markdown All in One. (https://marketplace.visualstudio.com/items?itemName=yzhang.markdown-all-in-one): Usada para la generación automática del índice de este documento.
        - Spring Boot Extension Pack (Spring Boot Dashboard, Spring Boot Tools, Spring Initializr Java Support) (https://marketplace.visualstudio.com/items?itemName=vmware.vscode-boot-dev-pack)
        - Vitest (https://marketplace.visualstudio.com/items?itemName=vitest.explorer)
    - **Agentes de IA con acceso a los ficheros del proyecto**: Google Antigravity (https://antigravity.google/) y  GitHub Copilot desde el chat integrado de Visual Studio Code (https://github.com/features/copilot)

- **Arquitectura de despliegue**
    - OptiTour sigue una arquitectura cliente-servidor ubicada en dos procesos principales, empaquetados de manera independiente mediante Docker:
        - ***Frontend* (Cliente)**: Una Single Page Application desarrollada en React que sirve la aplicación desde el navegador del usuario.
        - ***Backend* (Servidor)**: Monolito construido con Spring Boot que expone una API REST para procesar la lógica de negocio, incluyendo la comunicación con el servidor externo de mapas y la implementación del algoritmo de cálculo de rutas.
        - **Base de datos**: Base de datos relacional MySQL que actúa como capa de persistencia.

- **Control de calidad**: El proyecto cuenta con una amplia suite de pruebas automáticas para todas y cada una de las funcionalides implementadas en la versión 0.1. Hay pruebas automáticas de diversos tipos, las cuales se exponen a continuación tomando como ejemplo el método getAllTours de la clase TourService. Este control de calidad se realiza tanto en el lado del cliente como del servidor.
    - **Controles de calidad en el servidor**
        - **Test unitarios**: Prueba el método getAllTours mediante un doble de la base de datos. JUnit (https://junit.org/) y Mockito. (https://site.mockito.org/)
          ![Test unitario del servidor](docs/images/tour-service-unit-test.png)
        - **Test de integración**: Se prueba la integración con la base de datos, mediante un contenedor Testcontainers (https://testcontainers.com/) para tener una base de datos temporal que funcione realmente en lugar de un doble. Se necesita que la máquina esté ejecutando Docker para que el test pase.
          ![Test de integración del servidor](docs/images/tour-service-integration-test.png)
        - **Pruebas de sistema End to End para el cliente**: Se utiliza Selenium (https://www.selenium.dev/) para comprobar que el cliente es capaz de recuperar los datos desde la base de datos y dibujarlos por pantalla. Se utiliza Testcontainers de nuevo para la base de datos. Para que el test pase, es necesario que la máquina esté ejecutando cliente, el servidor, y Docker.
          ![Prueba End to End del cliente](docs/images/tour-service-e2e-client-test.png)
        - **Pruebas de sistema End to End para el servidor**: Se utiliza RestAssured. (https://rest-assured.io/) para comprobar que el endpoint /tour/all de la API responde con los datos correctos ante una petición. Se utiliza Testcontainers de nuevo para la base de datos. Para que el test pase, se necesita que la máquina esté ejecutando el servidor y Docker.
          ![Prueba End to End del servidor](docs/images/tour-service-e2e-test.png)
        - **Herramienta de cobertura de código**: Se utiliza Jacoco (https://www.eclemma.org/jacoco/) para generar el informe de cobertura de código de la suite de tests. Se adjunta una captura de pantalla del informe generado por Jacoco al final de la fase 3, con un 89% de cobertura del código de controladores y servicios. Las demás capas se excluyen al no incluir lógica de negocio que pueda medir la calidad del software: 
        
        ![backend-coverage](docs/images/coverage/backend-coverage.png)

        De todos modos, el informe se pude consultar de manera más detallada ejecutando los test con

        ```bash
        mvn clean test
        ```
        y accediendo al archivo `backend/target/site/jacoco/index.html` una vez ejecutados los test.

    - **Controles de calidad en el cliente**: En ambos tipos se utiliza Vitest. (https://vitest.dev/)
        - **Test unitario**: Se prueba que el componente Index es capaz de renderizar los datos que llegan a través de la petición que realiza tour-service. Para ello, se utilizan los dobles que ofrece Vitest para doblar la base de datos.
          ![Test unitario del cliente](docs/images/tour-service-client-unit-test.png)
        - **Test de integración**: Se prueba la integración del cliente con el servidor, comprobando si el cliente realiza la petición correctamente y si es capaz de extraer y renderizar los datos recibidos. Para que este test pase se necesita que la máquina esté ejecutando el servidor.
          ![Test de integración del cliente](docs/images/tour-service-client-integration-test.png)
        - **Cobertura de código (Test Coverage)**: Se mide mediante el proveedor nativo de cobertura de V8 para Vitest (`@vitest/coverage-v8`), evaluando el porcentaje de sentencias, ramas, funciones y líneas cubiertas sobre los componentes y servicios de la aplicación. Se adjunta una captura de pantalla del informe generado por la herramienta al final de la fase 3, con un 77,8% del código probado por las pruebas automáticas:

        ![frontend-coverage](docs/images/coverage/frontend-coverage.png)

        Al igual que con Jacoco, este informe puede generarse ejecutando los test con

        ```bash
        npx vitest run --coverage
        ```

        y accediendo al archivo `frontend/coverage/index.html`

- **Despliegue**:
  - **Empaquetado y distribución**: La aplicación se empaqueta en una **única imagen Docker** mediante un *build* multi-etapa (*multi-stage*) que compila el cliente React y lo sirve como recurso estático desde el servidor Spring Boot en el puerto `443` (HTTPS). Para la orquestación de la aplicación y la base de datos MySQL se utiliza **Docker Compose**. Tanto la imagen como el artefacto OCI de Compose se distribuyen públicamente a través de **DockerHub**:
    - Imagen de la aplicación: [https://hub.docker.com/r/marcoshm851/optitour](https://hub.docker.com/r/marcoshm851/optitour)
    - Artefacto OCI (Docker Compose): [https://hub.docker.com/r/marcoshm851/optitour-compose](https://hub.docker.com/r/marcoshm851/optitour-compose)
  - **Entorno de despliegue**: Como entorno de producción en la nube se ha seleccionado la infraestructura de **Microsoft Azure** (máquina virtual Linux con base de datos gestionada), cuya puesta en marcha definitiva se realizará en la siguiente fase.

**Proceso de desarrollo**: Se utiliza una metodología iterativa e incremental, siguiendo los principios del Manifiesto Ágil, así como buenas prácticas de la Programación Extrema (XP) y Kanban.
  - **Gestión de tareas**: Se ha seguido una organización visual de tareas por fases e iteraciones, dividiendo cada funcionalidad o corrección en entregas incrementales verificadas mediante pruebas automatizadas antes de darlas por finalizadas.
  - **Git**: Se utiliza un repositorio Git en GitHub bajo la estrategia **GitHub Flow**, realizando todo el desarrollo en ramas `feature/*` y `fix/*` e integrando los cambios en `main` exclusivamente mediante *Pull Requests* tras superar los controles de calidad. Hasta la fecha, se han creado e integrado un total de **54 ramas** mediante *Pull Requests* y un total de 350 commits en la rama `main`
  - **Integración y Entrega Continua (CI/CD)**: Se emplean workflows de GitHub Actions tanto para el control de calidad como para la publicación de versiones:
    - **Integración Continua (CI):** Ejecución automática de compilación y tests unitarios en cada *push* a ramas `feature/*` y `fix/*`, y batería completa (unitarios, integración con Testcontainers y E2E con Selenium) como barrera obligatoria en las *Pull Requests* hacia `main`.
    - **Entrega Continua (CD):** Flujo automatizado (`cd.yml` apoyado en el workflow reutilizable `docker-publish-reusable.yml`) que construye y publica la imagen Docker (`marcoshm851/optitour`) y el artefacto OCI (`marcoshm851/optitour-compose`) en DockerHub al integrar cambios en `main` (tag `dev`), al publicar una *release* en GitHub (tags `<versión>` y `latest`) o mediante disparo manual (`workflow_dispatch` con tag `<rama>-<fecha>-<commit>`).
  - **Versionado**: Se sigue el estándar **Semantic Versioning** (`MAJOR.MINOR.PATCH`). Para publicar una nueva versión, antes de crear la *release* en GitHub se actualizan las versiones en `backend/optitour/pom.xml`, `frontend/package.json` y `docker/docker-compose.yml` en la rama `main` para que el código etiquetado coincida con los artefactos publicados en DockerHub. Tras publicar la *release*, se incrementan las versiones en `main` para la siguiente iteración en desarrollo (`0.2.0-SNAPSHOT` / `0.2.0`). El historial detallado de cambios se mantiene en el fichero `CHANGELOG.md`.
    - **Versión `0.0.1` (09/09/2026):** Versión de prueba al cierre de la Fase 2 con la inicialización de los proyectos Spring Boot y React, conexión a MySQL, funcionalidad mínima de lectura de tours, documentación OpenAPI y flujos básicos/completos de CI.
    - **Versión `0.1` (09/12/2026):** Primera versión funcional (MVP) correspondiente a la Fase 3. Incluye autenticación y gestión de roles (Anónimo, Registrado, Administrador), gestión de perfil, administración de usuarios, CRUD completo de Puntos de Interés (POIs) y Tours públicos con imágenes en base de datos, validación de formularios en cliente y servidor, empaquetado unificado en Docker y entrega continua automatizada en DockerHub.
### Arquitectura

En esta sección se muestra la arquitectura de OptiTour, explicando la organización del modelo de datos, así como del cliente y del servidor, mediante diagramas de clases UML.

#### Modelado de datos

![data-model-diagram](docs/images/diagrams/data-model-diagram.jpg)

Se explican a continuación las clases utilizadas:

- **User**: Representa las cuentas de usuario. Actualmente no tiene relaciones con el resto del modelo, pero en versiones posteriores tendrá relaciones de asociación entre usuarios y con la clase Tour (para los tour privados). Se utiliza para que los usuarios puedan registrarse e identificarse en el sistema. Los usuarios tienen su propia imagen de perfil como atributo.
- **PointOfInterest**: Representa la entidad Punto de Interés. Se trata de lugares turísticos destacados que los usuarios de OptiTour tienen interés en visitar. Se incluyen en los Tour, y deben tener asociada al menos una imagen.
- **Tour**: Representa la entidad Tour. Un tour se trat de un conjunto de puntos de interés ubicados en la misma ciudad, que el usuario puede vistiar en conjunto. En el futuro, se implementará un algoritmo para ordenar los puntos de interés y que puedan ser visitados en tiempo óptimo.
- **Image**: Representa una imagen. Toda imagen está asociada o bien a un Tour o bien a un Punto de Interés, nunca a ambos a la vez. Además, una imagen debe estar asociada a una de estas dos entidades. En caso de eliminarse el Tour o Punto de Interés asociado, la imagen se eliminará también.

#### Arquitectura del backend

Como se puede ver a continuación, el backend ha sido implementado siguiendo una arquitectura por capas, representadas por paquetes UML en el siguiente diagrama: 

![backend-arch](docs/images/diagrams/backend-arch.jpg)

Se detallan a continuación las funciones de cada una de las capas mostradas en el diagrama:

- **Controller**: Se trata de la capa que expone las operaciones de la API REST. Sus clases contienen métodos que llaman a los servicios correspondientes para llevar a cabo las operaciones solicitadas a la API.
- **Service**: Esta capa alberga la lógica de negocio. Es donde se implementan las operaciones que los controladores REST exponen. Sus clases contienen métodos que llaman a los repositorios para acceder al sistema de persistencia.
- **Repository**: Capa de acceso a la base de datos. Abstrae el sistema de persistencia a los servicios.
- **Model**: Capa de modelado de datos. Se encuentra más detallada en [Modelado de Datos](#modelado-de-datos).
- **DTO**: Capa que abstrae las clases del modelo de datos, para ser enviadas a través de los controladores. Por simplicidad, solo se incluyen las clases que se relacionan con la capa de mappers y las relaciones con esta capa.
- **Mapper**: Capa encargada de mapear o "traducir" las clases del modelo o dominio a las clases de la capa DTO para su envío a través de los controladores.
- **Security**: Capa que contiene configuraciones de seguridad, como restricciones de permisos a ciertas rutas de la API o configuraciones para la gestión de las sesiones de los usuarios.

#### Arquitectura del frontend

Se presenta la estructura por capas del cliente web en el siguiente diagrama de paquetes UML. Se omiten las relaciones directas entre componentes por simplicidad. Se incluyen sólo algunos de los paquetes y componentes más relevantes:

![frontend-arch](docs/images/diagrams/frontend-arch.jpg)

- **Routes**: Contiene componentes React que representan páginas de la aplicación web, correspondiendo a la página que renderiza una ruta concreta.
- **Components**: Contiene componentes React de diversos elementos web, tales como formularios, el mapa interactivo, el spinner, perfil de usuario, etc. Usualmente son reutilizados en más de un componente de ruta.
- **Service**: Contiene ficheros TypeScript con funciones que encapsulan la integración con la API REST. Existe una función para cada operación que la API es capaz de realizar.
- **dto**: Se trata de una capa que abstrae los tipos de datos que la API envía para poder recibirlos y utilizarlos en el lado del cliente.
- **Schema**: Capa que contiene reglas de validación para que la librería Zod pueda validar los campos según el usuario escribe en ellos.
- **Store**: Contiene el authStore implementado con la libería Zustand. Mantiene almacenados los datos de sesión del usuario, para poder utilizarlos a la hora de renderizar unos componentes u otros según el usario haya iniciado sesión, tenga permisos de administrador, etc.

### Uso de la API REST

La API puede consultarse tanto mediante la documentación OpenAPI como a través de la colección de Postman incluidas en el repositorio:

- **Documentación OpenAPI (local):** [docs/api/index.html](docs/api/index.html)
- **Documentación OpenAPI (online vía Raw.githack):** https://raw.githack.com/codeurjc-students/2026-OptiTour/1286940/docs/api/index.html
- **Colección de Postman:** [docs/api/TFG_OptiTour.postman_collection.json](docs/api/TFG_OptiTour.postman_collection.json)
- **Configuración en Postman:** Para utilizar la colección, se debe iniciar el backend y configurar la variable `baseUrl` con el valor `https://localhost:443/api/v1` (desactivando la verificación de certificados SSL en Postman al tratarse de un certificado autofirmado).
- **Endpoints disponibles:** La API expone operaciones CRUD y de autenticación organizadas por recursos (`/auth`, `/user`, `/tour`, `/point-of-interest`, `/image`).

### Ejecución y edición de código

Estas son las instrucciones para ejecutar la aplicación a partir del código del repositorio (requiere tener instalados **Java 26**, **Maven**, **Node.js** y **MySQL**).

- **Clonación del repositorio**
  Ejecutar por terminal el comando:

  ```bash
  git clone https://github.com/codeurjc-students/2026-OptiTour
  cd 2026-OptiTour
  ```

- **Ejecución de la base de datos**
  El backend utiliza una base de datos MySQL. Es necesario iniciar el servicio de MySQL antes de ejecutar el servidor. La aplicación crea automáticamente la base de datos `optitour` si no existe, utilizando las credenciales configuradas en `application.properties`.

- **Ejecución del servidor**
  Situarse en la carpeta `backend/optitour` y ejecutar por terminal el siguiente comando:

  ```bash
  cd backend/optitour
  mvn spring-boot:run
  ```

  El servidor se inicia por HTTPS en el puerto 443 y la API está disponible bajo el prefijo `/api/v1`.

- **Ejecución del cliente**
  En otra terminal, situarse en la carpeta `frontend` y ejecutar los siguientes comandos:

  ```bash
  cd frontend
  npm install
  npm run dev
  ```

- **Acceso a la página web en local**
  Una vez iniciado el cliente, se puede acceder a la aplicación desde:

  ```text
  http://localhost:5173
  ```

  *(Al utilizar el servidor un certificado SSL autofirmado para HTTPS, es necesario abrir previamente `https://localhost/api/v1/tours` en el navegador y aceptar la advertencia de seguridad para permitir las peticiones desde el cliente).*

### Ejecución del artefacto OCI a partir de Docker compose

#### Requisitos previos e instalación

Para ejecutar el docker compose de la aplicación, es necesario tener instalado Docker Desktop en sistemas operativos Windows y Mac, y Docker y Docker compose en linux, ya que está empaquetada y publicada en DockerHub.

* **Windows:** Instala [Docker Desktop para Windows](https://docs.docker.com/desktop/setup/install/windows-install/) (incluye Docker Engine y Docker Compose v2).
* **macOS:** Instala [Docker Desktop para Mac](https://docs.docker.com/desktop/setup/install/mac-install/) (incluye Docker Engine y Docker Compose v2).
* **Linux:** Instala [Docker Engine](https://docs.docker.com/engine/install/) y el plugin [Docker Compose](https://docs.docker.com/compose/install/linux/) siguiendo la guía oficial de tu distribución.

*(Asegúrate de que el servicio/demonio de Docker esté iniciado y de que ningún otro proceso local esté ocupando el puerto `443` antes de lanzar los comandos).*

#### Acceso a la aplicación web

Para acceder a la aplicación web, se ejecutará uno de los dos comandos indicados a continuación, asumiendo que docker se encuentra en ejecución: 

```bash
# Comando para ejecutar la última versión estable (latest)
docker compose -f oci://marcoshm851/optitour-compose:latest up -d

# Comando para ejecutar la última versión en desarrollo (rama main)
docker compose -f oci://marcoshm851/optitour-compose:dev up -d
```

Una vez iniciada la aplicación, se puede acceder a la misma desde https://localhost/ , en el puerto 443.

#### Ejecutar una versión específica

Si se desea desplegar una versión concreta en lugar de la última disponible, basta con sustituir la etiqueta `latest` por el número de versión deseado (por ejemplo, `0.1`):

```bash
docker compose -f oci://marcoshm851/optitour-compose:0.1 up -d
```

#### Datos de ejemplo 

La aplicación contiene una serie de datos de ejemplo, que se crean desde el servicio `SampleDataService.java`. Se detallan estos datos de ejemplo a continuación:

- 10 usuarios de ejemplo. Para todos ellos, la contraseña es `Demo1234`. Se puede iniciar sesión con ellos utilizando los siguientes correos electrónicos de prueba:
  - carmen@example.com
  - laura@example.com
  - maria@example.com
  - ana@example.com
  - lucia@example.com
  - javier@example.com
  - carlos@example.com
  - david@example.com
  - alejandro@example.com
  - daniel@example.com
- 1 usuario con permisos de administración:
  - Correo: admin@optitour.com
  - Contraseña: Admin1234
- 150 puntos de interés de ejemplo, con 3 imágenes cada uno.
- 30 tours de ejemplo, con 3 imágenes y 5 puntos de interés cada uno.

#### Gestión de los datos de ejemplo y persistencia de la base de datos

El despliegue utiliza un volumen persistente de docker (`mysql-data`) para almacenar la información de la base de datos.

- **Ejecutar conservando las modificaciones realizadas en la base de datos**

Si se detiene la aplicación sin eliminar los volúmenes, en el siguiente arranque se mantendrán todos los cambios realizados en la base de datos:

```bash
docker compose -f oci://marcoshm851/optitour-compose:latest down
docker compose -f oci://marcoshm851/optitour-compose:latest up -d
```

- **Ejecutar restaurando los datos de prueba iniciales**

Si se desea iniciar la aplicación con los datos de ejemplo originales, descartando cualquier cambio realizado, se debe añadir la opción `-v` al detener los contenedores para eliminar el volumen de datos antes de volver a arrancarlos:

```bash
docker compose -f oci://marcoshm851/optitour-compose:latest down -v
docker compose -f oci://marcoshm851/optitour-compose:latest up -d
```

### Despliegue en servidor externo o proveedor Cloud

1. **Preparar la instancia**: Se debe provisionar un servidor Linux, con al menos 2 GB de RAM, y habilitar el tráfico entrante en el puerto 443 por TCP.
2. **Instalar Docker**: Teniendo acceso al servidor, instalar Docker. Como se ha indicado anteriormente, se debe seguir la [documentación oficial](https://docs.docker.com/compose/install/linux/) para Linux.
3. **Recomendado: Configurar contraseña de producción para la base de datos**: Se puede definir una contraseña segura para MySQL mediante variable de entorno:

```bash
export MYSQL_ROOT_PASSWORD="TuContraseñaSeguraDeProduccion"
```

4. Después, se inicia la aplicación desde DockerHub, como ya se ha comentado anteriormente:

```bash
docker compose -f oci://marcoshm851/optitour-compose:latest up -d
```

5. Para acceder a la aplicación, se debe abrir un navegador web y entrar en `https://<IP-PUBLICA-O-DOMINIO>/`

### Uso de herramientas

Visual Studio Code se utiliza como entorno principal para editar el código y ejecutar el proyecto. Las extensiones de Java permiten compilar, ejecutar y depurar el backend, así como ejecutar sus pruebas desde el propio entorno. La extensión de Vitest permite ejecutar y consultar los resultados de las pruebas del frontend.

Docker se utiliza para ejecutar los servicios auxiliares necesarios durante las pruebas de integración y las pruebas End to End, especialmente los contenedores de base de datos gestionados mediante Testcontainers.



### Ejecución de las pruebas
  Las pruebas del backend se ejecutan mediante Maven:

  ```bash
  mvn test
  ```

  Las pruebas del frontend se ejecutan mediante Vitest:

  ```bash
  npm run test
  ```