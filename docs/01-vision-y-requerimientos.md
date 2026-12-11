# 01. Visión y requerimientos

## 1. Descripción general

### Propósito y problema

Nexo es una plataforma privada para que un propietario gestione desde un único espacio la cartera de inmuebles alquilados: contactos de inquilinos, contratos, cobros administrativos, incidencias de mantenimiento y consultas de cartera. Reduce el seguimiento disperso en hojas de cálculo, correo y recordatorios. El prototipo de referencia (PDF Figma `design/V1__Main_Nexo.pdf`) presenta Madrid, importes en EUR y datos ficticios de junio de 2026; estos son datos de demostración, no restricciones del dominio.

### Público objetivo

Propietarios independientes que administran sus propios inmuebles. El actor principal administra una cuenta y solo accede a los datos asociados a ella. No se diseña para publicar anuncios, buscar inquilinos públicamente ni operar como inmobiliaria.

### Alcance del MVP

- Acceso mediante correo y contraseña, recuperación de contraseña y cierre de sesión.
- Dashboard, navegación, centro de avisos y período de consulta.
- Alta, edición, detalle, listado, búsqueda y filtros de inmuebles.
- Directorio, alta, edición y perfil de inquilinos.
- Alta, edición, consulta y seguimiento de contratos.
- Historial y registro manual de pagos; estados pagado, pendiente y vencido.
- Registro, consulta y seguimiento de mantenimiento.
- Reportes de ingresos, saldos y ocupación.
- Edición del perfil, preferencias (idioma, moneda, avisos) y cambio de contraseña.
- API REST y persistencia relacional con aislamiento de los datos por propietario.

### Fuera del alcance del MVP

Publicación o búsqueda pública de inmuebles; pagos o transferencias procesadas por el sistema; portal de autoservicio para inquilinos; gestión de múltiples usuarios/roles por propietario; firma electrónica, generación jurídica de contratos, contabilidad fiscal, integración bancaria, notificaciones reales por correo/SMS/push y gestión de proveedores. El aviso visual sí está en el prototipo; los canales externos no. La carga de archivos, gastos de mantenimiento, gastos comunes e informes exportables tampoco se muestran y quedan fuera salvo decisión posterior.

## 2. Actores del sistema

| Actor | Descripción |
|---|---|
| Propietario | Persona titular de la cuenta que consulta y mantiene su cartera. Es el actor de negocio del MVP. |
| Usuario autenticado | Sesión de una cuenta de propietario validada. Es el principal técnico para Spring Security; en MVP corresponde al propietario, no a un rol adicional. |

Los inquilinos son registros de contacto relacionados con alquileres, no usuarios de la plataforma según el diseño.

## 3. Requerimientos funcionales

Prioridad: alta = necesaria para el MVP; media = necesaria para completar la experiencia representada; baja = prescindible para el primer corte. Criterios verificables, sin implicar que se hayan construido.

### Autenticación y navegación

| ID | Nombre y descripción | Actor | Prioridad | Criterios de aceptación |
|---|---|---|---|---|
| RF-001 | Iniciar sesión con correo y contraseña. | Propietario | Alta | Acepta credenciales válidas; rechaza inválidas con mensaje genérico; una autenticación correcta habilita rutas privadas y entrega credencial JWT. |
| RF-002 | Solicitar recuperación de contraseña por correo. | Propietario | Alta | Valida formato; responde sin revelar si el correo existe; para cuenta existente permite emitir enlace/token de uso limitado; token inválido, usado o vencido no cambia la contraseña. |
| RF-003 | Cerrar sesión. | Usuario autenticado | Alta | Elimina la credencial del cliente y bloquea las rutas privadas; si se adopta revocación, el token queda invalidado según la política de sesión acordada. |
| RF-004 | Navegar entre secciones y consultar avisos. | Usuario autenticado | Media | La navegación lleva a las nueve áreas; los avisos enlazan al pago o contrato pertinente y no exponen datos ajenos. |

### Cartera y relaciones

| ID | Nombre y descripción | Actor | Prioridad | Criterios de aceptación |
|---|---|---|---|---|
| RF-005 | Consultar, buscar y filtrar inmuebles. | Propietario | Alta | Lista nombre, dirección, tipo, inquilino actual, renta y estado; busca por nombre/dirección; filtra todos/ocupado/disponible; pagina resultados y calcula totales solo sobre la cartera propia. |
| RF-006 | Crear y editar inmueble. | Propietario | Alta | Formulario contempla nombre, tipo, dirección, superficie, renta mensual y estado inicial/actual; valida campos y persistencia; respuesta muestra el inmueble actualizado. La renta puede faltar si está disponible. |
| RF-007 | Consultar ficha de inmueble. | Propietario | Alta | Muestra referencia, atributos, estado y enlaces a inquilino, contrato y solicitud relacionada disponibles; los enlaces conducen a fichas válidas. |
| RF-008 | Consultar directorio y perfil de inquilino. | Propietario | Alta | Lista contacto, inmueble/alquiler relacionado, teléfono, fecha de inicio y estado; perfil muestra correo, teléfono, canal preferido y relaciones. |
| RF-009 | Crear y editar inquilino. | Propietario | Alta | Formulario contempla nombre, correo, teléfono, asignación opcional de inmueble para alta y canal preferido en edición; valida datos y no crea un contrato implícito por asignar un inmueble. |
| RF-010 | Consultar listado y ficha de contrato. | Propietario | Alta | Muestra identificador, inmueble, inquilino, inicio, fin, renta y estado; ficha incluye fianza, día habitual de pago y relaciones cuando existan. |
| RF-011 | Crear/editar contrato y sus condiciones. | Propietario | Alta | Captura inmueble, inquilino, fechas, renta, fianza y estado inicial; valida referencias, fechas y solapamiento; conserva identificador y permite consultar cambios. |
| RF-012 | Consultar historial de pagos por período y estado. | Propietario | Alta | Lista concepto, inmueble/contrato, importe, vencimiento, fecha de cobro si pagado y estado; permite período mensual y filtros todos/pagado/pendiente/vencido. |
| RF-013 | Registrar un pago manual. | Propietario | Alta | Captura concepto, obligación/contrato, importe, fecha de cobro, método y estado según formulario; valida importe y asociación; al marcar pagado persiste fecha de cobro/método y evita duplicar la misma obligación. |
| RF-014 | Consultar mantenimiento. | Propietario | Alta | Lista solicitud, inmueble, fecha, prioridad y estado; ficha incluye descripción, reportado por y relaciones. |
| RF-015 | Crear solicitud de mantenimiento. | Propietario | Alta | Captura título, inmueble, fecha, descripción, prioridad y estado inicial; valida inmueble propio y campos requeridos. |
| RF-016 | Actualizar estado de mantenimiento y añadir seguimiento. | Propietario | Media | Permite cambiar estado y fecha de actualización; conserva nota/fecha de seguimiento consultable en historial. |

### Resumen, reportes y cuenta

| ID | Nombre y descripción | Actor | Prioridad | Criterios de aceptación |
|---|---|---|---|---|
| RF-017 | Consultar dashboard y sus indicadores. | Propietario | Alta | Muestra conteo de inmuebles, ocupación, ingresos del período, saldo por cobrar, pagos vencidos/pendientes y contratos que vencen en 60 días; cada cifra usa las definiciones de RN y enlaza a la lista pertinente. |
| RF-018 | Consultar tendencias de ingreso y ocupación. | Propietario | Media | Gráfico mensual para el rango mostrado y ocupación por estado se derivan de datos persistidos, sin cifras pregrabadas. |
| RF-019 | Consultar reportes de ingresos, saldos y ocupación. | Propietario | Alta | Permite elegir período; presenta previsto, cobrado, pendiente/vencido y ocupación con vínculos a registros; los totales coinciden con los listados filtrados. |
| RF-020 | Consultar/editar perfil personal. | Propietario | Media | Muestra nombre, correo, teléfono y rol descriptivo; guarda cambios con validación y correo único según política de cuentas. |
| RF-021 | Consultar/editar preferencias. | Propietario | Media | Muestra y guarda idioma, moneda y avisos de vencimiento dentro de valores soportados. |
| RF-022 | Cambiar contraseña. | Propietario | Alta | Exige contraseña actual y confirmación coincidente; aplica política de seguridad, almacena BCrypt y no revela el hash. |

### Requerimientos derivados del análisis de pantallas

El PDF incluye escritorio y móvil para panel y listados; listados de inmuebles, inquilinos, contratos, pagos y mantenimiento; reportes y mi cuenta; fichas de inmueble, inquilino, contrato y mantenimiento; formularios de alta/edición; filtros, búsqueda, selección de período, avisos y diálogo de cuenta. Los formularios muestran campos precargados y advierten que son simulados y no se guardan. Por ello los campos anteriores son evidencia de interfaz; obligatoriedad exacta, reglas de persistencia, canales de notificación y comportamiento real requieren definición. Todas las pantallas privadas deben adaptarse a móvil sin perder acciones ni datos esenciales.

## 4. Requerimientos no funcionales

- **RNF-001 Seguridad:** HTTPS en despliegues, Spring Security, JWT firmado y validado, contraseñas BCrypt; no registrar contraseñas, tokens ni secretos.
- **RNF-002 Aislamiento:** toda lectura y escritura de datos de negocio se limita al propietario autenticado; autorización en backend, no solo en React.
- **RNF-003 Protección de datos:** recolectar solo datos necesarios; evitar exponer correo/teléfono en errores o logs; definir retención, respaldo y atención de solicitudes de cuenta antes de producción.
- **RNF-004 Rendimiento:** objetivo inicial de respuesta API p95 ≤ 1 s para lecturas paginadas y p95 ≤ 2 s para agregados de cartera bajo carga académica acordada; revisar con datos representativos.
- **RNF-005 Mantenibilidad:** monolito modular, capas con responsabilidades claras, DTOs de API, validación en servidor y migraciones versionadas.
- **RNF-006 Escalabilidad razonable:** despliegue de una aplicación Spring Boot y PostgreSQL; paginación e índices antes de considerar particionamiento u otra arquitectura.
- **RNF-007 Disponibilidad:** definir objetivo de disponibilidad y recuperación para el entorno final; disponer de copia de seguridad comprobable. No se fija SLA empresarial en el alcance académico.
- **RNF-008 Usabilidad:** idioma español inicial; formularios con etiquetas, errores junto al campo, estados legibles sin depender solo del color, navegación por teclado y diseño adaptable.
- **RNF-009 Validación:** validar formato y reglas en API; normalizar espacios/correos; devolver errores previsibles y no aceptar montos no finitos o fechas incoherentes.
- **RNF-010 Fechas y moneda:** persistir instantes en UTC y fechas civiles como `DATE`; usar `NUMERIC`, moneda explícita y formato/localización por preferencia.

## 5. Flujos principales de usuario

### Inicio de sesión

1. El propietario abre acceso e ingresa correo y contraseña.
2. Cliente valida formato básico y envía por HTTPS.
3. API busca cuenta habilitada y compara BCrypt.
4. Si es correcto, emite JWT y el cliente entra al panel; si no, muestra error genérico.
5. Errores: campos vacíos/formato inválido, credenciales incorrectas, cuenta inactiva o API no disponible. No revelar existencia del correo.

### Recuperación de contraseña

1. Desde acceso elige «¿Olvidaste tu contraseña?» e introduce correo.
2. API valida formato y siempre responde con confirmación no reveladora.
3. Para cuenta existente genera token aleatorio de un solo uso y vencimiento, almacena solo hash y envía enlace cuando el canal de correo esté implementado.
4. El enlace permite establecer contraseña nueva y confirmarla; al éxito el token se consume.
5. Errores: enlace vencido/usado/inválido, contraseña débil, confirmación diferente. La pantalla de confirmación del prototipo avisa que en demo no se envía correo; producción exige proveedor y URL, ambos pendientes de infraestructura.

### Registrar inmueble

1. Desde Inmuebles selecciona «Nuevo inmueble».
2. Completa nombre, tipo, dirección; superficie, renta y estado según campos del prototipo.
3. API valida datos, moneda, valores positivos y estado disponible/ocupado según decisión de ocupación; asocia propietario desde JWT.
4. Guarda y muestra ficha/listado actualizado.
5. Errores: campos inválidos, renta ausente cuando aplique, estado ocupado sin contrato válido, duplicado potencial. El último criterio de duplicidad debe confirmarse.

### Registrar inquilino

1. Selecciona «Nuevo inquilino» y aporta nombre, correo y teléfono; puede elegir «Sin asignar» o inmueble.
2. API valida correo/teléfono y propiedad del inmueble.
3. Guarda contacto y muestra perfil.
4. La asignación de inmueble no sustituye el alta de contrato; errores por formato, correo duplicado si se adopta unicidad, o inmueble ajeno/no disponible.

### Crear contrato

1. Selecciona inmueble e inquilino, fechas, renta, fianza y estado inicial (el prototipo ofrece Borrador).
2. API verifica titularidad de ambas referencias, inicio ≤ fin, importes válidos y ausencia de solapamiento con contratos que bloqueen ocupación.
3. Persiste y muestra detalle. Los estados/efecto del borrador deben configurarse de acuerdo con RN-contratos.
4. Errores: referencia inválida/ajena, fechas incoherentes, solapamiento, monto inválido o inmueble no disponible.

### Registrar pago

1. Selecciona la obligación del contrato y completa concepto, importe, fecha de cobro, método y estado mostrado.
2. API verifica que la obligación pertenece al propietario y no está pagada; monto positivo y fecha de cobro coherente con estado.
3. Si se registra como pagado, guarda cobro e historial; recalcula saldos.
4. Errores: pago duplicado, asociación ajena, fecha/importe inválido, estado pagado sin fecha o datos de pago inconsistentes. La división de una obligación en varios pagos es decisión pendiente.

### Registrar mantenimiento

1. Selecciona inmueble, título, fecha, descripción, prioridad y estado inicial.
2. API valida que el inmueble pertenece al usuario y que campos requeridos cumplen límites.
3. Guarda solicitud y la muestra en ficha de inmueble/listado.
4. Errores: inmueble ajeno/inexistente, título/descripcion vacíos o prioridad/estado no permitidos.

### Consultar reportes

1. Abre Reportes y selecciona mes/período.
2. API calcula obligaciones de contratos propias y pagos registrados dentro del período; calcula ocupación con contratos efectivos.
3. Presenta previsto, cobrado, saldos por estado y porcentaje de inmuebles ocupados; cada vínculo abre una lista con iguales filtros.
4. Errores: rango inválido, período futuro según política pendiente, ausencia de datos (mostrar ceros/estado vacío), o fallo de consulta.

## 6. Reglas de acceso

El propietario solo consulta y modifica su cuenta, inmuebles, inquilinos, contratos, obligaciones/pagos, mantenimiento y preferencias. El propietario_id se deriva del principal JWT; no se acepta como autoridad un ownerId enviado por el navegador. Toda consulta por ID comprueba pertenencia antes de leer o alterar. En relaciones, inmueble, inquilino y contrato deben pertenecer al mismo propietario. Para recursos ajenos se devuelve respuesta no reveladora (404 recomendado) y se registra el evento sin datos sensibles. Un inquilino listado en la aplicación no obtiene acceso autenticado.
