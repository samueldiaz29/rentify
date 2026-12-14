# Rentify

Rentify es un sistema web de gestión inmobiliaria dirigido a propietarios y dueños que administran su propia cartera de alquileres. Permite mantener en un solo lugar la información de inmuebles, inquilinos y contratos, registrar obligaciones de pago y cobros, y consultar el estado financiero y de ocupación de la cartera.

## Módulos y funcionalidades

### Autenticación y acceso

- Registro de propietarios e inicio de sesión con correo y contraseña.
- Sesión autenticada mediante token; la sesión se conserva en el navegador y puede cerrarse desde la aplicación.
- Los datos de inmuebles, inquilinos, contratos, pagos y consultas de gestión se limitan a la cartera del propietario autenticado.

### Panel general

- Muestra un resumen de la cartera para el período seleccionado, incluidos indicadores de propiedades y contratos, y el estado de los cobros.
- Presenta ingresos cobrados por mes en una tendencia de los últimos seis meses y la ocupación de inmuebles de forma visual.
- Lista contratos activos próximos a vencer dentro de los siguientes 60 días.
- Muestra valores en soles peruanos (PEN), sin sumar monedas distintas. Los indicadores y gráficos contemplan importes y carteras vacías.
- Los indicadores permiten navegar a los listados correspondientes con filtros aplicados cuando están disponibles.

### Inmuebles

- Permite registrar, editar, consultar el detalle y eliminar inmuebles de la cartera.
- Incluye búsqueda, filtros por disponibilidad/ocupación, paginación y métricas resumidas.
- Permite administrar tipos de inmueble: consultar, crear, editar y eliminar tipos que no estén en uso.

### Inquilinos

- Ofrece un directorio por propietario con búsqueda, filtros, paginación y conteos de la cartera.
- Permite dar de alta inquilinos aunque todavía no tengan un inmueble o contrato asignado, y editar sus datos, incluido el canal de contacto preferido.
- La ficha muestra los contratos relacionados y su historial a partir de los contratos existentes; consultar un inquilino no crea contratos.
- Identifica a quienes no tienen un contrato activo y cuenta los contratos próximos a vencer en los siguientes 60 días.

### Contratos

- Permite crear, consultar, listar y actualizar contratos vinculando inmuebles e inquilinos que pertenecen a la cartera del propietario.
- Registra referencia, vigencia, renta mensual, fianza y día de pago.
- Incluye estados como borrador, activo, programado, próximo a vencer, vencido, terminado y cancelado; el estado efectivo considera las fechas y presenta alertas para los próximos 60 días.
- Evita que contratos activos del mismo inmueble se solapen en fechas, incluso ante operaciones concurrentes. Los conflictos de vigencia se responden con `409 Conflict`.
- Conserva la referencia y el historial del contrato. Al activar contratos se generan las obligaciones mensuales que falten según su vigencia, evitando duplicar períodos ya registrados.

### Pagos y cobros

- Permite registrar manualmente obligaciones asociadas a contratos propios y consultar su detalle e historial.
- Valida que el importe sea positivo, el período corresponda al inicio de un mes y el vencimiento no sea anterior al período.
- Registra cobros manuales con fecha y método de pago; la fecha de cobro no puede ser futura. Los métodos disponibles incluyen efectivo, transferencia bancaria, depósito y otro.
- Actualiza el estado efectivo a vencido cuando una obligación pendiente supera su fecha de vencimiento.
- Impide crear más de una obligación para el mismo contrato y período.
- Ofrece búsqueda y filtros por período y estado, junto con totales y conteos cobrados, pendientes y vencidos.
- Permite reversar un cobro dejando constancia de la fecha y el motivo. Los pagos registrados no se eliminan al vencer ni al reversarse; no se realizan transferencias ni cobros externos desde Rentify.

### Reportes

- Compara ingresos previstos y cobrados para un período. Los ingresos cobrados se atribuyen al mes de la fecha en que se registró el cobro.
- Separa saldos pendientes y vencidos, y permite consultar los conceptos por cobrar.
- Presenta la ocupación de la cartera a una fecha de corte, con cálculo seguro cuando no hay inmuebles.
- Valida el formato del período (`AAAA-MM`) y que la fecha de corte corresponda al mismo período.
- Expresa importes en PEN y ofrece accesos a listados de pagos filtrados, incluidos los vencidos.

## Tecnologías y herramientas

| Área | Tecnologías |
|---|---|
| Backend | Java 25, Spring Boot 4.2, Spring Web MVC, Spring Data JPA, Spring Security y Jakarta Validation |
| Seguridad | JSON Web Tokens (JJWT), BCrypt para contraseñas |
| Persistencia | PostgreSQL y Hibernate |
| Utilidades backend | Maven Wrapper, Lombok y Spring Boot DevTools |
| Frontend | React 19, React DOM 19 y JavaScript con módulos ES |
| Desarrollo frontend | Vite 8, plugin de React para Vite y ESLint 10 |

## Requisitos previos

- Java 25.
- Node.js y npm, en versiones compatibles con Vite 8.
- Una instancia de PostgreSQL accesible desde el backend. La conexión configurada requiere SSL (`sslmode=require` y `channelBinding=require`).
- Maven no es necesario instalarlo por separado: el proyecto incluye Maven Wrapper.

## Puesta en marcha

### 1. Configurar la base de datos y el backend

Crea una base de datos PostgreSQL y configura las variables que utiliza el backend. Puedes definirlas en el entorno del proceso o en un archivo `backend/.env` con este formato:

```dotenv
HOST_DB=host:puerto
NAME_DB=nombre_base
USER_DB=usuario
PASS_DB=contraseña
JWT_SECRET=secreto_largo_para_firmar_tokens
JWT_EXPIRATION=86400000
```

`JWT_EXPIRATION` se expresa en milisegundos. La configuración JPA actual usa `ddl-auto=update`, por lo que Hibernate actualiza el esquema al iniciar.

Desde la carpeta `backend`, inicia el servidor:

```bash
./mvnw spring-boot:run
```

El backend queda disponible por defecto en `http://localhost:8080`.

### 2. Iniciar el frontend

En otra terminal, desde `frontend`, instala dependencias y ejecuta el servidor de desarrollo:

```bash
npm install
npm run dev
```

Vite muestra en la terminal la dirección local, normalmente `http://localhost:5173`. Durante el desarrollo, las solicitudes `/api` se envían al backend en `http://localhost:8080`. Si el backend está en otra dirección, define `VITE_BACKEND_URL` para el proxy de desarrollo. La URL base de la API también admite `VITE_API_URL`.
