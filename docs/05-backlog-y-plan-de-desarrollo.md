# 05. Backlog y plan de desarrollo

## 1. Épicas

| Épica | Resultado |
|---|---|
| EP-01 | Configuración inicial del proyecto: monolito, React, PostgreSQL y convenciones. |
| EP-02 | Autenticación y seguridad: acceso, recuperación, autorización y aislamiento. |
| EP-03 | Gestión de inmuebles: cartera, filtros, fichas y formularios. |
| EP-04 | Gestión de inquilinos: directorio, alta, edición y perfil. |
| EP-05 | Gestión de contratos: vigencias, condiciones y conflictos de ocupación. |
| EP-06 | Gestión de pagos: obligaciones y registro administrativo de cobros. |
| EP-07 | Gestión de mantenimiento: incidencias y seguimiento. |
| EP-08 | Dashboard: indicadores y vencimientos próximos. |
| EP-09 | Reportes: ingresos, saldos y ocupación por período. |
| EP-10 | Perfil y configuración: datos personales, preferencias y contraseña. |

Estimación en puntos Fibonacci (1,2,3,5,8); sirve para ordenar y revisar avance, no equivale a días. IDs HU únicos. Las tareas son una descomposición de implementación, no historias adicionales. Cada criterio debe verificarse en la interfaz y API con usuario propio y usuario de prueba diferente.

## 2. Historias de usuario

### EP-01: Configuración inicial

#### HU-001: Base del proyecto y persistencia

**Como** desarrollador, **quiero** iniciar la estructura React/Spring Boot/PostgreSQL y ejecutar migraciones, **para** entregar funcionalidades sobre una base reproducible.

- **Criterios:** ambos proyectos arrancan localmente; configuración por perfiles; conexión PostgreSQL externa a código; migraciones aplican desde una DB limpia; respuesta de salud no filtra secretos; instrucciones de ejecución documentadas.
- **Prioridad:** Alta. **Dependencias:** ninguna. **Estimación:** 8.
- **Tareas:** Backend: crear módulos por feature, configuración, validación, handler de errores, health endpoint. Frontend: rutas base, layout adaptable y cliente HTTP. DB: migración inicial, convenciones UUID/auditoría/índices; definir herramientas de migración.

### EP-02: Autenticación y seguridad

#### HU-002: Inicio y cierre de sesión

**Como** propietario, **quiero** entrar con correo y contraseña y cerrar mi sesión, **para** consultar mi cartera de forma segura.

- **Criterios:** correo normalizado; credencial válida permite entrar; inválida genera mensaje genérico; API entrega JWT válido; rutas privadas requieren token; logout borra credencial de cliente; ningún hash o secreto se retorna.
- **Prioridad:** Alta. **Dependencias:** HU-001. **Estimación:** 8.
- **Tareas:** Backend: User entity/repository, BCrypt, AuthService/controller, filtro y configuración Spring Security. Frontend: login, AuthContext, protección de rutas, manejo expiración y logout. DB: tabla `users`, índice único de correo.

#### HU-003: Recuperación y cambio de contraseña

**Como** propietario, **quiero** recuperar o cambiar mi contraseña, **para** restablecer el acceso de forma controlada.

- **Criterios:** la solicitud no revela existencia del correo; token vencido/usado se rechaza; el nuevo password requiere confirmación y contraseña actual en flujo desde sesión; hash BCrypt actualizado; token solo se consume una vez. En demo se informa si el envío real aún no está configurado.
- **Prioridad:** Alta. **Dependencias:** HU-002; proveedor de correo para envío real. **Estimación:** 5.
- **Tareas:** Backend: servicio de tokens hash/expiry/uso, endpoints forgot/reset/password change, política de contraseña. Frontend: pantallas de solicitud, confirmación y formulario de cambio. DB: `password_reset_tokens`, limpieza por retención. Integración: configurar mailer/secreto solo al tener proveedor.

#### HU-004: Aislamiento de cartera

**Como** propietario, **quiero** que cada operación se limite a mi cuenta, **para** mantener privada mi información.

- **Criterios:** identidad se obtiene del principal; las consultas ignoran ownerId del cliente; FK referidas ajenas fallan; GET por UUID de otro propietario no revela datos; pruebas cruzadas cubren lecturas y mutaciones.
- **Prioridad:** Alta. **Dependencias:** HU-002, HU-001. **Estimación:** 5.
- **Tareas:** Backend: utilidades/principal owner, repositorios filtrados y políticas en servicios. DB: FK compuestas con owner_id y restricciones. Frontend: no enviar ownerId como autoridad.

### EP-03: Gestión de inmuebles

#### HU-005: Alta, edición y ficha de inmueble

**Como** propietario, **quiero** registrar y actualizar inmuebles, **para** mantener mi cartera al día.

- **Criterios:** campos alineados al prototipo (nombre, tipo, dirección, superficie, renta y estado); validación acordada; inmueble aparece en ficha/lista tras guardar; ficha muestra referencia y relaciones disponibles; no se guarda con owner distinto; estado ocupado no contradice contrato efectivo según decisión de dominio.
- **Prioridad:** Alta. **Dependencias:** HU-001, HU-004, resolución de estado/renta (RN-012). **Estimación:** 8.
- **Tareas:** Backend: entidad/DTO/mapper/repositorio/servicio/controlador, reglas y bajas lógicas. Frontend: formulario alta/edición, ficha y campos reutilizables. DB: `properties`, FK, índices, checks de superficie.

#### HU-006: Listado, búsqueda y filtros de inmuebles

**Como** propietario, **quiero** buscar y filtrar inmuebles, **para** localizar propiedades rápidamente.

- **Criterios:** columnas nombre/dirección, tipo, inquilino, renta y estado; búsqueda nombre/dirección; filtro todos/ocupado/disponible; paginación estable; contadores y lista comparten propietario y filtro.
- **Prioridad:** Alta. **Dependencias:** HU-005, HU-009. **Estimación:** 5.
- **Tareas:** Backend: filtros/paginación y proyección de contrato vigente. Frontend: tabla adaptable, query state, filtros, limpieza, estados vacío/carga/error. DB: índices de propietario/estado/nombre y estrategia de búsqueda.

### EP-04: Gestión de inquilinos

#### HU-007: Crear/editar y consultar inquilino

**Como** propietario, **quiero** guardar contactos y consultar su perfil, **para** relacionarlos con mis alquileres.

- **Criterios:** alta acepta «sin asignar»; edición permite canal preferido; el perfil muestra datos y relaciones; relación con inmueble se obtiene por contrato, no se crea contrato implícito; datos válidos; datos ajenos inaccesibles.
- **Prioridad:** Alta. **Dependencias:** HU-004. **Estimación:** 8.
- **Tareas:** Backend: Tenant entity/DTO/service/controller, validaciones y vista de relaciones. Frontend: directorio, formulario, ficha. DB: `tenants`, índices y unicidad acordada.

#### HU-008: Directorio y búsqueda de inquilinos

**Como** propietario, **quiero** consultar inquilinos y su estado, **para** identificar contactos y contratos por vencer.

- **Criterios:** directorio presenta nombre, email, inmueble, teléfono, inicio y estado; conteo de contratos próximos usa 60 días; sin contrato activo muestra estado definido; paginación aplica por propietario.
- **Prioridad:** Media. **Dependencias:** HU-007, HU-009. **Estimación:** 3.
- **Tareas:** Backend: consulta paginada con contrato/inmueble vigente y conteo. Frontend: tabla/directorio y navegación a fichas. DB: índices necesarios tras revisar consulta.

### EP-05: Gestión de contratos

#### HU-009: Crear contrato y proteger vigencias

**Como** propietario, **quiero** crear un contrato con inmueble, inquilino, fechas y condiciones, **para** formalizar la ocupación en mi registro.

- **Criterios:** inmueble e inquilino de mi cartera; inicio/fin e importes válidos; estado inicial visible (incluye borrador); contrato solapado bloqueante genera conflicto incluso con solicitudes simultáneas; se conserva referencia e historial; reglas de límites de fechas acordadas.
- **Prioridad:** Alta. **Dependencias:** HU-005, HU-007, HU-004; decisiones de solapamiento y estados. **Estimación:** 8.
- **Tareas:** Backend: entity, Create/Update DTOs, servicio transaccional, comprobación de solapamiento, endpoint y errores 409. Frontend: selección de referencias, formulario y feedback de conflicto. DB: `contracts`, FK compuestas, checks e índices; posible exclusion constraint tras decisión.

#### HU-010: Listar, consultar y actualizar contratos

**Como** propietario, **quiero** revisar contratos, próximos vencimientos y condiciones, **para** anticipar renovaciones.

- **Criterios:** listado muestra referencia, inmueble, inquilino, vigencia y estado; detalle agrega renta, fianza y día de pago; «Por vencer» usa horizonte acordado de 60 días; edición no permite cambios que creen solapamiento; vencimiento no borra historial.
- **Prioridad:** Alta. **Dependencias:** HU-009. **Estimación:** 5.
- **Tareas:** Backend: queries de lista/detalle, edición y cálculo de estado efectivo. Frontend: tabla, ficha, edición y enlaces. DB: índices owner/status/end_date/property.

### EP-06: Gestión de pagos

#### HU-011: Registrar y consultar obligaciones/cobros

**Como** propietario, **quiero** registrar manualmente el estado y cobro de rentas, **para** controlar importes pendientes y pagados.

- **Criterios:** cada fila relaciona obligación con contrato propio; importe NUMERIC positivo, vencimiento y período definidos; al pagar requiere fecha y método; estado no pagado se vuelve vencido al superar fecha; una obligación duplicada se rechaza; no se realizan transferencias externas; filtro de período/estado coincide con detalle.
- **Prioridad:** Alta. **Dependencias:** HU-009, HU-004 y decisión RN-039 de generación de obligaciones/parcialidad. **Estimación:** 8.
- **Tareas:** Backend: Payment entity/DTO/service/controller, reglas de estado e idempotencia/conflicto, filtros. Frontend: historial, filtro, formulario registrar pago, confirmación/errores. DB: `payments`, FK, unique contrato/período, CHECK monto/estado e índices.

#### HU-012: Corregir/consultar historial financiero

**Como** propietario, **quiero** consultar pagos históricos vinculados a contrato e inmueble, **para** rastrear cada obligación.

- **Criterios:** ficha/listado muestra concepto, inmueble, importe, vencimiento, estado y fecha de cobro; registros asentados no desaparecen por baja de contrato; corrección/reverso sigue política auditada acordada.
- **Prioridad:** Media. **Dependencias:** HU-011 y decisión de corrección. **Estimación:** 3.
- **Tareas:** Backend: detalle y reglas de corrección si aprobadas. Frontend: detalle/historial. DB: auditoría o transacción separada si se requieren reversiones.

### EP-07: Gestión de mantenimiento

#### HU-013: Crear y consultar solicitudes

**Como** propietario, **quiero** registrar incidencias vinculadas a un inmueble, **para** organizar su atención.

- **Criterios:** captura título, inmueble, fecha, descripción, prioridad y estado inicial; inmueble debe ser propio; listado y ficha muestran datos; reportante aparece cuando exista; estados/prioridades admitidos están acotados.
- **Prioridad:** Alta. **Dependencias:** HU-005, HU-004, HU-007 opcional. **Estimación:** 5.
- **Tareas:** Backend: entidades/DTOs/servicio/controlador y autorización. Frontend: lista, formulario y ficha. DB: `maintenance_requests`, FK compuesta e índices.

#### HU-014: Seguimiento de mantenimiento

**Como** propietario, **quiero** actualizar el estado y guardar notas, **para** mantener el seguimiento de cada incidencia.

- **Criterios:** permite cambio a estados válidos y nota/fecha; mantiene estado actual e historial ordenado; el cambio no afecta otra cuenta; ficha refleja el último estado.
- **Prioridad:** Media. **Dependencias:** HU-013. **Estimación:** 5.
- **Tareas:** Backend: transición transaccional y endpoint; Frontend: diálogo actualizar estado y bitácora; DB: `maintenance_updates` y FK compuesta.

### EP-08: Dashboard

#### HU-015: Indicadores de cartera y cobros

**Como** propietario, **quiero** ver un resumen de inmuebles e ingresos, **para** entender el estado de mi cartera al abrir el panel.

- **Criterios:** total, ocupados/disponibles, cobrado, saldo pendiente/vencido y contratos que terminan en 60 días proceden de consultas; ceros y cartera vacía se manejan; enlaces conducen a filtros equivalentes; suma no mezcla monedas.
- **Prioridad:** Alta. **Dependencias:** HU-006, HU-008, HU-010, HU-011; definición de estado y obligaciones. **Estimación:** 8.
- **Tareas:** Backend: servicio agregado optimizado y endpoint por período. Frontend: tarjetas, resumen de cobros, vencimientos y estados vacío/carga. DB: índices y revisión de plan de consulta.

#### HU-016: Tendencia mensual y ocupación visual

**Como** propietario, **quiero** ver la tendencia de ingresos y ocupación, **para** reconocer cambios en mi cartera.

- **Criterios:** serie mensual derivada de cobros durante rango; ocupación deriva de contratos/estados definidos; etiqueta de período y moneda visible; visualizaciones accesibles y consistentes con reporte.
- **Prioridad:** Media. **Dependencias:** HU-015. **Estimación:** 5.
- **Tareas:** Backend: agregación mensual y porcentaje. Frontend: gráficos/alternativa textual y filtros. DB: validar consultas y volumen objetivo.

### EP-09: Reportes

#### HU-017: Ingresos y saldos por período

**Como** propietario, **quiero** consultar renta prevista, cobrada y saldo por período, **para** revisar el desempeño financiero administrativo.

- **Criterios:** período se valida; previsto se basa en obligaciones generadas; cobrado se atribuye a fecha de cobro; saldo se separa pendiente/vencido; enlaces abren listados equivalentes; importes de moneda distinta no se suman.
- **Prioridad:** Alta. **Dependencias:** HU-011, HU-015 y decisión de generación de obligaciones. **Estimación:** 5.
- **Tareas:** Backend: endpoint de resumen/rango y consultas. Frontend: selector de mes, métricas y vínculos a pagos. DB: índices de período, vencimiento y cobro.

#### HU-018: Reporte de ocupación

**Como** propietario, **quiero** consultar cuántos inmuebles están ocupados o disponibles, **para** conocer la utilización de la cartera.

- **Criterios:** porcentaje se calcula a fecha de corte; total cero no produce división inválida; detalle de estados coincide con inmuebles elegibles; filtro y navegación están disponibles.
- **Prioridad:** Media. **Dependencias:** HU-005, HU-009, definición RN-012. **Estimación:** 3.
- **Tareas:** Backend: consulta a fecha de corte. Frontend: distribución y vínculo. DB: índices property/contract.

### EP-10: Perfil y configuración

#### HU-019: Editar perfil y preferencias

**Como** propietario, **quiero** actualizar mis datos, idioma, moneda y avisos, **para** adaptar mi cuenta.

- **Criterios:** perfil muestra nombre, email, teléfono y rol de propietario; preferencias soportadas se persisten; se valida correo; formato de moneda no altera valores almacenados; preferencia de avisos controla avisos visuales configurados.
- **Prioridad:** Media. **Dependencias:** HU-002. **Estimación:** 5.
- **Tareas:** Backend: endpoints `/me` y preferencias, DTOs y autorización. Frontend: formularios de perfil/preferencias. DB: columnas de usuario o tabla de configuración según decisión.

#### HU-020: Avisos y período consultado

**Como** propietario, **quiero** revisar avisos de pagos vencidos y contratos próximos y elegir un período, **para** atender asuntos prioritarios.

- **Criterios:** avisos enlazan a datos de propietario; el selector muestra período seleccionado; conteos corresponden a reglas del dashboard; no se envían avisos externos en MVP.
- **Prioridad:** Media. **Dependencias:** HU-010, HU-011, HU-015, HU-019. **Estimación:** 3.
- **Tareas:** Backend: consulta consolidada de avisos y filtro temporal. Frontend: centro de avisos, selector de período. DB: índices ya definidos.

#### HU-021: Navegación adaptable

**Como** propietario, **quiero** acceder a las funciones desde escritorio o móvil, **para** gestionar la cartera en distintos tamaños de pantalla.

- **Criterios:** menú lateral escritorio y navegación compacta coherente con prototipo móvil; acceso a nueve módulos y cuenta; formularios y tablas mantienen acciones esenciales; foco/teclado y etiquetas comprensibles.
- **Prioridad:** Alta. **Dependencias:** HU-001 y evolución de páginas. **Estimación:** 5.
- **Tareas:** Frontend: layout adaptable, menú, rutas, estados comunes, revisión visual contra PDF. Backend: endpoints no cambian por dispositivo.

## 3. Trazabilidad RF a historias

| Requerimiento | Historia(s) |
|---|---|
| RF-001, RF-003 | HU-002 |
| RF-002, RF-022 | HU-003 |
| RF-004 | HU-020, HU-021 |
| RF-005, RF-006, RF-007 | HU-005, HU-006 |
| RF-008, RF-009 | HU-007, HU-008 |
| RF-010, RF-011 | HU-009, HU-010 |
| RF-012, RF-013 | HU-011, HU-012 |
| RF-014, RF-015, RF-016 | HU-013, HU-014 |
| RF-017, RF-018 | HU-015, HU-016 |
| RF-019 | HU-017, HU-018 |
| RF-020, RF-021 | HU-019 |

HU-004 implementa el control transversal de acceso; HU-001 satisface estructura técnica; HU-020 concreta avisos/período; HU-021 responde a las variantes de escritorio/móvil del diseño.

## 4. Orden de implementación

1. **HU-001:** repositorios, arranque, esquema inicial, migraciones, perfiles y contratos JSON.
2. **HU-002 + HU-004:** acceso y aislamiento antes de exponer datos.
3. **HU-005 + HU-006:** inmuebles y consultas de cartera.
4. **HU-007 + HU-008:** contactos y relaciones.
5. **HU-009 + HU-010:** contratos y restricción de solapamiento.
6. **HU-011 + HU-012:** obligación/cobro; requiere resolver generación y pagos parciales antes de estabilizar modelo.
7. **HU-013 + HU-014:** mantenimiento.
8. **HU-015 + HU-016:** dashboard sobre registros operativos reales.
9. **HU-017 + HU-018:** reportes y coherencia de agregados.
10. **HU-003, HU-019, HU-020 y HU-021:** recuperación real al disponer de correo; perfil, preferencias, avisos y refinamiento adaptable. HU-003 puede iniciarse antes si se implementa primero con canal de demo claramente indicado.
11. Cierre: pruebas de integración, autorización cruzada, validación visual con nueve áreas del PDF, revisión de seguridad, copia/restauración y documentación.

Antes de migración inicial, resolver decisiones de identidad/estado y calendario. Se puede implementar primero un vertical slice (login → inmueble → contrato → obligación → dashboard), luego completar módulos paralelos si hay equipo.

## 5. Definition of Done

Una historia está terminada cuando:

- Criterios de aceptación reproducibles están cumplidos en frontend y API.
- Validaciones y autorización se aplican en backend; referencias entre propietarios se rechazan.
- Persistencia, índices, restricciones y migración están incluidos cuando proceda.
- Errores tienen formato coherente, mensaje útil y no filtran secretos/PII.
- Se manejan estados de carga, error, vacío y éxito; interfaz usable en móvil/escritorio.
- Pruebas unitarias de reglas y pruebas de integración/API apropiadas pasan; casos negativos de autorización están cubiertos.
- Se revisó la integración con historias dependientes y no se rompieron agregados existentes.
- Documentación de API, decisiones y comportamiento se actualiza cuando corresponde.
- El cambio se revisa en control de versiones y no incluye datos reales, credenciales ni dependencias sin justificar.

## 6. Plan de referencia de 16 semanas

Viable para una persona con alcance MVP; planifica reservar tiempo explícito para integración y corrección. Semanas expresan secuencia orientativa, no promesa de alcance cerrado. Un equipo puede paralelizar UI/backend tras acordar DTOs y reglas, pero las decisiones de modelo siguen siendo dependencias.

| Semanas | Fase / épicas | Actividades y dependencias | Entregable y validación |
|---|---|---|---|
| 1 | EP-01 | Refinar decisiones bloqueantes; preparar repo, estructura React/Spring, PostgreSQL, migraciones, estilo API. | Aplicaciones arrancan y DB limpia migra; revisión del contrato API. |
| 2-3 | EP-02 | JWT, BCrypt, login/logout, protección de rutas, aislamiento en servicios/consultas. Definir tokens, CORS y manejo de secretos. | Acceso funcional; pruebas de token inválido y aislamiento entre dos propietarios. |
| 4-5 | EP-03 | CRUD inmueble, tabla/búsqueda/filtro, ficha y responsive inicial. | Flujo inmueble persistido; casos de campos/propiedad ajena. |
| 6 | EP-04 | Directorio, CRUD contacto, perfil y relaciones por contrato. | Alta sin asignar y navegación de ficha; validar email/contacto. |
| 7-8 | EP-05 | Crear/listar/editar contrato, vigencia y solapamiento concurrente. | Contrato asociado y bloqueos correctos; historial preservado. |
| 9-10 | EP-06 | Decidir y generar obligación, estados por vencimiento, registro manual, historial. | Pago de período, pendiente/vencido/pagado y no duplicidad probados. |
| 11 | EP-07 | Solicitudes, prioridad/estado, notas e historial de cambios. | Seguimiento completo vinculado a inmueble. |
| 12 | EP-08 | Resúmenes de cobro, cartera, ocupación, contratos próximos y gráfico. | Indicadores reconciliados con listados en período de prueba. |
| 13 | EP-09 | Selector de mes/rango, reportes financieros y ocupación. | Totales y detalles coinciden; período vacío/filtros validados. |
| 14 | EP-10 | Perfil, preferencias, avisos, cambio/recuperación de contraseña según integración disponible. | Datos persisten; demo sin correo no aparenta envío real. |
| 15 | Integración | Repaso de todas las pantallas del PDF, accesibilidad básica, estados responsive, errores, rendimiento con volumen representativo. | Versión candidata; defectos críticos resueltos. |
| 16 | Cierre | Pruebas de integración/regresión, seguridad, migración y respaldo/restauración, manual de despliegue y revisión final. | MVP reproducible y validado; decisiones futuras registradas. |

### Paralelización si hay equipo

Tras cerrar contratos API y modelo, una persona puede construir UI de inmuebles/contactos mientras otra implementa sus servicios; posteriormente frontend de contratos/pagos puede avanzar con mocks mientras backend consolida reglas. Un integrante puede preparar estrategia de pruebas y regresión en paralelo. No paralelizar migraciones concurrentes ni cálculos de reportes antes de acordar estados y período; una sola persona sigue el plan secuencial indicado.
