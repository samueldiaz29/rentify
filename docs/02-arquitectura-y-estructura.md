# 02. Arquitectura y estructura

## 1. Arquitectura general

Se propone un monolito modular: una aplicación React y una aplicación Spring Boot desplegable como una unidad de backend, con PostgreSQL. Los módulos comparten identidad y transacciones; no se justifican microservicios para el alcance y escala del MVP. La separación modular permite probar y evolucionar dominios sin acoplar la interfaz a las entidades persistentes.

```mermaid
flowchart LR
  U[Propietario] --> R[React: páginas, rutas y estado de sesión]
  R -->|HTTPS / JSON / JWT| C[Controladores REST]
  C --> S[Servicios de aplicación y reglas de negocio]
  S --> RP[Repositorios]
  RP --> DB[(PostgreSQL)]
  SEC[Spring Security: filtro JWT y autorización] -. protege .-> C
  S --> DTO[DTOs y mapeadores]
  C --> DTO
  EX[Excepciones y manejador global] -. errores API .-> C
```

### Responsabilidades

- **React (presentación):** rutas, composición de páginas y componentes, formularios, validaciones de conveniencia, estados de carga/error/vacío y consumo de API. No decide permisos ni calcula cifras sensibles como autoridad.
- **Controladores REST:** reciben HTTP, validan forma básica, obtienen usuario autenticado, invocan servicios y construyen códigos/status de respuesta. No contienen reglas de negocio ni consultas SQL.
- **Servicios:** aplican reglas, autorizan acceso a recursos dentro de operaciones, coordinan repositorios y transacciones, calculan agregados de dashboard/reportes.
- **Repositorios:** acceso a datos y consultas paginadas/agregadas; consultas de dominio filtran propietario y mantienen integridad relacional.
- **Entidades:** modelo de persistencia JPA y relaciones; no se serializan directamente hacia el frontend.
- **DTOs:** contratos de entrada/salida independientes de entidades, con validación de campos y versiones compatibles.
- **Seguridad:** `SecurityFilterChain`, autenticación JWT, conversión del sujeto a identificador interno, políticas públicas/privadas y controles de propiedad.
- **Base de datos:** PostgreSQL con FK, restricciones, índices y migraciones versionadas (se recomienda Flyway, pendiente de aprobación técnica del equipo).

## 2. Estructura del backend

Se recomienda organizar por funcionalidad y conservar las capas dentro de cada módulo. Esto mantiene juntas las reglas y reduce paquetes globales con clases heterogéneas. Elementos realmente transversales (configuración, seguridad, errores) quedan en raíz.

```text
backend/
└── src/main/java/.../nexo/
    ├── NexoApplication.java
    ├── config/                 # CORS, Jackson, OpenAPI si se adopta
    ├── security/               # filtros, JWT, principal, políticas
    ├── common/
    │   ├── exception/          # errores de dominio y handler REST
    │   ├── dto/                # PageResponse y tipos transversales
    │   └── validation/
    ├── auth/                   # controller, service, dto, entity, repository
    ├── account/                # perfil y preferencias
    ├── property/               # controller, service, dto, entity, repository, mapper
    ├── tenant/
    ├── contract/
    ├── payment/                # obligaciones y registro de cobro
    ├── maintenance/
    ├── dashboard/
    └── report/
└── src/main/resources/
    ├── application.yml
    └── db/migration/           # migraciones SQL versionadas
```

Los subpaquetes pueden omitirse si un módulo es pequeño; el límite es que controller no persista directamente y repository no decida reglas de negocio. Las clases Java usan singular (`Property`, `Contract`), repositorios terminan en `Repository`, servicios en `Service`/`ServiceImpl` solo si la separación aporta valor. DTOs nombrados por operación (`CreatePropertyRequest`, `PropertyResponse`).

## 3. Estructura del frontend

```text
frontend/src/
├── app/                 # configuración, App, proveedores globales
├── assets/
├── components/          # reutilizables: tabla, campo, modal, badge, paginador
├── layouts/             # AuthLayout, AppLayout, navegación adaptable
├── routes/              # mapa de rutas y guardas de sesión
├── services/            # cliente HTTP e interceptores
├── context/             # AuthContext y preferencias si se comparten globalmente
├── hooks/               # hooks de consulta/formularios
├── utils/               # formato moneda/fecha, validaciones no sensibles
└── features/
    ├── auth/{pages,components}
    ├── dashboard/{pages,components}
    ├── properties/{pages,components}
    ├── tenants/{pages,components}
    ├── contracts/{pages,components}
    ├── payments/{pages,components}
    ├── maintenance/{pages,components}
    ├── reports/{pages,components}
    └── account/{pages,components}
```

Rutas sugeridas: `/login`, `/recuperar-contrasena`, `/`, `/inmuebles`, `/inmuebles/:id`, `/inquilinos`, `/inquilinos/:id`, `/contratos`, `/contratos/:id`, `/pagos`, `/mantenimiento`, `/mantenimiento/:id`, `/reportes`, `/cuenta`. Formularios nuevos y edición pueden ser diálogos o páginas, como en el prototipo; la navegación móvil conserva acceso a las mismas secciones. Los componentes de una función permanecen dentro de su feature mientras no exista reutilización real.

## 4. Comunicación frontend-backend

### Convenciones REST

Prefijo `/api/v1`; recursos en plural, nombres en español o inglés de forma consistente. Se recomienda inglés en contrato técnico de API/Java y español en interfaz. JSON UTF-8, fechas de calendario ISO `YYYY-MM-DD`, instantes ISO-8601 UTC y decimales como número JSON con precisión validada. JWT se envía en `Authorization: Bearer <token>` sobre HTTPS.

| Método | Uso | Ejemplos |
|---|---|---|
| GET | Consultar lista/detalle sin efectos | `/api/v1/properties`, `/api/v1/contracts/{id}` |
| POST | Crear/recurso o acción de autenticación | `/api/v1/properties`, `/api/v1/auth/login` |
| PUT | Reemplazo completo explícito | `/api/v1/properties/{id}` |
| PATCH | Cambio parcial/estado si se define | `/api/v1/maintenance/{id}/status` |
| DELETE | Solicitud de baja lógica donde sea permitido | `/api/v1/properties/{id}` |

Endpoints propuestos: `/auth/login`, `/auth/forgot-password`, `/auth/reset-password`, `/auth/logout`; `/me`, `/me/preferences`, `/me/password`; `/properties`, `/tenants`, `/contracts`, `/payments`, `/maintenance-requests`; `/dashboard?period=2026-06`; `/reports/summary?from=2026-01-01&to=2026-06-30`. El registro de pago vincula una cuota/obligación concreta, sujeto a resolver el modelo periódico.

### Respuestas

Un detalle responde directamente con objeto; una colección usa envoltura paginada estable:

```json
{
  "content": [{"id": "6bf...", "name": "Piso Chamberí", "status": "OCCUPIED"}],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1,
  "sort": "name,asc"
}
```

Ejemplo de ficha: `{ "id":"...", "reference":"INM-001", "name":"Piso Chamberí", "monthlyRent":950.00, "currency":"EUR", "status":"OCCUPIED" }`. Los nombres de estado de API son enums estables; interfaz los traduce («Ocupado»). No exponer entidades ni campos de auditoría innecesarios.

Errores usan `application/problem+json` (RFC 9457) con campos `type`, `title`, `status`, `detail`, `instance`, `code`, `fieldErrors` y `traceId`. Ejemplo:

```json
{
  "type": "about:blank",
  "title": "Solicitud no válida",
  "status": 400,
  "detail": "Revisa los campos indicados.",
  "code": "VALIDATION_ERROR",
  "fieldErrors": [{"field":"endDate","code":"must_be_after_start","message":"La fecha final debe ser posterior o igual al inicio."}]
}
```

HTTP esperados: 200 consulta/edición, 201 creación (con `Location`), 204 baja/cierre sin cuerpo, 400 validación, 401 no autenticado, 403 acción prohibida, 404 recurso inexistente o ajeno, 409 conflicto (solapamiento/duplicado), 500 error no filtrado.

### Validaciones, paginación y filtros

Backend como autoridad usando Bean Validation más reglas de servicio y base de datos. Colecciones por defecto `page=0&size=20`, límite máximo configurable (p. ej. 100), orden solo por campos permitidos; indexar filtros frecuentes. Búsqueda de inmueble `q` sobre nombre/dirección, estado `status`; pagos por `status`, `from`, `to`, contrato; mantenimiento por estado/prioridad/inmueble. No aceptar `ownerId` como filtro de autorización. Reportes validan rango y limitan longitud. Totales deben corresponder al mismo conjunto filtrado, sin aplicar paginación al agregado.

## 5. Seguridad

- Login verifica correo normalizado y hash BCrypt; errores no distinguen correo desconocido de contraseña errónea.
- JWT firmado con secreto/llave externa a repositorio; validar firma, emisor/audiencia si se configuran, expiración y algoritmo permitido. No aceptar tokens vencidos ni cambiar de algoritmo indicado por cliente.
- Decisión propuesta: access token de vida corta (p. ej. 15 min) y política explícita de renovación/revocación. JWT autocontenido no se invalida al cerrar sesión por sí solo; para logout/revocación efectiva se requiere lista de revocación o refresh token. Este tradeoff está pendiente (ver decisiones del modelo y reglas).
- Proteger rutas React para experiencia, y toda operación backend con Spring Security. Principio mínimo: solo endpoints de login/recuperación son públicos.
- Consultas y mutaciones limitadas por propietario obtenido del principal. Verificar propiedad de cada FK recibida, evitar IDOR y respuestas distintas que confirmen registros ajenos.
- Almacenar secreto JWT, credenciales de PostgreSQL y SMTP por variables de entorno/secret manager del entorno; incluir `.env.example` sin secretos reales. Forzar HTTPS fuera de local; restringir CORS a orígenes conocidos.
- BCrypt con factor de trabajo calibrado al entorno. Política de contraseña y límites de intentos/retención requieren definición. Protección CSRF depende de transporte: bearer en memoria/header no usa cookies; si se usan cookies, configurar `HttpOnly`, `Secure`, `SameSite` y protección CSRF.
- Recuperación: token aleatorio, solo hash almacenado, expiración, un uso y respuesta indistinguible. No guardar contraseña en logs ni devolverla.

## 6. Convenciones de desarrollo

- Clases Java `PascalCase`; métodos/variables `camelCase`; constantes `UPPER_SNAKE_CASE`. Java en inglés para consistencia del ecosistema; textos visibles en español.
- Entidades singulares y tablas `snake_case` plural; columnas `snake_case`; UUID generado por aplicación/DB según patrón definido en migración.
- Endpoints sustantivos plurales en minúscula, versionados; no incluir propietario en ruta como autoridad.
- DTOs terminan en `Request`/`Response`; no aceptar entidades JPA como cuerpo.
- Enumeraciones persistidas como texto estable, no ordinal.
- Errores de dominio tipados; handler global traduce a Problem Details. No atrapar y silenciar errores; registrar `traceId`, sin PII sensible.
- Transacciones en servicios para operaciones que mantienen múltiples relaciones o estados.
- Commits breves e imperativos, con prefijo acordado (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`); cada commit debe describir un cambio coherente. No incluir secretos ni datos reales.
