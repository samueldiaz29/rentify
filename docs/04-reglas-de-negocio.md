# 04. Reglas de negocio

## Cómo leer este documento

**Confirmada por alcance/diseño** indica que está explícita en el encargo o representada en la interfaz. **Propuesta por validar** completa una ambigüedad y no debe tratarse como decisión cerrada. La interfaz de referencia es un prototipo ficticio de junio de 2026 en EUR; sus ejemplos no constituyen datos reales ni política productiva.

## 1. Usuarios y autenticación

| ID | Regla | Estado |
|---|---|---|
| RN-001 | El usuario de la aplicación en MVP es el propietario; no se crean roles adicionales ni acceso de inquilinos. | Confirmada |
| RN-002 | Las contraseñas se verifican con BCrypt y nunca se almacenan ni retornan en texto claro. | Confirmada por stack |
| RN-003 | Las rutas privadas exigen autenticación JWT válida; validar firma y expiración en cada solicitud. | Confirmada por stack; duración pendiente |
| RN-004 | La recuperación no revela si un correo está registrado; token de un uso, expiración configurada y hash persistido. | Propuesta técnica necesaria |
| RN-005 | Cambiar contraseña exige contraseña actual, nueva contraseña y confirmación coincidente según el formulario. | Confirmada por diseño; política de complejidad pendiente |
| RN-006 | El propietario solo accede a su información. La identidad propietaria proviene del principal autenticado, nunca del cuerpo de la petición. | Confirmada |
| RN-007 | El logout borra la credencial del cliente. Para revocar JWT antes de expirar se necesita blacklist o refresh-token revocable. | Borrar cliente: confirmada; revocación inmediata: decisión técnica pendiente |
| RN-008 | Avisos de vencimiento son preferencia visual; no se enviarán correo/SMS/push en MVP sin integración aprobada. | Propuesta alineada a prototipo |

## 2. Inmuebles

| ID | Regla | Estado |
|---|---|---|
| RN-009 | Un propietario registra varios inmuebles; cada inmueble pertenece a un único propietario. | Confirmada |
| RN-010 | El formulario visible incluye nombre, tipo, dirección, superficie, renta mensual y estado; nombre/tipo/dirección son candidatos a obligatorios y opcionales de superficie/renta deben validarse con producto. | Campos: confirmados; obligatoriedad exacta: propuesta |
| RN-011 | Superficie, si se informa, debe ser mayor que cero; renta no negativa y almacenada en NUMERIC; moneda determinada por contrato/preferencia según decisión. | Propuesta técnica |
| RN-012 | Estados visibles son Ocupado y Disponible. Para el cómputo fiable se propone derivarlos de contrato efectivo; el formulario también permite elegir estado manual, por lo que fuente de verdad está pendiente. | Valores confirmados; derivación: propuesta |
| RN-013 | El inmueble con contrato, pagos o mantenimiento relacionado no se elimina físicamente; se archiva/inactiva conservando historial. | Propuesta necesaria para integridad |
| RN-014 | La referencia legible de inmueble es única dentro de la cartera. | Diseño muestra referencia; formato/unicidad propuestos |

## 3. Inquilinos

| ID | Regla | Estado |
|---|---|---|
| RN-015 | El inquilino es un contacto asociado a alquileres, no un usuario autenticado. | Confirmada por alcance/diseño |
| RN-016 | Perfil presenta nombre, correo, teléfono y canal preferido; alta presenta nombre, correo, teléfono y asignación opcional «Sin asignar». | Confirmada por diseño |
| RN-017 | Alta/edición valida nombre no vacío y formatos de correo/teléfono cuando se proporcionan. Requerir correo o teléfono y unicidad del correo necesita confirmación. | Validación básica propuesta; campos requeridos pendientes |
| RN-018 | La asignación directa de un inmueble en el alta no crea contrato ni marca al inmueble como ocupado. | Propuesta para preservar consistencia |
| RN-019 | El estado Activo puede derivarse de contrato vigente; no se debe mantener incoherente una etiqueta manual con la vigencia. Confirmar semántica de histórico. | Diseño muestra Activo; regla pendiente |
| RN-020 | No borrar físicamente inquilino con contrato histórico; desactivar/archivar y preservar datos referenciados. | Propuesta |

## 4. Contratos

| ID | Regla | Estado |
|---|---|---|
| RN-021 | Cada contrato relaciona exactamente un inmueble y un inquilino del mismo propietario. | Confirmada |
| RN-022 | El formulario contiene fechas de inicio y fin, renta mensual, fianza y estado inicial (incluye Borrador); detalle muestra día habitual de pago. | Confirmada por diseño |
| RN-023 | Fin no puede preceder a inicio; renta mayor que cero; fianza cero o positiva; fechas persistidas como DATE y dinero como NUMERIC. | Propuesta necesaria |
| RN-024 | Un inmueble no puede tener dos contratos activos con períodos solapados. Validar en servidor y transacción; operación concurrente también debe protegerse en DB. | Confirmada por alcance |
| RN-025 | Convención propuesta de intervalos inclusivos: el contrato termina al final de `end_date`; siguiente inicia como pronto el día posterior. El tipo de fecha y si se permite inicio/end el mismo día deben confirmarse. | Propuesta |
| RN-026 | Estados persistidos propuestos: Borrador, Activo, Terminado y Cancelado. «Por vencer» se calcula si activo y fin entre fecha actual y fecha actual + 60 días; «Vencido» si ya pasó fin sin cierre. | Estados Activo/Por vencer visibles; mapa y cálculo de cierre propuestos |
| RN-027 | El vencimiento no modifica automáticamente los datos históricos; al vencer, el estado efectivo pasa a vencido/terminado según política, sin borrar contrato. Definir tarea programada o cálculo en lectura. | Propuesta |
| RN-028 | Renovar crea contrato sucesor o extiende el existente solo tras decisión explícita; preservar historial de condiciones anteriores. | Propuesta pendiente |
| RN-029 | Finalización anticipada conserva fecha y motivo de terminación; transiciones permitidas se restringen y auditan. | Propuesta |
| RN-030 | No debe existir una relación duplicada de inquilino actual en inmueble: se obtiene del contrato vigente. | Propuesta de normalización |

## 5. Pagos

| ID | Regla | Estado |
|---|---|---|
| RN-031 | El módulo es control administrativo manual; no ejecuta transferencias ni usa pasarela de pagos. | Confirmada |
| RN-032 | El registro visible captura concepto, inmueble (debe resolverse a contrato/obligación), importe, fecha de cobro, método y estado. La tabla presenta además vencimiento. | Confirmada por diseño |
| RN-033 | Una obligación de pago debe pertenecer a un contrato del mismo propietario; importe > 0 y moneda acorde al contrato. | Confirmada en relación; validación propuesta |
| RN-034 | Estados de interfaz: Pagado, Pendiente, Vencido. Pendiente si no pagado y fecha de vencimiento es hoy o futura; vencido si no pagado y fecha de vencimiento anterior a hoy; pagado al registrar cobro. | Estados confirmados; algoritmo de fecha propuesto |
| RN-035 | Para cuenta/fecha de corte, estado vencido se calcula dinámicamente y no se guarda como estado manual. Pagado prevalece sobre vencimiento: un pago tardíamente registrado queda Pagado con fecha real del cobro. | Propuesta técnica |
| RN-036 | Registrar cancelación cambia estado a pagado, guarda instante/fecha de pago y método en la misma transacción; impedir paid sin fecha y pendiente con fecha de cobro. | Propuesta coherente con formulario |
| RN-037 | Período de renta, vencimiento y obligación deben ser únicos por contrato/período. No crear duplicado; responder conflicto y permitir localizar el registro existente. | Propuesta; unicidad del período debe confirmarse |
| RN-038 | Propuesta MVP: una obligación se cancela con un cobro total. No se soportan pagos parciales, varias transacciones, devolución o reverso hasta confirmar. No sobreescribir un cobro asentado: procedimiento de corrección aún pendiente. | Decisión pendiente |
| RN-039 | Se recomienda generar obligaciones al crear/activar contrato según periodicidad, pero el diseño no muestra generación ni calendario completo; la política de generación manual/automática y meses parciales es bloqueante para reportes de renta prevista. | Pendiente de confirmación |
| RN-040 | Métodos de pago son informativos (el prototipo muestra Transferencia); no implican integración bancaria. | Confirmada; catálogo final pendiente |

## 6. Mantenimiento

| ID | Regla | Estado |
|---|---|---|
| RN-041 | Cada solicitud refiere a exactamente un inmueble propio y almacena título, descripción, fecha, prioridad y estado. | Confirmada por diseño/alcance |
| RN-042 | Prioridades visibles: alta, media y baja; estados visibles: abierta, en curso y resuelta. Valores internos propuestos OPEN/IN_PROGRESS/RESOLVED; cancelar requiere confirmar. | Valores visibles confirmados; catálogo técnico propuesto |
| RN-043 | Reportante puede referir a inquilino asociado; se valida pertenencia a la cartera y, si se exige, vigencia con el inmueble a fecha de incidencia. | Propuesta; ficha muestra reportante |
| RN-044 | Cambiar estado permite fecha de actualización y nota; conservar cada cambio en bitácora y actualizar estado actual atómicamente. | Confirmada por formulario; histórico propuesto |
| RN-045 | No se elimina físicamente solicitud con seguimiento; se conserva historial. | Propuesta |

## 7. Dashboard

Los indicadores se calculan para el propietario y período seleccionado; el prototipo muestra el mes y un horizonte de 60 días.

| ID | Indicador | Cálculo | Estado |
|---|---|---|---|
| RN-046 | Total de inmuebles | Conteo de inmuebles activos/no archivados en cartera | Definición propuesta; indicador visible |
| RN-047 | Ocupados/disponibles | Conteos basados en contrato efectivo en fecha de corte, o estado manual si se resuelve así. Ocupación = ocupados / total elegible × 100; mostrar 0 si total=0. | Indicador visible; fuente pendiente según RN-012 |
| RN-048 | Ingresos registrados/cobrados | Suma de obligaciones marcadas pagadas con cobro dentro del período; no sumar pagos pendientes. | Propuesta basada en historial |
| RN-049 | Ingresos previstos | Suma de obligaciones con vencimiento dentro del período, de contratos elegibles. No calcular hasta decidir generación de obligaciones. | Propuesta; depende RN-039 |
| RN-050 | Pendiente y vencido | Suma de importes no pagados del período; separar por regla RN-034 al día de corte. | Propuesta |
| RN-051 | Contratos próximos a vencer | Contratos efectivos cuyo fin cae desde fecha de corte hasta 60 días inclusivos; excluir borradores/cancelados/terminados. | Diseño muestra 60 días; política propuesta |
| RN-052 | Gráfico mensual | Agregar cobros por mes, últimos seis meses en vista inicial según gráfico; rango configurable según disponibilidad. | Vista visible; rango propuesto |

## 8. Reportes

| ID | Regla | Estado |
|---|---|---|
| RN-053 | Reporte de ingresos expone previsto, cobrado y saldo por cobrar para período; saldo = obligaciones vencidas o aún pendientes con vencimiento del período, no diferencia ciega entre totales cuando existan pagos extraordinarios. | Métricas confirmadas; definición final propuesta |
| RN-054 | Pago cobrado se atribuye al período de cobro para «ingresos cobrados» y la obligación se atribuye a período de renta/vencimiento para «previsto»; usar bases distintas explícitamente. | Propuesta |
| RN-055 | Ocupación = inmuebles ocupados sobre inmuebles activos elegibles a una fecha de corte; inmuebles sin cartera generan 0%, evitar división por cero. | Métrica visible; política propuesta |
| RN-056 | Filtros temporales usan fechas civiles de la zona horaria de cuenta; inicio y fin inclusivos. El prototipo permite seleccionar mes. | Mes visible; zona y límites propuestos |
| RN-057 | Listas enlazadas a un importe de reporte aplican el mismo propietario, período y clasificación del agregado. | Propuesta de consistencia |

## 9. Reglas transversales

| ID | Regla | Estado |
|---|---|---|
| RN-058 | Aislamiento estricto por propietario en API y DB; comprobar titularidad de ID y de todas las relaciones antes de mutar. | Confirmada |
| RN-059 | Backend valida todos los datos incluso si React los valida; usar restricciones DB para invariantes y transacciones para cambios relacionados. | Confirmada por arquitectura propuesta |
| RN-060 | Instantes de eventos se guardan UTC; fechas de contrato, vencimiento y reportes son DATE; zona de calendario de la cuenta define «hoy». | Propuesta técnica; zona predeterminada pendiente |
| RN-061 | Montos usan NUMERIC con escala decimal, nunca FLOAT/DOUBLE; cada suma compara misma moneda. Preferencia de moneda formatea la vista, no convierte importe. | Confirmada/propuesta técnica |
| RN-062 | Eliminar físicamente solo datos auxiliares expirados según retención. Inmuebles, contactos, contratos, pagos y solicitudes relacionados se archivan o eliminan lógicamente y no borran historia. | Propuesta |
| RN-063 | Registrar auditoría `created_at/updated_at`; conservar quién/cómo cambió un estado financiero o contractual en la medida acordada. | Campos propuestos; detalle de auditoría pendiente |
| RN-064 | Mensajes de error no revelan datos de otra cuenta; recursos ajenos responden como inexistentes (404 recomendado). | Propuesta de seguridad |

## Decisiones funcionales bloqueantes

Antes de implementar persistencia y cálculos deben acordarse: fuente de estado de inmueble, intervalo/solapamiento contractual y estados que ocupan; generación de obligaciones y renta prevista; posibilidad de pagos parciales/corrección; obligatoriedad y unicidad de contacto; moneda por cuenta/contrato; canal de recuperación; política de bajas y duración/revocación de sesión. El esquema y backlog marcan estas dependencias explícitamente.
