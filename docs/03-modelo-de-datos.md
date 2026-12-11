# 03. Modelo de datos

## 1. Alcance y decisiones del modelo

Modelo relacional para un propietario por cuenta. UUID se elige para claves primarias expuestas por API: evita enumeración sencilla y permite generación sin secuencia central; el costo de índices mayores es aceptable a esta escala. PostgreSQL `UUID`, generado en aplicación (UUID aleatorio) o por `gen_random_uuid()` según versión/configuración aprobada. Toda tabla de dominio porta `owner_id` para consultas e índices y para reforzar aislamiento; las FK compuestas evitan cruzar propietarios aun ante errores de servicio.

El prototipo presenta un registro mensual de renta como concepto con vencimiento, cobro opcional, estado y método. Se modela `payments` como obligación mensual y su registro de cobro en la misma fila, suponiendo un único cobro total por período. Pagos parciales, múltiples cobros, gastos, moneda multi-divisa por contrato y comprobantes quedan pendientes. Si se requieren, separar obligación (`rent_charges`) de cobros (`payment_transactions`).

## 2. Entidades y tablas

Tipos y tamaños son propuestas implementables. `TIMESTAMPTZ` representa instantes UTC; vigencias y vencimientos civiles son `DATE`. Todas las tablas de negocio incluyen `created_at TIMESTAMPTZ NOT NULL DEFAULT now()` y `updated_at TIMESTAMPTZ NOT NULL DEFAULT now()`; actualizar este último en aplicación/trigger de forma uniforme. UUIDs no se reutilizan. Tablas con baja lógica incluyen `deleted_at` nullable.

### `users`

Cuenta del propietario y preferencias.

| Columna | Tipo | Restricciones/propósito |
|---|---|---|
| id | UUID | PK |
| full_name | VARCHAR(160) | NOT NULL |
| email | VARCHAR(254) | NOT NULL; UNIQUE por correo normalizado (guardar lower case) |
| password_hash | VARCHAR(100) | NOT NULL; BCrypt, nunca API |
| phone | VARCHAR(32) | NULL; normalizar formato sin exigir un país en el modelo |
| preferred_contact_channel | VARCHAR(20) | NULL; enum propuesto EMAIL/PHONE, mostrado en perfil de inquilino podría ser distinto (ver decisión) |
| preferred_language | VARCHAR(10) | NOT NULL DEFAULT 'es' |
| preferred_currency | CHAR(3) | NOT NULL DEFAULT 'EUR' |
| due_reminders_enabled | BOOLEAN | NOT NULL DEFAULT TRUE |
| enabled | BOOLEAN | NOT NULL DEFAULT TRUE |
| created_at, updated_at | TIMESTAMPTZ | NOT NULL; auditoría |
| deleted_at | TIMESTAMPTZ | NULL |

`preferred_contact_channel` no corresponde inequívocamente a la cuenta (el prototipo sí lo muestra en edición de inquilino); no migrar a usuarios sin aclaración. Índices: `UNIQUE(email)` normalizado; índices parciales para cuentas no borradas si se habilita baja lógica.

### `properties`

Inmuebles de la cartera.

| Columna | Tipo | Restricciones/propósito |
|---|---|---|
| id | UUID | PK |
| owner_id | UUID | NOT NULL, FK `users(id)` |
| reference | VARCHAR(32) | NOT NULL; identificador legible interno, único por propietario |
| name | VARCHAR(160) | NOT NULL |
| property_type | VARCHAR(40) | NOT NULL; valor libre controlado o catálogo pendiente |
| address_line | VARCHAR(240) | NOT NULL |
| postal_code | VARCHAR(20) | NULL |
| city | VARCHAR(100) | NULL en prototipo se muestra Madrid |
| region | VARCHAR(100) | NULL |
| country_code | CHAR(2) | NULL; ISO 3166-1 alpha-2 si se usa |
| area_m2 | NUMERIC(9,2) | NULL; CHECK > 0 si no nulo |
| bedrooms | SMALLINT | NULL; CHECK >= 0 |
| bathrooms | SMALLINT | NULL; CHECK >= 0 |
| lifecycle_status | VARCHAR(20) | NOT NULL DEFAULT 'ACTIVE'; ACTIVE/ARCHIVED (propuesta). No equivale a ocupado/disponible |
| created_at, updated_at | TIMESTAMPTZ | NOT NULL |
| deleted_at | TIMESTAMPTZ | NULL |

No se duplica `current_tenant_id` ni `monthly_rent`: se derivan del contrato vigente. La interfaz permite una renta al editar inmueble incluso si vacío; decidir si es valor informativo por defecto o condición contractual. Índices: `(owner_id, lifecycle_status, name)`, `(owner_id, reference)` UNIQUE, `(owner_id, city)`, búsqueda textual/trigram sobre `name`, `address_line` si el volumen lo requiere. Índice parcial sobre `owner_id` donde `deleted_at IS NULL`.

### `tenants`

Contactos de inquilinos, no cuentas de acceso.

| Columna | Tipo | Restricciones/propósito |
|---|---|---|
| id | UUID | PK |
| owner_id | UUID | NOT NULL, FK `users(id)` |
| reference | VARCHAR(32) | NOT NULL; UNIQUE(owner_id, reference) |
| full_name | VARCHAR(160) | NOT NULL |
| email | VARCHAR(254) | NULL; UNIQUE por propietario solo si se decide que no se repita |
| phone | VARCHAR(32) | NULL |
| preferred_contact_channel | VARCHAR(20) | NULL; EMAIL/PHONE/OTHER según definición; el prototipo ofrece correo |
| status | VARCHAR(20) | NOT NULL DEFAULT 'ACTIVE'; ACTIVE/INACTIVE; significado por confirmar |
| created_at, updated_at | TIMESTAMPTZ | NOT NULL |
| deleted_at | TIMESTAMPTZ | NULL |

Índices `(owner_id, full_name)`, `(owner_id, reference)` único, y correo normalizado parcial si se aprueba unicidad. La relación vigente con inmueble se deriva del contrato, no se mantiene duplicada.

### `contracts`

Condiciones y vigencia de alquiler.

| Columna | Tipo | Restricciones/propósito |
|---|---|---|
| id | UUID | PK |
| owner_id | UUID | NOT NULL, FK `users(id)` |
| reference | VARCHAR(32) | NOT NULL; UNIQUE(owner_id, reference) |
| property_id | UUID | NOT NULL, FK compuesta a inmueble del mismo propietario |
| tenant_id | UUID | NOT NULL, FK compuesta a inquilino del mismo propietario |
| start_date | DATE | NOT NULL |
| end_date | DATE | NOT NULL; CHECK(end_date >= start_date), inclusiva |
| monthly_rent | NUMERIC(12,2) | NOT NULL CHECK > 0 |
| deposit_amount | NUMERIC(12,2) | NOT NULL DEFAULT 0 CHECK >= 0 |
| currency | CHAR(3) | NOT NULL DEFAULT 'EUR'; código ISO permitido según catálogo de aplicación |
| payment_day | SMALLINT | NULL; CHECK 1..31, interpretación para meses cortos pendiente |
| status | VARCHAR(20) | NOT NULL; DRAFT/ACTIVE/TERMINATED/CANCELLED (propuesta) |
| terminated_at | TIMESTAMPTZ | NULL; motivo opcional si se añade `termination_reason` |
| created_at, updated_at | TIMESTAMPTZ | NOT NULL |
| deleted_at | TIMESTAMPTZ | NULL; conservar relaciones históricas |

FK `(owner_id, property_id)` -> `properties(owner_id,id)` y `(owner_id,tenant_id)` -> `tenants(owner_id,id)` con `ON DELETE RESTRICT`. Índices `(owner_id, status, end_date)`, `(owner_id, property_id, start_date, end_date)`, `(owner_id, tenant_id)`, referencia única. No existe el estado persistido «Por vencer»: se calcula por fecha de corte y horizonte (pantallas: próximos 60 días). «Vencido» deriva de fecha/estado y no debe mantenerse de forma incongruente.

### `payments`

Obligaciones de renta y eventual cobro total manual. Nombre refleja el vocabulario de la interfaz; si se separan cargos y transacciones, renombrar.

| Columna | Tipo | Restricciones/propósito |
|---|---|---|
| id | UUID | PK |
| owner_id | UUID | NOT NULL, FK `users(id)` |
| contract_id | UUID | NOT NULL; FK compuesta al contrato del mismo propietario |
| period_start | DATE | NOT NULL; inicio del período de renta (propuesta) |
| concept | VARCHAR(160) | NOT NULL, p. ej. «Renta de junio» |
| amount_due | NUMERIC(12,2) | NOT NULL CHECK > 0 |
| currency | CHAR(3) | NOT NULL; debe coincidir con moneda de contrato en MVP |
| due_date | DATE | NOT NULL |
| status | VARCHAR(20) | NOT NULL DEFAULT 'PENDING'; PENDING/PAID; OVERDUE derivado por fecha |
| paid_at | TIMESTAMPTZ | NULL; instante de cobro |
| payment_method | VARCHAR(24) | NULL; valores visibles incluyen TRANSFER; lista final pendiente |
| external_reference | VARCHAR(100) | NULL, referencia administrativa opcional |
| created_at, updated_at | TIMESTAMPTZ | NOT NULL |
| deleted_at | TIMESTAMPTZ | NULL; historial financiero no eliminar físicamente |

CHECK de coherencia: status=PAID implica `paid_at IS NOT NULL`; PENDING implica `paid_at IS NULL` bajo el modelo de pago total. CHECK `(owner_id, contract_id, period_start)` único para evitar duplicar obligación. FK compuesta a contrato. Índices `(owner_id, due_date, status)`, `(owner_id, contract_id, period_start)` único y `(owner_id, paid_at)` para reportes. No almacenar importe como FLOAT.

### `maintenance_requests`

Incidencias de mantenimiento relacionadas con inmueble.

| Columna | Tipo | Restricciones/propósito |
|---|---|---|
| id | UUID | PK |
| owner_id | UUID | NOT NULL, FK `users(id)` |
| reference | VARCHAR(32) | NOT NULL; UNIQUE(owner_id, reference) |
| property_id | UUID | NOT NULL; FK compuesta a propiedad |
| reported_by_tenant_id | UUID | NULL; si se informa debe ser inquilino del mismo propietario; API comprobará coherencia con inmueble/contrato |
| title | VARCHAR(160) | NOT NULL |
| description | TEXT | NOT NULL |
| reported_at | DATE | NOT NULL |
| priority | VARCHAR(12) | NOT NULL; LOW/MEDIUM/HIGH |
| status | VARCHAR(16) | NOT NULL; OPEN/IN_PROGRESS/RESOLVED/CANCELLED (cancelación propuesta) |
| created_at, updated_at | TIMESTAMPTZ | NOT NULL |
| deleted_at | TIMESTAMPTZ | NULL |

Índices `(owner_id, status, reported_at)`, `(owner_id, property_id, reported_at)`, referencia única. Si el historial es relevante, una tabla separada registra transiciones.

### `maintenance_updates`

Bitácora de cambios/seguimiento; necesaria para conservar la nota visible en «Actualizar estado».

| Columna | Tipo | Restricciones/propósito |
|---|---|---|
| id | UUID | PK |
| owner_id | UUID | NOT NULL |
| request_id | UUID | NOT NULL; FK compuesta `(owner_id,request_id)` a solicitud |
| status | VARCHAR(16) | NOT NULL; estado posterior a la actualización |
| note | TEXT | NULL; nota de seguimiento |
| occurred_at | TIMESTAMPTZ | NOT NULL DEFAULT now() |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT now() |

Índice `(owner_id, request_id, occurred_at)`. Cada cambio inserta una entrada y actualiza estado actual en la solicitud en una transacción.

### `password_reset_tokens`

Tokens de recuperación de uso único.

| Columna | Tipo | Restricciones/propósito |
|---|---|---|
| id | UUID | PK |
| user_id | UUID | NOT NULL FK `users(id)` ON DELETE CASCADE |
| token_hash | VARCHAR(128) | NOT NULL UNIQUE; nunca token claro |
| expires_at | TIMESTAMPTZ | NOT NULL |
| used_at | TIMESTAMPTZ | NULL |
| created_at | TIMESTAMPTZ | NOT NULL DEFAULT now() |

Índices `(user_id, expires_at)`; limpiar tokens expirados según retención. El token claro se envía una sola vez por canal seguro.

## 3. Relaciones e integridad referencial

```mermaid
erDiagram
  USERS ||--o{ PROPERTIES : owns
  USERS ||--o{ TENANTS : registers
  USERS ||--o{ CONTRACTS : owns
  USERS ||--o{ PAYMENTS : owns
  USERS ||--o{ MAINTENANCE_REQUESTS : owns
  USERS ||--o{ PASSWORD_RESET_TOKENS : requests
  PROPERTIES ||--o{ CONTRACTS : leased_under
  TENANTS ||--o{ CONTRACTS : signs
  CONTRACTS ||--o{ PAYMENTS : generates
  PROPERTIES ||--o{ MAINTENANCE_REQUESTS : has
  TENANTS o|--o{ MAINTENANCE_REQUESTS : reports
  MAINTENANCE_REQUESTS ||--o{ MAINTENANCE_UPDATES : tracks
```

- Un usuario tiene cero o muchos inmuebles, contactos, contratos, pagos y solicitudes.
- Un contrato vincula exactamente un inmueble y un inquilino; inmueble/inquilino pueden aparecer en contratos históricos.
- Un contrato genera cero o muchas obligaciones de pago; cada pago pertenece a un contrato.
- Cada solicitud pertenece a un inmueble; reportante inquilino es opcional.
- FK compuestas con propietario impiden relacionar accidentalmente registros de cuentas distintas. Para ello se requieren `UNIQUE(owner_id,id)` en tablas referenciadas, aunque `id` ya sea global PK.
- `ON DELETE RESTRICT` para inmuebles, inquilinos y contratos con historia; baja lógica y retención preservan referencias. Tokens pueden borrarse en cascada por cuenta.

## 4. Normalización

El diseño se aproxima a 3FN: datos de cuenta, inmueble, contacto, contrato, obligación y solicitud se almacenan una sola vez. Nombre/dirección del inquilino no se copian en pagos; se unen mediante contrato. Ocupación, inquilino actual, renta vigente, estado vencido, resúmenes y tasas se derivan, evitando columnas agregadas desactualizadas. `reference` es identificador humano adicional, no reemplazo de PK. `currency` se repite en pago como moneda histórica de la obligación; se valida contra el contrato. La única posible denormalización (estado actual de mantenimiento con bitácora) se justifica por lectura sencilla y se actualiza transaccionalmente.

## 5. Reglas de integridad

- Toda entidad de cartera lleva `owner_id`; se deriva del JWT y nunca se permite reasignar por API.
- Contrato requiere propiedad e inquilino del mismo usuario, fechas válidas e importes `NUMERIC` positivos/no negativos como corresponda.
- No debe haber dos contratos que ocupen el mismo inmueble con períodos solapados. La aplicación debe validar con bloqueo transaccional por inmueble; se puede evaluar restricción de exclusión PostgreSQL con `daterange` y estados bloqueantes si se aprueba extensión `btree_gist`.
- `end_date` inclusive; dos contratos son consecutivos válidos si el siguiente inicia el día posterior. Confirmar interpretación antes de migración.
- Pago debe pertenecer a contrato del propietario y obligación única por contrato/período; estado, fecha cobrada y método coherentes.
- Solicitud siempre ligada a propiedad propia; reportante solo se asocia si pertenece a la misma cartera y su relación con el inmueble es válida cuando se imponga esa regla.
- El borrado lógico no elude unicidad; definir índices únicos parciales para referencias/emails de registros vigentes.
- Restricciones PostgreSQL complementan validación API; las transacciones protegen carrera de solapamiento/duplicidad.

## 6. Decisiones pendientes antes de implementar

1. **Contrato activo y solapamiento:** cuáles estados bloquean ocupación; vigencias inclusivas/exclusivas, fecha de corte y política de excepciones.
2. **Disponibilidad y renta de inmueble:** el diseño permite editar estado y renta en inmueble, mientras el detalle contractual también contiene renta. Determinar si ocupado/disponible y renta se derivan enteramente del contrato o existe estado manual de preparación y renta ofertada.
3. **Generación de pagos:** periodicidad mensual es visible, pero no se especifica si las obligaciones se generan automáticamente al crear contrato o manualmente; regla del día 29-31 en meses cortos y tratamiento de contratos parciales.
4. **Pagos:** confirmar pago único total vs parcial/múltiple, reversos y duplicados; decidir lista de métodos y si se permite editar/eliminar pago asentado.
5. **Moneda:** prototipo usa EUR; confirmar moneda única por cuenta/contrato o soporte multidivisa, redondeo y conversión (esta última fuera de alcance propuesto).
6. **Inquilinos:** email/teléfono obligatorios, unicidad y posibilidad de reutilizar contacto en varios contratos; estado Activo/Histórico derivado o editable.
7. **Datos de cuenta:** definir residencia del canal preferido (prototipo lo muestra en formulario de inquilino), idiomas/monedas permitidos y política de cambio de email.
8. **Identificadores:** formato/generación de referencias legibles INM/INQ/CTR/MAN.
9. **Recuperación/sesión:** proveedor de correo, duración del token JWT, refresh/revocación y política de contraseñas.
10. **Retención/baja:** cuándo archivar/borrar lógico cuentas, inmuebles e inquilinos; reglas de conservación de datos personales y financieros.
11. **Mantenimiento:** lista final de estados, si cancelación es necesaria, obligatoriedad del reportante y reglas para ligar reportante al alquiler.

Son propuestas de esquema, no reglas confirmadas por la maqueta. Deben cerrarse antes de congelar migraciones iniciales.
