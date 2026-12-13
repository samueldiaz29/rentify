export default function TenantForm({ values, onChange }) {
  return <div className="form-grid tenant-form-grid">
    <label>Nombre completo<input name="fullName" required maxLength="160" autoComplete="name" placeholder="Ej. Camila Torres" value={values.fullName} onChange={onChange} /></label>
    <label>Tipo de documento<select name="documentType" value={values.documentType} onChange={onChange}><option value="">Selecciona un tipo de documento</option><option value="DNI">DNI</option><option value="CARNET_EXTRANJERIA">Carné de extranjería</option><option value="CPP">Carné de Permiso Temporal de Permanencia (CPP)</option><option value="PASAPORTE">Pasaporte</option><option value="CARNET_TEMPORAL_MIGRATORIO">Carné Temporal Migratorio</option><option value="CARNET_IDENTIDAD_MRE">Carné de identidad del Ministerio de Relaciones Exteriores</option><option value="CEDULA_IDENTIDAD">Cédula de identidad</option></select></label>
    <label>Número de documento<input name="documentNumber" maxLength="30" autoComplete="off" placeholder="Ingresa el número del documento" value={values.documentNumber} onChange={onChange} /></label>
    <label>Correo electrónico<input name="email" type="email" maxLength="254" autoComplete="email" placeholder="camila@correo.com" value={values.email} onChange={onChange} /></label>
    <label>Teléfono<input name="phone" type="tel" maxLength="32" autoComplete="tel" placeholder="+51 999 999 999" value={values.phone} onChange={onChange} /></label>
    <label>Canal preferido<select name="preferredContactChannel" value={values.preferredContactChannel} onChange={onChange}><option value="">Sin preferencia</option><option value="EMAIL">Correo electrónico</option><option value="PHONE">Teléfono</option><option value="OTHER">Otro</option></select></label>
    <p className="tenant-unassigned-note">El inquilino se registrará sin inmueble ni contrato activo. Podrás relacionarlo después mediante un contrato.</p>
  </div>
}
