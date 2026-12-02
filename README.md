# MACRODATA Perú

## Plataforma web de análisis macroeconómico e inversión pública

Proyecto universitario que integra información del **Banco Central de Reserva del Perú (BCRP)** y del **Ministerio de Economía y Finanzas (MEF)** mediante una aplicación web. Permite consultar series económicas, visualizar su evolución y explorar registros de ejecución del gasto público por departamento.

La solución utiliza **React** para la interfaz y **Spring Boot** para una API intermediaria que consulta las fuentes institucionales. El proyecto permite estudiar la separación de responsabilidades, el consumo de servicios HTTP y la integración de datos bajo un enfoque de arquitectura orientada a servicios (SOA).

> **Estado del proyecto:** prototipo académico. Este documento describe las funcionalidades presentes en el código. La disponibilidad de información depende de las respuestas de los proveedores externos; el resumen presupuestario está implementado en la API y aún no está integrado en la pantalla.

## Contenido

- [1. Problema y objetivos](#1-problema-y-objetivos)
- [2. Funcionalidades y alcance](#2-funcionalidades-y-alcance)
- [3. Tecnologías utilizadas](#3-tecnologías-utilizadas)
- [4. Arquitectura y enfoque SOA](#4-arquitectura-y-enfoque-soa)
- [5. Estructura del proyecto](#5-estructura-del-proyecto)
- [6. Requisitos e inicio local](#6-requisitos-e-inicio-local)
- [7. API del proyecto](#7-api-del-proyecto)
- [8. Datos y cálculos](#8-datos-y-cálculos)
- [9. Verificación y demostración](#9-verificación-y-demostración)
- [10. Solución de problemas](#10-solución-de-problemas)
- [11. Limitaciones y trabajo futuro](#11-limitaciones-y-trabajo-futuro)

## 1. Problema y objetivos

### Problema abordado

La información macroeconómica y presupuestaria proviene de sistemas institucionales distintos, con estructuras y mecanismos de consulta propios. Para estudiarla en conjunto se necesita una aplicación que conecte esas fuentes y presente sus resultados en una interfaz común.

### Objetivo general

Desarrollar una plataforma web que integre servicios del BCRP y del MEF para facilitar la consulta y visualización de información económica y de ejecución presupuestaria del Perú.

### Objetivos específicos

- Consumir series del BCRP desde un backend Java.
- Consultar registros de ejecución del gasto del MEF por departamento.
- Representar las series económicas mediante gráficos históricos.
- Comparar el último valor disponible de una serie con el anterior.
- Exponer un servicio de resumen de montos presupuestarios por departamento y año.
- Aplicar separación entre presentación, exposición de endpoints e integración con proveedores.

## 2. Funcionalidades y alcance

| Funcionalidad | Implementación actual |
| --- | --- |
| Dashboard | Panel con indicadores, gráficos, comparación de periodos y estado de consultas. |
| Tipo de cambio | Consulta la serie BCRP `PD04638PD` y presenta el último valor válido recibido. |
| Serie presentada como inflación | Consulta la serie BCRP `PN01273PM`; la interfaz muestra el valor de la serie sin especificar una tasa mensual o interanual. |
| Gráficos históricos | Muestran hasta los últimos 24 registros válidos de cada serie recibida. |
| Comparación de periodos | Calcula la diferencia entre los dos últimos registros válidos e indica si aumentó, disminuyó o se mantuvo. |
| Consulta de gasto público | Filtra por departamento; la selección inicial es Arequipa. |
| Tabla del MEF | El backend solicita hasta 100 registros y la interfaz muestra los primeros cinco. |
| Resumen presupuestario | Endpoint con PIA, PIM, devengado y porcentaje de ejecución; disponible para consulta directa a la API. |
| Estado del backend | Endpoint local que responde con un mensaje y estado `OK`. |

La aplicación no incorpora base de datos, cuentas de usuario ni almacenamiento histórico propio. El código consultado tampoco aplica un filtro específico de proyectos de inversión: la tabla consume registros de ejecución del gasto. Esto debe considerarse al interpretar el alcance del título del proyecto.

## 3. Tecnologías utilizadas

Las versiones indicadas corresponden a las declaraciones del repositorio, no a una afirmación de que sean las últimas disponibles.

| Capa | Tecnología | Versión declarada / configuración | Uso |
| --- | --- | --- | --- |
| Presentación | React y React DOM | `^19.3.1` | Componentes, estado y renderizado del dashboard. |
| Desarrollo frontend | Vite | `^8.3.6` | Servidor local y compilación del frontend. |
| Visualización | Recharts | `^3.10.1` | Gráficos de líneas y componentes adaptables. |
| Lenguaje frontend | JavaScript / JSX y CSS | Módulos ES | Interfaz, consultas HTTP y estilos. |
| Calidad frontend | ESLint | `^10.14.0` | Análisis estático del código. |
| Lenguaje backend | Java | `21` | Servicios, controladores y cálculos. |
| Framework backend | Spring Boot / Spring Web MVC | `4.1.2` | API HTTP y gestión de componentes. |
| Cliente HTTP | `java.net.http.HttpClient` | Incluido en Java | Consultas a BCRP y MEF. |
| Procesamiento JSON | Jackson Databind | Declarado en el `pom.xml` | Lectura de registros del MEF. |
| Cálculo de montos | `BigDecimal` | Incluido en Java | Acumulación y división con precisión decimal. |
| Construcción backend | Maven Wrapper | Maven `3.10.0` | Descarga y ejecución de Maven para el proyecto. |
| Pruebas backend | JUnit / Spring Boot Test | Dependencias del proyecto | Prueba de carga del contexto de Spring. |

Las dependencias frontend se definen en [package.json](frontend/package.json); [package-lock.json](frontend/package-lock.json) fija las versiones resueltas. Las dependencias backend se encuentran en [pom.xml](backend/plataforma-backend/pom.xml).

## 4. Arquitectura y enfoque SOA

### Diagrama de componentes

```mermaid
flowchart LR
    U[Usuario] --> F["Frontend React<br/>localhost:5173"]
    subgraph Backend["Backend Spring Boot — localhost:8080"]
        C[Controladores REST]
        S[Servicios de integración]
        E[EstadoController]
        C --> S
    end
    F -->|HTTP GET / JSON| C
    U -.->|Consulta manual de estado| E
    S -->|HTTPS| B[BCRP: series estadísticas]
    S -->|HTTPS| M[MEF: datos abiertos]
```

El frontend solicita datos a la API local mediante `fetch`. Los controladores reciben las solicitudes y delegan el trabajo en servicios Java. Estos servicios consultan las fuentes institucionales y devuelven los resultados; el frontend prepara las series para los gráficos y las comparaciones.

El endpoint de estado se puede consultar desde el navegador o una herramienta de API. El dashboard no lo consulta automáticamente.

### Relación con SOA

El enfoque orientado a servicios se refleja en la integración de capacidades accesibles mediante HTTP y en la separación entre consumidor, API intermediaria y proveedores externos.

| Concepto | Aplicación en el proyecto |
| --- | --- |
| Consumidor | Frontend React y clientes que consulten la API local. |
| Proveedores externos | Servicios del BCRP y del MEF. |
| Interfaz de acceso | Endpoints `GET` con respuestas JSON. |
| Separación de responsabilidades | Controladores para HTTP y servicios para consultas y procesamiento. |
| Reutilización | Los endpoints pueden consultarse desde el dashboard, el navegador o Postman. |

El backend se ejecuta como **una única aplicación organizada por capas**. Las clases anotadas con `@Service` son componentes internos; no son servicios desplegados de forma independiente. Además, varios endpoints retransmiten el JSON del proveedor, por lo que todavía existe dependencia de su estructura de respuesta.

### Secuencia de consulta del MEF

```mermaid
sequenceDiagram
    actor Usuario
    participant UI as Dashboard React
    participant API as MefController
    participant Servicio as MefService
    participant MEF as API del MEF

    Usuario->>UI: Selecciona un departamento
    UI->>API: GET /api/mef/ejecucion-gasto?departamento=AREQUIPA
    API->>Servicio: consultarEjecucionGasto(departamento)
    Servicio->>MEF: GET con resource_id, filtro y limit=100
    MEF-->>Servicio: Respuesta HTTP
    alt Respuesta HTTP 200 y JSON esperado
        Servicio-->>API: Cuerpo JSON del proveedor
        API-->>UI: JSON
        UI-->>Usuario: Cantidad recibida y primeras cinco filas
    else Fallo de consulta o procesamiento
        Servicio-->>API: Excepción si falla la consulta externa
        API-->>UI: Respuesta de error si falla el backend
        UI-->>Usuario: Mensaje de error si fetch o el procesamiento falla
    end
```

## 5. Estructura del proyecto

```text
plataforma-macroeconomica-soa/
├── README.md
├── backend/
│   └── plataforma-backend/
│       ├── .mvn/wrapper/             # Configuración del Maven Wrapper
│       ├── mvnw / mvnw.cmd           # Lanzadores para Unix y Windows
│       ├── pom.xml                  # Dependencias y Java 21
│       └── src/
│           ├── main/
│           │   ├── java/com/plataforma/backend/
│           │   │   ├── PlataformaBackendApplication.java
│           │   │   ├── config/CorsConfig.java
│           │   │   ├── controller/  # Estado, BCRP, inflación y MEF
│           │   │   └── service/     # Clientes externos y resumen MEF
│           │   └── resources/application.properties
│           └── test/                # Prueba de carga del contexto
├── frontend/
│   ├── package.json
│   ├── package-lock.json
│   ├── vite.config.js
│   ├── eslint.config.js
│   ├── index.html
│   ├── public/
│   └── src/
│       ├── main.jsx                 # Punto de entrada de React
│       ├── App.jsx                  # Dashboard, consultas y cálculos
│       ├── App.css
│       └── index.css
└── docs/                            # Directorio reservado para documentación
```

## 6. Requisitos e inicio local

### Requisitos

- **JDK 21**, con `java` disponible en el `PATH` y `JAVA_HOME` apuntando al JDK.
- **Node.js 24.x y npm** para los comandos siguientes. Esta rama satisface los requisitos de Node declarados por las herramientas frontend en el archivo de bloqueo.
- Una copia local del repositorio.
- Conexión a Internet para descargar dependencias y consultar BCRP y MEF.
- Puertos locales **8080** y **5173** disponibles.

No es necesario instalar Maven por separado: el repositorio incluye Maven Wrapper. La configuración actual no requiere base de datos, archivo `.env` ni claves de API.

Comprueba las herramientas desde una terminal:

```powershell
java -version
node --version
npm --version
```

### Paso 1: iniciar el backend

Abre una terminal **en la raíz del repositorio** y ejecuta:

```powershell
cd backend/plataforma-backend
.\mvnw.cmd spring-boot:run
```

En Linux o macOS, el comando equivalente desde esa carpeta es:

```bash
sh ./mvnw spring-boot:run
```

La primera ejecución puede tardar mientras se descargan Maven y las dependencias. Mantén esta terminal abierta. El backend utiliza el puerto predeterminado de Spring Boot, `8080`, porque el proyecto no define otro en `application.properties`.

Comprueba el arranque abriendo `http://localhost:8080/api/estado` en el navegador o ejecutando en otra terminal:

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/estado'
```

La respuesta definida por el controlador es:

```json
{
  "mensaje": "La plataforma macroeconómica está funcionando correctamente",
  "estado": "OK"
}
```

Este endpoint comprueba que el backend atiende solicitudes; **no verifica la disponibilidad del BCRP ni del MEF**.

### Paso 2: iniciar el frontend

Abre una **segunda terminal en la raíz del repositorio**:

```powershell
cd frontend
npm ci
npm run dev -- --host localhost --port 5173 --strictPort
```

`npm ci` instala las dependencias fijadas en `package-lock.json`. El parámetro `--strictPort` evita que Vite cambie de puerto automáticamente si `5173` está ocupado.

Abre **http://localhost:5173**. Mantén abiertas las dos terminales para que el frontend y el backend sigan funcionando. Para detenerlos, pulsa `Ctrl+C` en cada terminal.

### Configuración local actual

| Elemento | Valor | Ubicación |
| --- | --- | --- |
| Dirección del backend usada por React | `http://localhost:8080` | `frontend/src/App.jsx`, constante `API`. |
| Orígenes permitidos por CORS | `http://localhost:5173` y `http://localhost:5174` | `CorsConfig.java`. |
| Métodos admitidos por CORS | `GET`, `OPTIONS` | `CorsConfig.java`. |
| Nombre de aplicación | `plataforma-backend` | `application.properties`. |
| Año predeterminado del resumen | `2025` | `MefController.java`. |

Usa `localhost` en la URL del frontend: `http://127.0.0.1:5173` es un origen diferente y no figura en la configuración CORS actual. Si cambias los puertos o publicas el sistema, también deberás adaptar las direcciones y los orígenes permitidos.

## 7. API del proyecto

**URL base local:** `http://localhost:8080`. Todos los endpoints siguientes usan `GET` y no requieren autenticación en la implementación actual.

| Endpoint | Parámetros de consulta | Resultado |
| --- | --- | --- |
| `/api/estado` | Ninguno. | Mensaje y estado del backend. |
| `/api/bcrp/tipo-cambio` | Ninguno. | JSON original de la serie `PD04638PD`. |
| `/api/bcrp/inflacion` | Ninguno. | JSON original de la serie `PN01273PM`. |
| `/api/mef/ejecucion-gasto` | `departamento`: opcional. | JSON original del MEF, solicitando hasta 100 registros. |
| `/api/mef/resumen-ejecucion` | `departamento`: opcional; `anio`: entero, predeterminado `2025`. | Resumen calculado por el backend. |

Si se omite `departamento` o se envía vacío, no se aplica ese filtro. Los nombres recibidos se recortan y convierten a mayúsculas. El resumen acepta años entre `2000` y `2100`; que un año esté dentro del rango no garantiza que el recurso del MEF contenga datos para ese año.

### Ejemplos en PowerShell

Con el backend iniciado:

```powershell
Invoke-RestMethod -Uri 'http://localhost:8080/api/bcrp/tipo-cambio'
Invoke-RestMethod -Uri 'http://localhost:8080/api/bcrp/inflacion'
Invoke-RestMethod -Uri 'http://localhost:8080/api/mef/ejecucion-gasto?departamento=AREQUIPA'
Invoke-RestMethod -Uri 'http://localhost:8080/api/mef/resumen-ejecucion?departamento=AREQUIPA&anio=2025'
```

También puedes crear solicitudes `GET` con estas direcciones en Postman. Para departamentos con espacios, codifica el valor en la URL; por ejemplo, `departamento=LA%20LIBERTAD`.

### Campos del resumen presupuestario

| Campo | Descripción |
| --- | --- |
| `departamento` | Departamento consultado o `TODOS` si no se aplicó el filtro. |
| `anio` | Año solicitado. |
| `registrosProcesados` | Cantidad de registros acumulados por el servicio. |
| `totalRegistrosInformado` | Total que el código intenta leer de `include_total`; devuelve `-1` cuando no puede interpretarlo como entero. |
| `pia` | Suma de `MONTO_PIA`. |
| `pim` | Suma de `MONTO_PIM`. |
| `devengado` | Suma de `MONTO_DEVENGADO_ANUAL`. |
| `porcentajeEjecucion` | Relación porcentual entre devengado y PIM. |

No existe todavía un contrato unificado de errores. Las excepciones de consulta se propagan desde los controladores, por lo que no debe asumirse una respuesta JSON de error propia y estable.

## 8. Datos y cálculos

### Fuentes configuradas en el código

| Fuente | Configuración |
| --- | --- |
| BCRP: tipo de cambio | `https://estadisticas.bcrp.gob.pe/estadisticas/series/api/PD04638PD/json` |
| BCRP: serie presentada como inflación | `https://estadisticas.bcrp.gob.pe/estadisticas/series/api/PN01273PM/json` |
| MEF: consulta de registros | `https://api.datosabiertos.mef.gob.pe/DatosAbiertos/v1/datastore_search` |
| Recurso del MEF | `d8052fcc-f68d-465f-88f1-3ba226325bbf` |

Estas direcciones y códigos se documentan a partir de los servicios Java. Para una interpretación económica formal se debe comprobar la ficha de cada serie, su unidad, periodicidad y cobertura. Los 24 registros del gráfico no equivalen necesariamente a 24 meses.

### Preparación de series del BCRP

El frontend lee `periods`, toma el primer valor de `values` de cada periodo y lo convierte a número. Descarta `n.d.`, valores nulos, ausentes o no finitos, y conserva el orden recibido. Utiliza el último registro válido como indicador y los últimos 24 para el gráfico.

La comparación se calcula así:

```text
Diferencia = valor actual − valor anterior
Variación porcentual = (diferencia / |valor anterior|) × 100
```

Si el valor anterior es cero, la variación porcentual queda sin calcular (`null`). La pantalla muestra la diferencia absoluta y la tendencia; no presenta actualmente ese porcentaje calculado.

### Resumen presupuestario del MEF

```mermaid
flowchart TD
    A[Recibir departamento y año] --> B[Validar año y construir filtros]
    B --> C[Solicitar página de hasta 1000 registros]
    C --> D[Leer records en raíz o dentro de result]
    D --> E[Acumular PIA, PIM y devengado con BigDecimal]
    E --> F{¿Continuar paginación?}
    F -->|Sí| G[Incrementar offset]
    G --> C
    F -->|No| H[Comprobar límite de registros]
    H --> I[Calcular porcentaje y construir respuesta]
```

El servicio establece un máximo de **200 000 registros** y comprueba ese límite para evitar entregar un resumen que detecte como incompleto. Solicita páginas de 1000 registros, con un tiempo máximo de conexión de 30 segundos y de 90 segundos por solicitud. No hay caché ni un plazo global para toda la operación.

La fórmula implementada es:

```text
Porcentaje de ejecución = (total devengado / total PIM) × 100
```

Cuando el PIM es mayor que cero, se redondea a dos decimales con `HALF_UP`; en los demás casos se devuelve cero. Actualmente, los montos ausentes, vacíos o que no pueden convertirse a número también se consideran cero, una limitación que debe tenerse en cuenta al validar los resultados.

**Glosario:** PIA significa Presupuesto Institucional de Apertura; PIM, Presupuesto Institucional Modificado. En este proyecto, el devengado corresponde al campo `MONTO_DEVENGADO_ANUAL` recibido del MEF.

## 9. Verificación y demostración

### Comandos disponibles

Desde `frontend`:

```powershell
npm run lint
npm run build
```

El primer comando analiza el código con ESLint; el segundo genera el frontend en `dist/`. Para visualizar esa compilación usando un origen permitido por el backend:

```powershell
npm run preview -- --host localhost --port 5173 --strictPort
```

Detén antes el servidor de desarrollo si ocupa ese puerto y mantén el backend iniciado. La vista previa sirve para revisar la compilación local; no constituye una configuración de despliegue de producción.

Desde `backend/plataforma-backend`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

En Linux o macOS, sustituye `.\mvnw.cmd` por `sh ./mvnw`. La prueba existente es `contextLoads`, que verifica la carga del contexto de Spring; no cubre los cálculos, el frontend ni la disponibilidad de los proveedores externos.

Estos comandos describen cómo verificar el proyecto. Este README no certifica que hayan sido ejecutados ni que las integraciones externas estén disponibles.

### Guion sugerido para una exposición universitaria

1. Presentar el problema de integrar información institucional de fuentes distintas.
2. Explicar el diagrama de arquitectura y las responsabilidades de cada capa.
3. Consultar `/api/estado` para mostrar que el backend responde.
4. Abrir el dashboard e identificar fuente, valor y periodo de las series.
5. Explicar los gráficos y la comparación entre los dos últimos registros válidos.
6. Cambiar el departamento y observar la tabla del MEF, aclarando que muestra cinco filas.
7. Consultar el resumen presupuestario mediante Postman o PowerShell y explicar su fórmula.
8. Cerrar con las limitaciones del prototipo y las mejoras propuestas.

## 10. Solución de problemas

| Síntoma | Comprobación |
| --- | --- |
| `java` no se reconoce o Maven utiliza otro JDK | Revisar `PATH`, `JAVA_HOME` y la salida de `java -version`. |
| `npm` no se reconoce | Comprobar la instalación de Node.js y abrir una nueva terminal. |
| PowerShell bloquea `npm.ps1` | Usar `npm.cmd` en lugar de `npm` para los mismos comandos. |
| La primera ejecución tarda | Revisar la descarga de dependencias y la conectividad. |
| No abre `/api/estado` | Confirmar que el backend sigue activo y revisar su terminal y el puerto 8080. |
| Vite indica que el puerto está ocupado | Detener la instancia anterior o usar 5174, que también está permitido por CORS. |
| El navegador muestra un error CORS | Abrir el frontend con `localhost` y puerto 5173 o 5174; comprobar `CorsConfig.java`. |
| El backend responde, pero fallan indicadores | Revisar los endpoints BCRP/MEF individualmente y los mensajes de la terminal del backend. |
| La tabla está vacía | Revisar departamento y JSON del MEF; el frontend espera `records` en la raíz. |
| El resumen tarda mucho | Considerar que puede descargar múltiples páginas del proveedor sin caché. |
| Aparece un límite de registros en el resumen | La consulta alcanzó el límite del servicio; probar un departamento concreto si se consultaban todos. |

## 11. Limitaciones y trabajo futuro

La implementación permite estudiar el flujo completo de integración y visualización. Las siguientes mejoras quedan pendientes:

- Integrar el resumen de PIA, PIM, devengado y porcentaje en el dashboard.
- Incorporar selección de año y paginación visible de registros.
- Confirmar y mostrar metadatos de las series: nombre oficial, unidad, frecuencia y cobertura.
- Normalizar las respuestas externas mediante DTO y definir errores consistentes.
- Cancelar o descartar consultas anteriores al cambiar rápidamente de departamento.
- Añadir caché, tiempos máximos para BCRP y un límite temporal global para el resumen del MEF.
- Validar el total informado y las condiciones de paginación contra el contrato del proveedor.
- Diferenciar montos inválidos de importes realmente iguales a cero.
- Extraer configuración por entorno para direcciones, recursos y CORS.
- Separar componentes, consultas y cálculos del archivo `App.jsx`.
- Completar pruebas de servicios, cálculos, errores y comportamiento del frontend.

Los diagramas de este documento están escritos en **Mermaid** y pueden visualizarse en GitHub o en un visor Markdown compatible.
