# MACRODATA PERÚ

Plataforma web de análisis macroeconómico y consulta de ejecución del gasto público en el Perú. Reúne indicadores del Banco Central de Reserva del Perú (BCRP) y registros del Ministerio de Economía y Finanzas (MEF) en un panel con gráficos y filtros.

## Estado del proyecto

Este README describe el código de `develop`, revisado desde la referencia local `origin/develop` en el commit `f9ed5a4`. En la versión de `main` utilizada para esta revisión solo existen `README.md` y `.gitignore`.

**Para ejecutar la aplicación, necesitas una copia del código de `develop` que contenga las carpetas `frontend` y `backend`.** Los comandos siguientes parten de esa estructura. Se revisó el código y se comprobó de forma aislada la función de interpretación de periodos; no se verificó el funcionamiento completo contra los servicios externos.

## Funcionalidades implementadas

- Pantalla de inicio y cierre de sesión con validación de credenciales en el backend.
- Consulta de las series configuradas para tipo de cambio, inflación y PBI.
- Gráficos de áreas y visualización del último valor disponible de cada serie.
- Comparación de los dos últimos registros de los indicadores.
- Selector de periodos: últimos 12 meses, 3 años, 5 años o todo el historial recibido.
- Consulta de ejecución del gasto por departamento, con Arequipa como selección inicial.
- Indicadores de carga y mensajes de error para las consultas.

La consulta del MEF solicita hasta **100 registros** y la tabla muestra los **primeros 5**. El contador representa los registros recibidos, no el total de registros ni el monto total de ejecución del departamento. El alcance actual es la consulta de gasto; no incluye gestión de proyectos de inversión.

## Arquitectura

```text
Navegador
    |
    v
Frontend: React + Vite + Recharts
    | HTTP / JSON
    v
Backend: Spring Boot / Spring MVC
    |-- Controladores REST
    |-- Servicios de consulta mediante Java HttpClient
    |
    +--> BCRP: series estadísticas
    +--> MEF: datos de ejecución del gasto
```

El backend centraliza las llamadas a las fuentes externas y devuelve sus respuestas JSON. El frontend transforma las series del BCRP para graficarlas y presenta los registros del MEF. No hay una base de datos ni una capa de persistencia configuradas.

## Tecnologías

Versiones declaradas en los archivos del proyecto revisado:

| Componente | Tecnología |
| --- | --- |
| Interfaz | React y React DOM `^19.3.1` |
| Desarrollo y compilación del frontend | Vite `^8.3.6` |
| Gráficos | Recharts `^3.10.1` |
| Revisión estática del frontend | ESLint `^10.14.0` |
| Backend | Java 21 y Spring Boot `4.1.2` |
| API | Spring MVC y Java HttpClient |
| Construcción del backend | Maven Wrapper, configurado para Maven `3.10.0` |

Las versiones resueltas del frontend están en `frontend/package-lock.json`; utiliza `npm ci` para instalarlas.

## Estructura del código en develop

```text
plataforma-macroeconomica-soa/
├── backend/
│   └── plataforma-backend/
│       ├── .mvn/wrapper/          # Configuración de Maven Wrapper
│       ├── mvnw / mvnw.cmd       # Ejecución de Maven
│       ├── pom.xml
│       └── src/
│           ├── main/
│           │   ├── java/com/plataforma/backend/
│           │   │   ├── config/      # Configuración CORS
│           │   │   ├── controller/  # Endpoints REST
│           │   │   ├── service/     # Integraciones BCRP y MEF
│           │   │   └── PlataformaBackendApplication.java
│           │   └── resources/application.properties
│           └── test/               # Prueba de carga del contexto Spring
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── App.jsx               # Login, consultas y panel
│   │   ├── App.css
│   │   ├── index.css
│   │   └── main.jsx
│   ├── package.json
│   ├── package-lock.json
│   ├── eslint.config.js
│   └── vite.config.js
├── docs/                         # Carpeta reservada para documentación
└── README.md
```

## Requisitos

- JDK 21, con `JAVA_HOME` apuntando a su instalación.
- Node.js y npm. Una opción compatible con los requisitos declarados en el lockfile es Node.js 22, versión `22.13.0` o posterior dentro de esa rama.
- Acceso a Internet para descargar dependencias y consultar los servicios del BCRP y MEF.
- Puertos locales `8080` para el backend y `5173` para el frontend disponibles.

No es necesario instalar Maven por separado: el repositorio incluye su wrapper. Tampoco se requieren claves de API en las llamadas implementadas.

## Ejecución local

Los ejemplos usan PowerShell en Windows. Abre dos terminales en la raíz de la copia que contiene el código.

### 1. Iniciar el backend

```powershell
cd backend/plataforma-backend
.\mvnw.cmd spring-boot:run
```

Con la configuración predeterminada, el backend se inicia en `http://localhost:8080`. La primera ejecución descarga Maven y las dependencias necesarias.

Comprueba el endpoint de estado desde otra terminal:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/estado"
```

Respuesta esperada:

```json
{
  "mensaje": "La plataforma macroeconómica está funcionando correctamente",
  "estado": "OK"
}
```

Este endpoint confirma que el backend responde; no comprueba la disponibilidad del BCRP ni del MEF.

### 2. Iniciar el frontend

```powershell
cd frontend
npm ci
npm run dev -- --port 5173 --strictPort
```

Abre `http://localhost:5173`. Para acceder, consulta las constantes `USUARIO` y `CONTRASENA` de `backend/plataforma-backend/src/main/java/com/plataforma/backend/controller/AuthController.java`.

El acceso actual es de demostración: las credenciales están fijas en el código y el estado de acceso solo se conserva en memoria del frontend. Al recargar la página, vuelve a mostrarse el formulario.

En Linux o macOS, el equivalente para arrancar el backend es `./mvnw spring-boot:run` desde su carpeta. Si el archivo no tiene permiso de ejecución, utiliza `sh mvnw spring-boot:run`.

## Configuración

| Ajuste | Ubicación y comportamiento actual |
| --- | --- |
| Dirección del backend | Constante `API` en `frontend/src/App.jsx`: `http://localhost:8080` |
| Propiedades de Spring | `backend/plataforma-backend/src/main/resources/application.properties` |
| Puerto del backend | No se configura explícitamente; para cambiarlo, establece `server.port` en las propiedades de Spring |
| Orígenes permitidos por CORS | `CorsConfig.java`: `http://localhost:5173` y `http://localhost:5174` |
| Métodos permitidos por CORS | `GET`, `POST` y `OPTIONS`, bajo `/api/**` |
| Series del BCRP | URL fija en cada clase de servicio |
| Recurso y límite del MEF | Constantes y parámetro `limit=100` en `MefService.java` |

El frontend no lee actualmente una variable `VITE_API_URL`. Si cambias el puerto o el host del backend, actualiza la constante `API`. Si cambias el origen del frontend, ajusta también CORS; `127.0.0.1` y `localhost` son orígenes distintos.

## API disponible

Base local: `http://localhost:8080`.

| Método | Ruta | Descripción |
| --- | --- | --- |
| `GET` | `/api/estado` | Estado básico del backend |
| `POST` | `/api/auth/login` | Valida el cuerpo JSON con `usuario` y `contrasena`; devuelve `200` si coinciden y `401` si no coinciden |
| `GET` | `/api/bcrp/tipo-cambio` | Devuelve el JSON de la serie `PD04638PD` |
| `GET` | `/api/bcrp/inflacion` | Devuelve el JSON de la serie `PN01273PM` |
| `GET` | `/api/bcrp/pbi` | Devuelve el JSON de la serie `PN01728AM` |
| `GET` | `/api/mef/ejecucion-gasto` | Consulta hasta 100 registros, con filtro opcional `departamento` |

Ejemplo de consulta por departamento:

```powershell
Invoke-RestMethod -Uri "http://localhost:8080/api/mef/ejecucion-gasto?departamento=AREQUIPA"
```

El servicio del MEF elimina espacios al inicio y final del departamento, lo convierte a mayúsculas y aplica el filtro `DEPARTAMENTO_EJECUTORA_NOMBRE`. Omitir el parámetro permite consultar sin filtro departamental.

### Fuentes configuradas en el código

- BCRP: base `https://estadisticas.bcrp.gob.pe/estadisticas/series/api/`, con las series indicadas en la tabla y formato `/json`.
- MEF: `https://api.datosabiertos.mef.gob.pe/DatosAbiertos/v1/datastore_search`, recurso `d8052fcc-f68d-465f-88f1-3ba226325bbf`.

El frontend espera `periods[].name` y `periods[].values[0]` para las series del BCRP, y `records` en la raíz del JSON para el MEF. La disponibilidad, cobertura temporal y estructura real de estas respuestas deben verificarse al ejecutar la aplicación.

## Comprobaciones y compilación

Desde `frontend`:

```powershell
npm run lint
npm run build
```

La compilación genera `frontend/dist`. Para previsualizarla con un origen permitido por CORS:

```powershell
npm run preview -- --port 5173 --strictPort
```

Detén antes el servidor de desarrollo si ocupa ese puerto. La previsualización requiere que el backend siga en ejecución.

Desde `backend/plataforma-backend`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd package
```

La compilación genera el JAR en `target/`. La prueba incluida, `contextLoads`, comprueba la carga del contexto Spring; no valida el login ni las respuestas de los proveedores. No hay un script de pruebas automatizadas del frontend declarado en `package.json`.

## Limitaciones detectadas en la revisión

- **Control de acceso:** el login no emite un token ni establece una sesión del servidor. Los endpoints de consulta no exigen autenticación y los efectos de React solicitan datos incluso antes de iniciar sesión. El formulario no constituye protección de la API.
- **Interpretación de periodos:** `interpretarPeriodo` reconoce formatos numéricos limitados. Un texto como `Feb.2026` se interpreta como enero de 2026 al extraer solo el año; si no reconoce ninguna fecha, el filtro utiliza cantidades de registros en lugar de meses.
- **Etiquetas del PBI:** la interfaz habla de crecimiento interanual, diferencia mensual y porcentajes sin utilizar metadatos para comprobar la unidad y frecuencia de la serie configurada. Deben validarse antes de interpretar los valores.
- **Cambios rápidos de departamento:** el efecto que consulta al MEF no cancela solicitudes anteriores ni descarta respuestas obsoletas. Una consulta anterior puede sobrescribir los datos del departamento más reciente.
- **Resiliencia:** los servicios del BCRP no establecen tiempos de espera explícitos y el frontend los consulta secuencialmente. Una demora puede retrasar la carga de todos los indicadores. El MEF sí configura 30 segundos para conexión y 90 segundos por solicitud.
- **Cobertura:** no hay paginación del MEF ni pruebas específicas de integración, filtrado o autenticación. Los comandos de comprobación anteriores se documentan para su ejecución; no se ejecutaron como parte de esta revisión del README.

## Solución de problemas

| Síntoma | Qué revisar |
| --- | --- |
| No existen `frontend` o `backend` | Confirma que estás usando una copia del código de `develop`; el `main` revisado solo contiene documentación |
| El backend no arranca | Verifica JDK 21, `JAVA_HOME`, disponibilidad del puerto 8080 y descarga de dependencias |
| Fallan las consultas desde el navegador | Prueba `/api/estado`, revisa la constante `API` y comprueba el origen permitido en CORS |
| El puerto 5173 está ocupado | Detén el proceso que lo usa o utiliza 5174, también permitido en CORS |
| El MEF muestra cero registros | Revisa el filtro y el JSON recibido; el frontend espera `records` en la raíz |
| Un proveedor no responde | Revisa la consola del backend y su código HTTP; el endpoint de estado no verifica proveedores |
| `npm` no se puede ejecutar por la política de PowerShell | Usa `npm.cmd` en los comandos correspondientes |
