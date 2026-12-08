# Uso de herramientas de IA

Este documento registra el uso que se le da a diferentes herramientas de inteligencia artificial a lo largo del TFG.

## Fase 1

---

* **Fecha:** Julio 2026
* **Objetivo:** Generación de plantillas de formato Markdown para estructurar la documentación del repositorio.
* **Herramienta:** Cuaderno de Google Gemini
* **Versión concreta:** Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utilizó la IA como asistente de formateo para evitar errores de sintaxis en Markdown. Se le solicitó generar estructuras vacías (tablas, diagrama de Gantt en Mermaid) para rellenarlas manualmente. Un ejemplo de prompt utilizado fue: *"Hazme una tabla plantilla en markdown para rellenarla con todas las entidades con sus relaciones"*, si bien se utilizaron más prompts del estilo para el resto del documento `README.md`.

## Fase 2

---

* **Fecha:** 22/08/2026
* **Objetivo:** Resolución de errores de inicialización.
* **Herramienta:** Cuaderno de Google Gemini
* **Versión concreta:** Gemini 3.1 Pro
* **Cómo ha sido usada:** Se pegaron los *logs* de error de la terminal (error de carga del Driver de `MySQL` en `Spring Boot` y fallos de compilación por importación de archivos `CSS` borrados en `Vite`) para identificar y aplicar rápidamente la configuración faltante.

---

* **Fecha:** 23/08/2026
* **Objetivo:** Resolución de error en la API REST que causaba que todos los id estuvieran a 0 (ver ejemplo debajo).
* **Herramienta:** Cuaderno de Google Gemini
* **Versión concreta:** Gemini 3.1 Pro
* **Cómo ha sido usada:** Uso del prompt *¿Por qué la API REST devuelve a 0 los id?* con el código adjunto.

  {
    "id": 0,
    "name": "Tour 1",
    "description": "Tour de ejemplo numero 1"
  },
  {
    "id": 0,
    "name": "Tour 2",
    "description": "Tour de ejemplo numero 2"
  },
  {
    "id": 0,
    "name": "Tour 3",
    "description": "Tour de ejemplo numero 3"
  },
  {
    "id": 0,
    "name": "Tour 4",
    "description": "Tour de ejemplo numero 4"
  },
  {
    "id": 0,
    "name": "Tour 5",
    "description": "Tour de ejemplo numero 5"
  }

---

* **Fecha:** 24/08/2026
* **Objetivo:** Configuraciones iniciales de `React Router`
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Utilizada para la resolución de errores debidos a una configuración de `React Router` inicial errónea, que impedía que `index.tsx` se renderizara.

---

* **Fecha:** 24/08/2026
* **Objetivo:** Resolución del siguiente error con la API REST: Unexpected token '<', "<!doctype "... is not valid JSON
* **Herramienta:** Chat de Visual Studio Code.
* **Modelo concreto:** GitHub Copilot.
* **Cómo ha sido usada:** Se le pregunta el origen del error mediante el prompt *Explícame este error. No quiero que lo resuelvas, quiero que me expliques por qué sucede.*. La respuesta de la herramienta da a entender que se el problema viene de usar rutas relativas sin especificar la URL completa del backend. La IA incluye en la respuesta información para configurar un proxy de desarrollo.

---

* **Fecha:** 24/08/2026
* **Objetivo:** Configuración de rutas relativas genéricas, pues en el uso anterior la IA configuró el proxy con la ruta "/tour"
* **Herramienta:** Chat de Visual Studio Code.
* **Modelo concreto:** GitHub Copilot.
* **Cómo ha sido usada:** Uso del prompt *«En el futuro habrá más endpoints. ¿No se puede hacer el proxy de una manera más genérica, de modo que pueda usar esa URL sin escribir `localhost` ni tener que hacer un proxy para cada nueva ruta?*, a lo que la IA responde enseñándome a dejar una ruta relativa común en el proxy.

---

* **Fecha:** 26/08/2026
* **Objetivo:** Comprensión del funcionamiento de `Vitest` con DOM Virtual y dobles.
* **Herramienta:** Cuaderno de Google Gemini.
* **Modelo concreto:** Gemini 3.1 Pro.
* **Cómo ha sido usada:** Uso de la IA para clarificar la documentación oficial de `Vitest`. Se le consultó acerca del funcionamiento de un DOM virtual, así como acerca de los conceptos `render`, `screen` y `vi.mock` para su comprensión. Posteriormente, y una vez comprendidos los conceptos necesarios para implementar el test, fue escrito de manera autónoma.

---

* **Fecha:** 27/08/2026
* **Objetivo:** Configuración de `Testcontainers` para `Spring Boot`.
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot.
* **Cómo ha sido usada:** Se utiliza la herramienta debido a problemas para integrar el contenedor de `Testcontainers` con la clase `TourService`. La IA genera las líneas de configuración 45-57 de la clase `TourServiceIntegrationTest`. También enseña cómo usar perfiles para evitar que `SampleDataService` inyecte tours de ejemplo en el contenedor de prueba.

---

* **Fecha:** 29/08/2026
* **Objetivo:** Solución de errores `CORS` en la prueba de integración del frontend con la API REST.
* **Herramienta:** Chat de Visual Studio Code.
* **Modelo concreto:** GitHub Copilot.
* **Cómo ha sido usada:** Se le indicó al sistema el error de CORS: `Access to fetch at 'http://localhost:443/tour/all' from origin 'http://localhost:5173' has been blocked by CORS policy`. La IA explica que el problema no es la ruta sino que el backend no devuelve la cabecera `Access-Control-Allow-Origin`, por lo que el navegador bloquea la solicitud del componente React. Se usa esta ayuda para configurar la política de CORS en Spring Boot y validar la prueba de integración sin mockeo.

---

* **Fecha:** 31/08/2026
* **Fase:** Fase 2
* **Objetivo:** Resolución de dudas sintácticas en Rest Assured y tipado de aserciones en pruebas E2E.
* **Herramienta:** Cuaderno de Google Gemini
* **Versión concreta:** Gemini 3.1 Pro.
* **Cómo ha sido usada:** Consulta sobre la sintaxis de la librería `Rest Assured` (importaciones estáticas, diferencias conceptuales entre `RestAssuredMockMvc` y la ejecución sobre un servidor web en puerto dinámico, y métodos de extracción de arrays `JSON`). Se utilizó la IA para clarificar el manejo de matchers de `Hamcrest` (`hasItems`, `hasSize`) y solucionar una colisión de tipos estricta entre identificadores de tipo `Long` y literales numéricos enteros en las aserciones.

---

* **Fecha:** 03/09/2026
* **Fase:** Fase 2
* **Objetivo:** Selección de base de datos en pruebas E2E
* **Herramienta:** Cuaderno de Google Gemini
* **Versión concreta:** Gemini 3.1 Pro.
* **Cómo ha sido usada:** Se planteó a la IA el dilema de utilizar un servicio de `MySQL` externo en `GitHub Actions` frente al uso de `Testcontainers` para las pruebas de sistema E2E. La IA analizó pros y contras de cada enfoque y argumentó a favor del de `Testcontainers` (indicando que es el estándar en la industria) para garantizar la portabilidad y la reproducibilidad.

---

* **Fecha:** 03/09/2026
* **Fase:** Fase 2
* **Objetivo:** Resolución de errores en el ciclo de vida del Testcontainers y fallos de compilación intermitentes.
* **Herramienta:** Cuaderno de Google Gemini
* **Versión concreta:** Gemini 3.1 Pro.
* **Cómo ha sido usada:** La IA se utilizó como soporte técnico para identificar la causa de excepciones `NoSuchBeanDefinitionException` originadas por una incompatibilidad entre `Java 25` y la librería `MapStruct`.

---

* **Fecha:** 04/09/2026
* **Fase:** Fase 2
* **Objetivo:** Configuración y depuración del workflow completo de integración continua.
* **Herramienta:** Chat de Visual Studio Code.
* **Modelo concreto:** GitHub Copilot.
* **Cómo ha sido usada:** La IA se utilizó como apoyo para resolver problemas relacionados con la configuración de `MySQL` nativo en los runners de `GitHub Actions`, incluyendo la autenticación del usuario `root`, la creación de la base de datos y la configuración de las credenciales utilizadas por `Spring Boot`. También ayudó con otros problemas como condiciones de carrera entre frontend y backend.

## Fase 3

---

* **Fecha:** 17/09/2026
* **Fase:** Fase 3
* **Objetivo:** Maquetación de la interfaz de usuario en frontend
* **Herramienta:** Claude Design.
* **Modelo concreto:** Sonnet 5.
* **Cómo ha sido usada:** Utilizada para maquetar en React los bocetos de pantallas dibujados a mano durante la fase 1. A la IA se le pasan dichos bocetos para que genere a partir de ellos plantillas sin funcionalidad en React, agilizando el desarrollo del diseño estético de la interfaz de usuario.

---

* **Fecha:** 22/09/2026
* **Fase:** Fase 3
* **Objetivo:** Ayuda para implementar urls restringidas y protección de rutas.
* **Herramienta:** Cuderno de Google Gemini.
* **Modelo concreto:** Gemini 3.1 Pro.
* **Cómo ha sido usada:** La IA se utilizó como apoyo para implementar el sistema de rutas protegidas mediante `React Router`, diagnosticar y resolver problemas de caché e hidratación asíncrona con `Zustand`, corregir errores de renderizado condicional en `Layouts` y configurar redirecciones tras el login. En general, la IA se ha usado como asistente o guía, pues siempre se le han hecho indiciaciones de no proporcionar código (exceptuando dudas de sintaxis en `React`), si no de proporcionar validación de ideas.

---

* **Fecha:** 23/09/2026
* **Fase:** Fase 3
* **Objetivo:** Ayuda para implementar los test E2E de servidor.
* **Herramienta:** Cuderno de Google Gemini.
* **Modelo concreto:** Gemini 3.1 Pro.
* **Cómo ha sido usada:** Se utilizó la IA como asistente para implementar los test E2E de servidor, que involucran RestAssured, a raíz de errores con los endpoints de autorización al no conocer cómo usar la librería para recibir las cookies o enviar peticiones POST. 

---

* **Fecha:** 23/09/2026
* **Fase:** Fase 3
* **Objetivo:** Resolución de errores de renderizado y timeouts en pruebas E2E con Selenium.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro 
* **Cómo ha sido usada:** Se recurrió a la IA para depurar y arreglar excepciones de `TimeoutException` al no encontrar elementos del DOM en las pruebas E2E de cliente. La IA analizó los cuellos de botella de renderizado para ajustar los tiempos de espera de `WebDriverWait` y cambiar las estrategias de navegación directa a rutas específicas.

---

* **Fecha:** 23/09/2026
* **Fase:** Fase 3
* **Objetivo:** Corrección y ejecución de pruebas de integración en frontend con Vitest.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro 
* **Cómo ha sido usada:** Se utilizó la IA para resolver errores de petición a los endpoints de autorización, causados por el cambio a HTTPS en el backend

---

* **Fecha:** 23/09/2026
* **Fase:** Fase 3
* **Objetivo:** Depuración del workflow de integración continua (GitHub Actions) y problemas con CORS/SSL.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro 
* **Cómo ha sido usada:** La IA actuó de forma autónoma para investigar y resolver un problema complejo entre el navegador Headless de `Selenium`, problemas de `CORS` provenientes del cambio de HTTP a HTTPS en el backend y los certificados SSL autofirmados en el runner de `GitHub Actions`. Diagnosticó que `Chrome` bloqueaba las peticiones por seguridad e implementó la solución de desactivar HTTPS temporalmente en el entorno de pruebas, permitiendo la ejecución exitosa los test en el entorno CI.

---

* **Fecha:** 25/09/2026
* **Fase:** Fase 3
* **Objetivo:** Generación de tours y usuarios de ejemplo.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro 
* **Cómo ha sido usada:** Se le pide a la IA generar 30 tours de ejemplo, variando entre ciudades españolas y capitales de otros países, y 10 usuarios de ejemplo que combinan diferentes nombres y apellidos españoles.

---

* **Fecha:** 28/09/2026
* **Fase:** Fase 3
* **Objetivo:** Resolución de errores de estado residual en pruebas de integración, excepciones LazyInitializationException y ayuda con certificados SSL locales.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** . La IA corrige de forma autónoma un fallo de estado residual por el que los tests de integración del endopoint `getTourById` fallaban al ejecutarse en conjunto debido a que la base de datos incrementaba el ID y el test buscaba un identificador "1" harcodeado (solucionado obteniéndolo de forma dinámica).

---

* **Fecha:** 29/09/2026
* **Fase:** Fase 3
* **Objetivo:** Resolución de errores de contexto de React Router en pruebas unitarias de frontend con Vitest.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utiliza la IA para solucionar un error en las pruebas unitarias que indicaba que el hook `useLocation()` solo puede usarse dentro de un componente `<Router>`, al formar parte de la librería `React Router`. La herramienta explicó el uso de `<MemoryRouter>` y cómo inyectar rutas ficticias usando la propiedad `initialEntries` para falsear el estado de la URL, proporcionando el siguiente patrón de envoltorio para los tests:
  ```tsx
  render(
      <MemoryRouter initialEntries={["/tour/1"]}>
          <Routes>
              <Route path="/tour/:id" element={<TourDetail />} />
          </Routes>
      </MemoryRouter>
  );
  ```

---

* **Fecha:** 01/10/2026
* **Fase:** Fase 3
* **Objetivo:** Remodelación del navbar de usuario autenticado.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utilizó la IA para pedirle renovar los aspectos estéticos y de accesibilidad del navbar cuando un usuario ha iniciado sesión. Al botón del perfil se le añade un desplegable que permite acceder a todas las páginas del área personal sin tener que pasar por el perfil, eliminando el botón de cerrar sesión para moverlo a este desplegable. El navbar pasa a ser el mismo para administradores, moviendo el botón de panel de admnisitrador al desplegable.

---

* **Fecha:** 03/10/2026
* **Fase:** Fase 3
* **Objetivo:** Guardar imágenes de ejemplo en `SampleDataService`.
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Se le pidió a la IA que añadiese llamadas a los métodos `addImageToTour` y `addImageToPoi` en la clase `SampleDataService` para añadir 540 nuevas imágenes a los tour y puntos de interés.

---

* **Fecha:** 05/10/2026
**Fase:** Fase 3
* **Objetivo:** Remodelación de la página principal.
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Se utiliza la IA para renovar estéticamente la página principal de la aplicación. Para ello, el carrusel de imágenes pasa a ocupar toda la parte superior de la página a modo de portada, mostrando imágenes e información de los 4 primeros tour que se cargan en la primera página de inicio mediante paginación. La lista de tours en cuadrícula junto a la barra de búsqueda quedan ahora debajo del carrusel, y se añade sección para que el usuario acceda directamente a la página de creación de tour, pues hasta ahora solo era posible acceder a través de un botón en la página Mis Tours del usuario registrado, aún tratándose de la principal funcionalidad del proyecto.

---

* **Fecha:** 05/10/2026
**Fase:** Fase 3
* **Objetivo:** Resolución de problemas en GitHub Actions.
* **Herramienta:** Google Antigravty (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utiliza la IA como apoyo para la resolución de múltiples problemas producidos en el sistema de CI:
  * La IA detecta que ciertas imágenes de ejemplo comenzaban por mayúscula: Al usar runners de `GitHub Actions` con `Ubuntu`, el sistema era sensible a mayúsculas y el backend no era capaz de cargar en base de datos las imágenes de ejemplo, causando fallo en los jobs tanto de backend como en frontend.
  * Después, el job de frontend sigue dando fallo. La IA descubre una condición de carrera causada por el gran volumen de imágenes que ahora carga el backend al iniciarse. Aunque anteriormente había un sleep de 30 segundos para segurar que el backend se levantaba antes que el frontend, estos segundos se volvieron insuficientes. Por ello, la IA propuso implementar una espera inteligente, que consulta en bucle cada 5 segundos si el backend ha terminado ya de iniciarse, esperando de este modo sólo el tiempo necesario y asegurando que cuando el frontend se inicie el backend esté completamente operativo. Para ello la IA generó el siguiente código: (complete-workflow.yml, líneas 93-94)
  
  ```yml
  - name: Wait for backend startup
        run: timeout 180 bash -c 'while [[ "$(curl -s -o /dev/null -w ''%{http_code}'' localhost:8080/api/v1/tour/1)" != "200" ]]; do sleep 5; done' || false
  ```

---

* **Fecha:** 08/10/2026
* **Fase:** Fase 3
* **Objetivo:** Implementación de la previsualización de la imagen de perfil en el formulario de registro.
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Se utilizó la IA como guía para implementar la previsualización de una imagen seleccionada antes de enviar el formulario. La IA explicó la diferencia entre el objeto `File`, que se envía al backend mediante `FormData`, y la URL temporal necesaria para mostrarlo en un elemento `img`. Para ello, se utilizó `URL.createObjectURL(file)` al seleccionar el archivo y `URL.revokeObjectURL` para liberar la URL temporal cuando deja de ser necesaria. También se orientó el renderizado condicional para mantener el texto de foto de perfil cuando no se ha seleccionado ninguna imagen.

---

* **Fecha:** 11/10/2026
* **Fase:** Fase 3
* **Objetivo:** Resolución de errores en la prueba E2E de cliente para el registro y acceso al perfil de usuario.
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Se utilizó la IA para investigar un error de acceso denegado (403 Forbidden) que aparecía durante la prueba Selenium del registro de usuario. La IA identificó que las cookies de autenticación se devolvían con los atributos `Secure` y `SameSite=None`, lo que impedía conservar correctamente la sesión al acceder al frontend mediante el proxy HTTP de Vite en desarrollo. Como solución, se configuró el proxy de desarrollo para adaptar las cookies (`SameSite=Lax` y sin `Secure`) y se hizo que la prueba utilizase un correo electrónico único en cada ejecución. Además, se añadió una espera explícita de Selenium para esperar a la navegación posterior al registro. La IA añadió el siguiente bloque de código:(UserServiceClientE2ETest.java, líneas 62-70)

``` java
 wait.until(urlToBe("http://localhost:5173/"));

 // ... 

 WebElement userName = wait.until(
                visibilityOfElementLocated(By.className("ot-my-profile__name")));
        WebElement email = wait.until(visibilityOfElementLocated(By.xpath(
                "//dt[normalize-space()='Correo electrónico']/following-sibling::dd")));
        WebElement phone = wait.until(visibilityOfElementLocated(By.xpath(
                "//dt[normalize-space()='Número de teléfono']/following-sibling::dd")));
```

---

* **Fecha:** 11/10/2026
* **Fase:** Fase 3
* **Objetivo:** Mockeo del hook de Zustand (`useAuthStore`) y resolución de errores de tipos en test unitarios de frontend.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utilizó la IA para resolver problemas con el uso del store en los test de frontend. En las pruebas de integraciónse implementa el mock del hook con `vi.mock("../../src/store/auth-store")`. En las pruebas unitarias (`signup-test.tsx`).
La IA generó los siguientes bloques de código en los test unitarios (signup-integration-test.tsx, líneas 7-29):

``` tsx
const action = vi.hoisted(() => vi.fn());

vi.mock("../../src/service/user-service");
vi.mock("../../src/store/auth-store", () => {
    const doLogin = vi.fn().mockResolvedValue({ id: 10 });
    const refreshProfileImage = vi.fn();
    const useAuthStore = Object.assign(
        vi.fn(() => ({ doLogin, refreshProfileImage })),
        { doLogin, refreshProfileImage }
    );
    return { useAuthStore };
});

const useAuthStore = useAuthStoreOriginal as typeof useAuthStoreOriginal & {
    doLogin: ReturnType<typeof vi.fn>;
    refreshProfileImage: ReturnType<typeof vi.fn>;
};

vi.mock("react-router", () => ({ useNavigate: () => vi.fn() }));
vi.mock("react", async () => {
    const actual = await vi.importActual<typeof import("react")>("react");
    return {
        ...actual,
        useActionState: (
            callback: (state: unknown, formData: FormData) => Promise<unknown>,
            initialState: unknown
        ) => {
            const [state, setState] = actual.useState(initialState);
            action.mockImplementation(async (formData: FormData) => {
                const res = await callback(state, formData);
                await actual.act(async () => {
                    setState(res);
                });
            });
            return [state, action, false];
        }
    };
});
```

Y los siguientes bloques (signup-test, líneas 10-47): 
``` tsx
const action = vi.hoisted(() => vi.fn());

vi.mock("../../src/service/user-service");
vi.mock("../../src/store/auth-store", () => {
    const doLogin = vi.fn().mockResolvedValue({ id: 10 });
    const refreshProfileImage = vi.fn();
    const useAuthStore = Object.assign(
        vi.fn(() => ({ doLogin, refreshProfileImage })),
        { doLogin, refreshProfileImage }
    );
    return { useAuthStore };
});

const useAuthStore = useAuthStoreOriginal as typeof useAuthStoreOriginal & {
    doLogin: ReturnType<typeof vi.fn>;
    refreshProfileImage: ReturnType<typeof vi.fn>;
};

vi.mock("react-router", () => ({ useNavigate: () => vi.fn() }));
vi.mock("react", async () => {
    const actual = await vi.importActual<typeof import("react")>("react");
    return {
        ...actual,
        useActionState: (
            callback: (state: unknown, formData: FormData) => Promise<unknown>,
            initialState: unknown
        ) => {
            const [state, setState] = actual.useState(initialState);
            action.mockImplementation(async (formData: FormData) => {
                const res = await callback(state, formData);
                await actual.act(async () => {
                    setState(res);
                });
            });
            return [state, action, false];
        }
    };
});
```

---

* **Fecha:** 15/10/2026
* **Fase:** Fase 3
* **Objetivo:** Validar en backend los campos de formularios.
* **Herramienta:** Google Gemini
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utilizó la IA para buscar alguna manera de evitar validar campos con grandes estructuras de bloques `if-else` y excpepciones. Propone el uso de `Jakarta Validation`, de modo que con escribir algunas anotaciones en los campos del `DTO` o clase a validar es suficiente para hacer cumplir ciertas reglas en los datos introducidos por el usuario. Además, la IA propone la creación de una clase para simplificar la respuesta generada y reducirla a un objeto `JSON` con un sólo campo de mensaje de error, que puede ser fácilmente mostrado en el lado del cliente. En concreto, la IA genera el código al completo de la clase `GlobalExcetpionHanlder`:

``` java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)

    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> response = new HashMap<>(); 
        FieldError firstError = ex.getBindingResult().getFieldErrors().get(0);
        response.put("message", firstError.getDefaultMessage());

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
}
```

---

* **Fecha:** 17/10/2026
* **Fase:** Fase 3
* **Objetivo:** Validar en frontend los campos de formularios.
* **Herramienta:** Google Gemini
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** De manera similar al anterior uso de IA, se le preguntó a la IA por librerías o sistemas predefinidos que
ya hayan resuelto el problema de la validación de campos de formularios en el cliente. La IA responde recomendando el uso de dos librerías:

- `Zod`: Una librería que, mediante la definición de esquemas y restricciones, puede procesar los datos enviados por los formularios para que cumplan las restricciones indicadas.

- `React Hook Form`: Una librería que ofrece un hook que simplifica la implementación de formularios y permite el uso de `zod` en los mismos. Se sutituye `useActionState` por esta librería.


---

* **Fecha:** 24/10/2026
* **Fase:** Fase 3
* **Objetivo:** Remodelar la página de error
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le piden a la IA modificaciones estéticas para la pantalla de error, como la adición del logo de la web, el aumento de tamaño de toda la interfaz o el color rojo para el botón de cierre de sesión.

---

* **Fecha:** 28/10/2026
* **Fase:** Fase 3
* **Objetivo:** Consulta de librería para gráficos
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le consulta a la IA qué librerías pueden usarse para implementar los gráficos del panel de usuarios.
De varias opciones propuestas, se termina optando por `recharts` por su simplicidad. Además, se usa la IA como asistente para entender
cómo funcionan los gráficos para implementarlos.

---

* **Fecha:** 28/10/2026
* **Fase:** Fase 3
* **Objetivo:** Ayuda con las fechas de ejemplo
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Al implementar el grafico de evolución de usuarios, surge el problema de almacenar las fechas de creación de los usuarios. Una vez resuelto, surge otro problema: si todos los usuarios de ejemplo se crean a la vez, el gráfico sólo muestra un punto. Es por ello que se le consulta a la IA cómo separar la creación de fechas de ejemplo de automatizar la fecha de inserción para usuarios reales. La IA implementa el siguiente código en `User.java` (líneas 34-40), que permite guardar la fecha de inserción en base de datos sólo si el usuario no la tiene ya (si se ha pasado por constructor):

``` java
@PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
```

También genera código para añadir fechas de ejemplo a los usuarios en `SampleDataService`.

---

* **Fecha:** 28/10/2026
* **Fase:** Fase 3
* **Objetivo:** Problemas de arrastre de base de datos en Selenium
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Al implementar test de `Selenium` para la rama del panel de usuario, surge el problema de que los usuarios
creados por un test se arrastran al siguiente. La IA genera el siguiente código: (`UserServiceClientE2ETest.java`, líneas 34-51)

```java
 @BeforeEach
    public void setup() {
        // Clean up any test users to guarantee idempotency and avoid
        // NonUniqueResultException
        repository.findAll().forEach(user -> {
            if ("example@example.com".equals(user.getEmail())
                    || "example2@example.com".equals(user.getEmail())
                    || "example".equals(user.getUserName())
                    || (user.getEmail() != null && user.getEmail().endsWith("@ex.com"))) {
                repository.delete(user);
            }
        });

        repository.findByEmail("carmen@example.com").ifPresent(carmen -> {
            if (carmen.getIsBanned()) {
                carmen.setBanned(false);
                repository.save(carmen);
            }
        });
    }
```

De modo que se reinicia el estado de los usuarios que se utilizan en los test

---

* **Fecha:** 2/11/2026
* **Fase:** Fase 3
* **Objetivo:** Implementar estética del formulario de borrado de usuarios
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le pide a la IA que implemente el código css y tsx necesario para que sea atractivo visualmente. Se le pide a partir de una plantilla con los elementos del formulario crudos, para que no tome decisiones en cuanto a la estructura del mismo.

---

* **Fecha:** 4/11/2026
* **Fase:** Fase 3
* **Objetivo:** Mockear store de autenticación y el hook useNavigate en test de frontend
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le pide a la IA ayuda en los test unitarios de borrado de usuario, al surgir dudas acerca de cómo gestionar el store de autenticación (para extraer la función dologout), así como para el hook useNavigate. La IA responde que la mejor opción es mockearlos, e implementa el siguiente fragmento de código en user-deletion-test.tsx (líneas 11-22):

``` typeScript
const { mockDoLogout, mockNavigate } = vi.hoisted(() => ({
    mockDoLogout: vi.fn().mockResolvedValue(undefined),
    mockNavigate: vi.fn(),
}));

vi.mock("react-router-dom", async () => {
    const actual = await vi.importActual("react-router-dom");
    return {
        ...actual,
        useNavigate: () => mockNavigate,
    };
});
```

---

* **Fecha:** 5/11/2026
* **Fase:** Fase 3
* **Objetivo:** Aplicar acabado estético a la estrucutra de la maqueta del firmulario de edición de constrasña de usuario.
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le pide a la IA que mejore visualmente la maqueta del formulario de edición de contraseña de usuario.

---

* **Fecha:** 7/11/2026
* **Fase:** Fase 3
* **Objetivo:** Reducir líneas de código de pruebas reubicando código repetido en métodos privados.
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot Pro
* **Cómo ha sido usada:** Mediante la escritura manual de tests, se han ido detectando patrones que se repiten en numerosas pruebas. Se le pide a la IA identificar y reubicar estos patrones, ya que realizar este trabajo a mano podría llevar bastante tiempo, siendo posible cometer errores humanos como no eliminar todos los patrones repetidos. La IA actúa siguiendo las indicaciones acerca de qué hacer en cada caso, teniendo permitida la toma de decisiones solo en caso de ser necesario:
  * **Obtener el primer ID de usuario:** Se encapsula en un método privado de cada fichero de pruebas en el que aparece, tanto en las pruebas de integración como en las pruebas E2E de Rest Assured.
  * **Declaración de `WebDriverWait`:** Se convierte en un atributo de la clase y se inicializa en el método `@BeforeEach` de cada fichero de Selenium.
  * **Inicio de sesión en Selenium:** Se encapsula en un método privado de cada fichero de pruebas que accede a URLs protegidas.
  * **Configuración de autenticación en las pruebas de integración del frontend:** Se reubica en el nuevo fichero `integration-test-setup.ts`, que importan las pruebas que necesitan autenticación. Este helper centraliza el `cookieJar`, la interceptación de `fetch`, la conservación de las cookies de sesión y la función `loginAs`.

En las pruebas que renderizan componentes dependientes del store persistente de `Zustand`, se mantiene un mock local de `zustand/middleware` para sustituir `persist` y se define un `localStorage` en memoria. Esto evita que `Vitest` falle por la ausencia de un `localStorage` real en `Node` y permite probar los componentes sin cambiar el código de producción.

---

* **Fecha:** 5/11/2026
* **Fase:** Fase 3
* **Objetivo:** Clarificar separación entre entradas de AI_USAGE.md
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot Pro
* **Cómo ha sido usada:** Se le pide a la IA que aplique separadores entre cada entrada del presente documento, debido a que se detectó que todas las entradas de usos de IA se encontraban juntos y era complicado para el lector distinguirlas. Se aprovecha para pedirle que aplique `este formato` a referencias a ficheros y códigos a lo largo del documento.

--

* **Fecha:** 6/11/2026
* **Fase:** Fase 3
* **Objetivo:** Estética del formulario de cambio de contraseña
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini Pro 3.1
* **Cómo ha sido usada:** Se utiliza la IA para que mejore el acabado estético del formulario de cambio de contraseña, a partir de una plantilla con la estructura y elementos del formulario definidos.

---

* **Fecha:** 8/11/2026
* **Fase:** Fase 3
* **Objetivo:** Obtener información de cómo implementar modales con React Bootstrap
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini Pro 3.1
* **Cómo ha sido usada:** Se le pide a la IA una explicación de cómo crear modales con React Bootstrap. La IA explica el funcionamiento del componente Modal de React Bootstrap, así como la manera de activar modales al navegar entre pantallas: enviando un json en el hook de useNavigate con información que se puede rescatar en la página destino mediante el hook location (accediendo a esta información en su propiedad state), siendo todo ello posible gracias a la API del historial del navegador.

---

* **Fecha:** 8/11/2026
* **Fase:** Fase 3
* **Objetivo:** Actualizar test para tener en cuenta los modales
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini Pro 3.1
* **Cómo ha sido usada:** Debido al rápido crecimiento de la suite de test del proyecto, para actualizar todos los test afectados por los nuevos modales, se le pida a la IA que repase y actualice aquellos test que se hayan podido ver afectados.

---

* **Fecha:** 10/11/2026
* **Fase:** Fase 3
* **Objetivo:** Resolver problemas en el workflow completo de backend en CI
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini Pro 3.1
* **Cómo ha sido usada:** Se utiliza la IA para que repase los test de backend, ya que no pasan en el sistema de CI. Como sí pasan en la máquina usada para el desarrollo, la detección de estos errores es complicada, por lo que tras varios intentos de ejecuión en CI sin éxito, se delega esta detección de errores a la IA.

---

* **Fecha:** 12/11/2026
* **Fase:** Fase 3
* **Objetivo:** Estética de la lista de imágenes del formulario de creación de POI
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot Pro
* **Cómo ha sido usada:** Se utiliza la IA para que ajuste el tamaño y colocación de las previsualizaciones de imágenes que se encuentran en el formulario de creación de punto de interés.

---

* **Fecha:** 14/11/2026
* **Fase:** Fase 3
* **Objetivo:** Implementación de test de validación de campos
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot Pro
* **Cómo ha sido usada:** Si bien en el caso del registro de usuario las pruebas automáticas de validación de campos se implementaron de manera manual, para los puntos de interés se optó por implementar el primero manualmente y pedirle a la IA implementar el resto basándose en este primer test; ya que son test de código repetitivo cuya implementación manual puede alargarse en el tiempo. Se usa la IA para implementar esta clase de test tanto en los test E2E en backend como en los test de integración en frontend.

---

* **Fecha:** 14/11/2026
* **Fase:** Fase 3
* **Objetivo:** Resolver timeout en prueba E2E de creación de punto de interés en GitHub Actions
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** El test E2E de creación de puntos de interés pasaba correctamente en local, pero fallaba de forma constante en GitHub Actions por un timeout de 15 segundos al intentar enviar el formulario. Se utilizó la IA para investigar el motivo volcando los logs del navegador en el fallo. La IA descubrió que en CI, al arrancar Vite sin caché previa en modo dev, la carga de la ruta de creación de POIs provocaba un error HTTP 504 (*Outdated Optimize Dep*), lo que hacía que React Router recargara la página automáticamente y borrara los datos mientras Selenium escribía. Para solucionarlo, la IA configuró `optimizeDeps` en `vite.config.ts` preempaquetando todas las dependencias del proyecto al inicio para evitar recargas, además de añadir comprobaciones en el formulario para evitar envíos dobles.

--- 

* **Fecha:** 16/11/2026
* **Fase:** Fase 3
* **Objetivo:** Generación de números pseudoaleatorios en backend
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le pregunta a la IA por una forma de generar números pseudoaleatorios en Java. La IA contesta con el uso de `ThreadLocalRandom`, explicando que es una mejor opción que usar `new Random()` para poder gestionar mútlples peticiones a la vez, dado que se trata de un servicio web. Con las herramientas y explicaciones proporcionadas por la IA se procede a la implementación de manera manual del método de servicio `getRandomId()`.

---

* **Fecha:** 17/11/2026
* **Fase:** Fase 3
* **Objetivo:** Limpieza de datos residuales y restauración del estado de la base de datos en pruebas E2E de Selenium
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Al ejecutar las pruebas E2E de `Selenium` contra la base de datos de desarrollo, los tests dejaban registros residuales (nuevos puntos de interés y usuarios de prueba creados) y eliminaban datos por defecto del sistema (como el punto de interés *"Museo del Prado"*, sus imágenes y su relación con el tour de Madrid), obligando a reiniciar la base de datos manualmente. Se recurre a la IA para solucionar este problema de persistencia en `UserServiceClientE2ETest.java` y `PointOfInterestServiceClientE2ETest.java`. La IA implementa mecanismos automatizados en `@BeforeEach` y `@AfterEach` para limpiar los datos creados y restaurar los datos por defecto eliminados. En `PointOfInterestServiceClientE2ETest.java` (líneas 94-158), la IA generó los métodos `deleteTestPois()` y `restoreDefaultPois()`:

```java
    private void deleteTestPois() {
        try {
            List<PointOfInterest> testPois = repository.findAll().stream()
                    .filter(poi -> poi.getName() != null
                            && (poi.getName().startsWith("New POI ") || poi.getName().startsWith("Test POI ")))
                    .toList();

            for (PointOfInterest poi : testPois) {
                try {
                    poiService.deletePoiById(poi.getId());
                } catch (Exception e) {
                    repository.delete(poi);
                }
            }
            repository.flush();
        } catch (Exception e) {
            System.err.println("Could not delete test POIs: " + e.getMessage());
        }
    }

    private void restoreDefaultPois() {
        try {
            transactionTemplate.executeWithoutResult(status -> {
                boolean missingPrado = repository.findByName("Museo del Prado").isEmpty();
                if (missingPrado) {
                    jdbcTemplate.update(
                            "INSERT INTO point_of_interest (id, name, description, city, address, coords, created_at) "
                                    + "VALUES (1, 'Museo del Prado', 'Pinacoteca con obras maestras de Velázquez y Goya.', "
                                    + "'Madrid', 'Calle de Ruiz de Alarcón, 23', '40.4137818,-3.6921271', NOW())");
                }

                PointOfInterest prado = repository.findById(1L).orElse(null);
                if (prado != null) {
                    tourRepository.findAll().stream()
                            .filter(t -> "Madrid, España".equals(t.getName()))
                            .findFirst()
                            .ifPresent(madridTour -> {
                                if (madridTour.getPois().stream().noneMatch(p -> p.getId() == 1L)) {
                                    madridTour.getPois().add(0, prado);
                                    tourRepository.save(madridTour);
                                }
                            });

                    Integer imageCount = jdbcTemplate.queryForObject(
                            "SELECT COUNT(*) FROM image WHERE poi_id = 1", Integer.class);
                    if (imageCount == null || imageCount == 0) {
                        for (int i = 1; i <= 3; i++) {
                            try {
                                Resource imgRes = new ClassPathResource(
                                        "/sample-images/poi/madrid/museo-del-prado/museo-del-prado-" + i + ".jpg");
                                if (imgRes.exists()) {
                                    Image createdImage = imageService.createImage(imgRes.getInputStream());
                                    createdImage.setPoi(prado);
                                    imageService.saveImage(createdImage);
                                }
                            } catch (Exception ignored) {
                            }
                        }
                    }
                }
            });
        } catch (Exception e) {
            System.err.println("Could not restore default POIs: " + e.getMessage());
        }
    }
```

De esta forma, `deleteTestPois()` localiza y elimina en cascada (junto a sus imágenes y asociaciones) cualquier POI creado durante las pruebas mediante `poiService.deletePoiById()`, y `restoreDefaultPois()` comprueba dentro de una transacción (`TransactionTemplate`) si *"Museo del Prado"* (ID 1) fue eliminado por el test de borrado, reinsertándolo en la base de datos con su ID original mediante `JdbcTemplate`, vinculándolo nuevamente al tour correspondiente y recuperando sus imágenes desde los recursos del classpath. Asimismo, en `UserServiceClientE2ETest.java` (líneas 86-133) se aplicó un filtro similar mediante un conjunto de correos por defecto (`DEFAULT_USER_EMAILS`) para eliminar cualquier usuario que no se encuentre entre los datos iniciales y restaurar el estado de los administradores y usuarios modificados.

---

* **Fecha:** 16/11/2026
* **Fase:** Fase 3
* **Objetivo:** Generación de números pseudoaleatorios en backend
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le pregunta a la IA la causa del siguiente error en la ejecución de test en GitHub Actions: 

```bash
mysql: [Warning] Using a password on the command line interface can be insecure.
ERROR 1524 (HY000) at line 2: Plugin 'mysql_native_password' is not loaded
```

La IA explica que el problema viene de la reciente actualizaión de la versión de MySQL en los runners, versión en la que el plugin `mysql_native_password` viene deshabilitado por defecto.
La IA realiza el siguiente cambio en los workflows afectados: (complete-workflow.yml, lineas 45 y 81)

``` sql
ALTER USER 'root'@'localhost' IDENTIFIED BY 'tfgOptitour';
```

--- 

* **Fecha:** 17/11/2026
* **Fase:** Fase 3
* **Objetivo:** Refactorizar formulario de edición
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Para implementar el formulario de edición de puntos de interés en frontend, se decide reaprovechar el formulario creado para la creación de esta entidad. Sin embargo, este formulario no fue implementado en un componente propio (si no que se encontraba directamente en el componente de ruta de creación). Teniendo esto en cuenta, se le pide a la IA que mueva este formulario a un nuevo componente en la carpeta `components`, de modo que pueda ser utilizado en cualquier ruta.

--- 

* **Fecha:** 17/11/2026
* **Fase:** Fase 3
* **Objetivo:** Eliminación de imágenes de un punto de interés
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le pide a la IA un método para filtrar elementos de una lista en Java. La IA explica el método `removeIf` de la clase `Collection`, el cual es similar a la función `filter` de TypeScript. La IA genera el siguiente código: 

``` java
boolean removed = target.getImages().removeIf(image -> {
            if (image.getId() == imageId) {
                image.setPoi(null);
                return true;
            }
            return false;
        });
```

---

* **Fecha:** 17/11/2026
* **Fase:** Fase 3
* **Objetivo:** Nuevo componente de barra de botones de página
* **Herramienta:** Google Antigravity (con acceso a los ficheros del proyecto)
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le pide a la IA que implemente un nuevo componente con botones de página para el panel de gestión de tours. Se opta por esta forma de paginación ya que, durante la implementación de los paneles de gestión de usuario y puntos de interés, se observó que llegar a consultar elementos de las últimas páginas puede llegar a hacerse pesado mediante el botón de cargar más, por lo que en próximas ramas se ha decidio sustituir ese sistema por una barra de botones de página. 

Por lo tanto, se le pide a la IA que implemente tanto la parte estética como la lógica que gestiona la pulsación de los botones y cuántos botones aparecen mediante props. Genera en su totalidad el código de los archivos `pagination-nar.tsx` y `pagination-bar.css`. No obstante, la lógica de navegación de páginas e integración con backend se implementan de manera manual.

---

* **Fecha:** 30/11/2026
* **Fase:** Fase 3
* **Objetivo:** Información acerca de mapa interactivo
* **Herramienta:** Cuaderno de Google Gemini
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se le pregunta a la IA por una manera de crear un mapa interactivo con más de un marcador en el constructor de tours, que sirva para poder dibujar la ruta optimizada en el futuro cuando el algoritmo de optimización sea implementado. La IA responde recomendando el uso de la librería Leaflet (mediante `react-leaflet`), con teselas de Open Street Map, y explica cómo este componente puede dibujar marcadores a partir de una lista de puntos de interés.

---

* **Fecha:** 1/12/2026
* **Fase:** Fase 3
* **Objetivo:** Maquetar nuevo formulario de creación de tours
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Se le pide a la IA la maqueta del formulario que aparece al pulsar cualquiera de los botones de cálculo de ruta (a pie o en coche). La transición entre lista de puntos de interés e integración con el backend son implementados manualmente.

---

* **Fecha:** 1/12/2026
* **Fase:** Fase 3
* **Objetivo:** Reaprovechar lógica de subida de imágenes desde el frontend
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Dado que se necesita de nuevo un componente que permita cargar más de una imagen en un formulario, se le pide a la IA que mueva la lógica ya implementada en el formulario de creación de punto de interés a un nuevo componente que es reutilizado en ambos formularios. De este modo, la IA crea el componente ImageField, a partir del código preexistente del formulario de creación de punto de interés.

---

* **Fecha:** 2/12/2026
* **Fase:** Fase 3
* **Objetivo:** Restringir el acceso al constructor de tours a usuarios no administradores de manera temporal.
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Dado que la creación de tours privados para usuarios registrados se trata de una funcionalidad de la Fase 4, de manera temporal la creación de tours queda temporalmente limitada a usuarios con premisos de administrador. Para ello, se le pide a la IA que escriba un nuevo layout con navbar y footer limitado a administradores, para incluir la ruta del constructor de tours en dicho layout. Además, se elimina el botón de creación de tour de la página de inicio para usuarios anónimos y registrados sin permisos de administrador.

---

* **Fecha:** 2/12/2026
* **Fase:** Fase 3
* **Objetivo:** Reorganización de pruebas automáticas en frontend
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Se le pide a la IA que reorganice, sin modificar el código, los test unitarios y de integración en frontend, ya que durante el desarrollo no se siguió una manera estándar de ordenarlos al igual que para los test de backend. La estructura resultante agrupa las pruebas por tipo y funcionalidad:

```text
frontend/test/
├── integration/
│   ├── auth/
│   │   └── signup-integration-test.tsx
│   ├── point-of-interest/
│   │   └── point-of-interest-integration-test.tsx
│   ├── tour/
│   │   ├── index-integration-test.tsx
│   │   └── tour-management-integration-test.tsx
│   ├── user/
│   │   ├── password-edition-integration-test.tsx
│   │   ├── user-deletion-integration-test.tsx
│   │   ├── user-edition-integration-test.tsx
│   │   └── user-panel-integration-test.tsx
│   └── integration-test-setup.ts
└── unit/
    ├── auth/
    │   ├── auth-test.tsx
    │   ├── protected-layout-test.tsx
    │   └── signup-test.tsx
    ├── point-of-interest/
    │   ├── poi-fields-card-test.tsx
    │   └── point-of-interest-test.tsx
    ├── shared/
    │   ├── image-carousel-test.tsx
    │   ├── image-upload-field-test.tsx
    │   ├── page-titles-test.tsx
    │   └── pagination-bar-test.tsx
    ├── tour/
    │   ├── route-builder-test.tsx
    │   ├── route-schema-test.tsx
    │   └── tour-service-test.tsx
    └── user/
        ├── password-edition-test.tsx
        ├── user-deletion-test.tsx
        ├── user-edition-test.tsx
        └── user-panel-test.tsx
```

--- 

* **Fecha:** 5/12/2026
* **Fase:** Fase 3
* **Objetivo:** Reubicar constructor de tours en un componente separado de la ruta
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Para implementar en frontend la edición de tour, se decide reutilzar el constructor de tours implementado para la creación de los mismos. No obstante, se encontraba directamente implementado en el componente de la ruta de creación de tour. Por lo que se le pide a la IA que lo mueva a un componente separado para que sea fácilmente reutilizable por ambas rutas. Además, la IA implementa también el componente de la ruta `/admin/tours/edit/:id` como contenedor del nuevo componente para editar.

De este modo, la IA crea el fichero `tour-builder.tsx` para mover código a él, y crea e implementa `tour-builder.css` y `edit-tour.tsx`

--- 

* **Fecha:** 5/12/2026
* **Fase:** Fase 3
* **Objetivo:** Crear etiqueta de usuario administrador
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Se le pide a la IA implementar el apartado estético de las etiquetas de administrador que aparecen en el gestor de usuarios y páginas de perfil.

---

* **Fecha:** 5/12/2026
* **Fase:** Fase 3
* **Objetivo:** Crear etiqueta de usuario administrador
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Durante la implementación de estas etiquetas de administrador, se detecta que los test de integración de frontend dejan rastro en la base de datos utilizada durante el desarrollo. Se le pide a la IA que maneje esta situación para que la base de datos quede intacta tras ejecutar estos test. La IA añade varias funciones en el fichero `integration-test-setup.ts` para manejar este problema, por lo que ahora no queda rastro de la ejecución de los test en la base de datos.

---

* **Fecha:** 6/12/2026
* **Fase:** Fase 3
* **Objetivo:** Eliminar posibilidad de crear tours y pois mediante API REST
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Durante el pulido final de la fase 3, se detecta que es posible crear tours y puntos de interés sin imágnes, mediante la API REST, ya que desde el cliente web esto no es posible. Se le pregunta a la IA cómo se puede resolver este problema sin tener que rediseñar todos los endpoints para que acepten datos y ficheros simultáneamente. La IA propone mantener los endpoints de creación y adición de imágenes por separado, pero que los objetos creados sin imagen queden temporalmente "bloqueados". De este modo, los tours y los puntos de interés sin imagen se consideran incompletos: quedan guardados en base de datos a la espera de ser completados con al menos una imagen, y la IA añade varios filtros (con sentencias condicionales) en los servicios, controladores y repositorios para asegurar que el cliente web nunca recibirá estos datos. Ni siquiera serán tratados como existentes al buscarlos directamente por url utilizando su id. De esta forma, se obliga al usuario de la API a añadir siempre una imagen a los tours y puntos de interés creados, sin necesidad de rediseñar los endpoints separados que ya existían.

---

* **Fecha:** 7/12/2026
* **Fase:** Fase 3
* **Objetivo:** Corrección de error: la sesión se cerraba al editar el correo electrónico de un usuario registrado
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Durante la revisión final de la fase 3, se detecta un error que causa un cierre de sesión al editar el correo electrónico de un usuario. Se le pregunta a la IA por qué sucede esto, y responde que es debido a que el token JWT depende del correo electrónico del usuario que ha iniciado sesión, por lo que al cambiarlo y pasar el correo a ser inexistente, la sesión termina cerrando al no saber a quién corresponde el correo antiguo. La IA lo arregla haciendo que se refresque el token en el endpoint de edición, generando las siguientes líneas: (`UserController.java`, lineas 159-163):

```java
User updatedUser = userService.editLoggedUser(loggedEmail, editedUser);
        if (!updatedUser.getEmail().equals(loggedEmail)) {
            userLoginService.renewTokens(response, updatedUser.getEmail());
        }
        return mapper.toDTO(updatedUser);
```

Y las siguientes líneas en el servicio de login: (`UserLoginService.java`, lineas 53-55):

```java
public void renewTokens(HttpServletResponse response, String email) {
		UserDetails user = userDetailsService.loadUserByUsername(email);
		addTokenCookies(response, user);
	}
```
(`UserLoginService.java`, lineas 102-106)
```java
	private void addTokenCookies(HttpServletResponse response, UserDetails user) {
		response.addCookie(buildTokenCookie(TokenType.ACCESS, jwtTokenProvider.generateAccessToken(user)));
		response.addCookie(buildTokenCookie(TokenType.REFRESH, jwtTokenProvider.generateRefreshToken(user)));
	}
```

---

* **Fecha:** 7/12/2026
* **Fase:** Fase 3
* **Objetivo:** Corrección de error: la sesión se cerraba al editar el correo electrónico de un usuario registrado
* **Herramienta:** Chat de Visual Studio Code
* **Modelo concreto:** GitHub Copilot
* **Cómo ha sido usada:** Durante la revisión final de la fase 3, se detecta un error gráfico en el constructor de tours, que causaba que al añadir puntos de interés adicionales (a parte de los generados por `SampleDataService.java`), el frontend recibía la nueva página, pero debido a un desajuste en la relación entre el componente de la barra de botones de paginación y el tamaño de la pantalla, no se dibujaba el botón nuevo, por lo que en ordenadores portátiles o tablets no era posible añadir puntos de interés nuevos a un tour. La IA lo resulve añadiendo código javascript que ajusta el tamaño del componente, generando las siguientes líneas: (`pagination-bar.tsx`, lineas 112-123):

```tsx
const updateLayout = () => {
            const measuredWidth = element?.getBoundingClientRect().width ?? 0;
            if (measuredWidth > 0) {
                setAvailableWidth(measuredWidth);
            }

            const measuredSlotWidth = Array.from(
                element?.querySelectorAll<HTMLElement>('.ot-pagination-bar__item') ?? []
            ).reduce((maxWidth, item) => Math.max(maxWidth, item.getBoundingClientRect().width), 0);
            if (measuredSlotWidth > 0) {
                setSlotWidth(Math.ceil(measuredSlotWidth));
            }
};
```
---

* **Fecha:** 8/12/2026
* **Fase:** Fase 3
* **Objetivo:** Corrección de error en el test E2E de cliente de borrado de tours
* **Herramienta:** Cuaderno de Google Gemini
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se recurre a la IA para obtener información de cómo implementar los workflows de entrega continua sin repetir lógica. La IA responde sugiriendo usar un workflow reutilizable, el cual contiene el procedimiento para construir y publicar tanto la imagen docker de la aplicación como el docker compose con la base de datos (`docker-publish-reusable.yml`). Este workflow se reutiliza en `cd.yml`, aceptando diferentes tags como input según el workflow se dispare con un merge a main, un workflow dispatch o una release. La IA también ayuda con la generación de scripts de bash para facilitar estas tareas.

---

* **Fecha:** 8/12/2026
* **Fase:** Fase 3
* **Objetivo:** Obtener información sobre cómo analizar la cobertura de test en frontend
* **Herramienta:** Google Antigravity
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utiliza la IA desde la web para preguntarle cómo obtener un informe de cobertura de código parecido al que genera Jacoco. La IA responde recomendando el uso del proveedor de cobertura de Vitest  `@vitest/coverage-v8`. Con el uso de este módulo, es posible generar un informe HTML similar al de Jacoco, mediante el siguiente comando de terminal:

```bash
npx vitest run --coverage
```

---

* **Fecha:** 8/12/2026
* **Fase:** Fase 3
* **Objetivo:** Corrección de error en el test E2E de cliente de borrado de tours
* **Herramienta:** Google Antigravity
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utiliza el agente para diagnosticar el `TimeoutException` en `TourServiceClientE2ETest`.`deleteTourClientE2ETest`. La IA identifica una condición de carrera al pulsar el botón de la última página durante el renderizado inicial y las animaciones de la lista en /admin/tours, así como la dependencia de tourRepository.count() para calcular la última página. Con ayuda del agente se modificó el test para esperar a la carga de la lista inicial, obtener el botón de la última página directamente de `.ot-pagination-bar`, hacer scroll y clic dentro de un `wait.unti`l reintentando de forma segura cuando el spinner no está activo, verificando que el botón queda marcado con `aria-current='page'` antes de buscar el tour a eliminar. La IA generera las siguientes líneas (TourServiceClientE2ETest, lineas 347-369):

```java
        List<WebElement> pageButtons = driver
                .findElements(By.cssSelector(".ot-pagination-bar button.ot-pagination-bar__btn"));
        if (pageButtons.size() > 1) {
            String lastPageAriaLabel = pageButtons.get(pageButtons.size() - 1).getAttribute("aria-label");
            By targetPageSelector = By
                    .cssSelector("button[aria-label='" + lastPageAriaLabel + "'][aria-current='page']");
            wait.until(d -> {
                if (!d.findElements(targetPageSelector).isEmpty()) {
                    return true;
                }
                if (d.findElements(By.className("ot-spinner-wrap")).isEmpty()) {
                    List<WebElement> buttons = d
                            .findElements(By.cssSelector(".ot-pagination-bar button.ot-pagination-bar__btn"));
                    if (!buttons.isEmpty()) {
                        WebElement btn = buttons.get(buttons.size() - 1);
                        ((JavascriptExecutor) d).executeScript("arguments[0].scrollIntoView({block: 'center'});", btn);
                        ((JavascriptExecutor) d).executeScript("arguments[0].click();", btn);
                    }
                }
                return !d.findElements(targetPageSelector).isEmpty();
            });
```

---

* **Fecha:** 8/12/2026
* **Fase:** Fase 3
* **Objetivo:** Corrección de error en test de Selenium de contador en gestor de puntos de interés.
* **Herramienta:** Google Antigravity
* **Modelo concreto:** Google Gemini 3.1 Pro
* **Cómo ha sido usada:** Se utiliza la IA para encontrar la causa de un error en `PointOfInterestServiceClientE2ETest`, en el test `poiManagementAmmountClientE2ETest`. La IA determina que el error es debido a que el componente `StatCard` siempre renderiza primero a 0 el contador. Para arreglaro, la IA espera a que el título primero esté disponible, usando `.ot-list-item__title`, para asegurar que cuando se lea el valor del contador ya haya subido a la cifra esperada.