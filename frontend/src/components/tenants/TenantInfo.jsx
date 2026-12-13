import { contactChannelLabel, formatDate, getTenantStatusClass, getTenantStatusLabel } from '../../utils/tenant'

const documentLabels = {
  DNI: 'DNI', CARNET_EXTRANJERIA: 'Carné de extranjería', CPP: 'CPP', PASAPORTE: 'Pasaporte',
  CARNET_TEMPORAL_MIGRATORIO: 'Carné Temporal Migratorio', CARNET_IDENTIDAD_MRE: 'Carné de identidad MRE', CEDULA_IDENTIDAD: 'Cédula de identidad',
}

export default function TenantInfo({ tenant }) {
  const rows = [
    ['Tipo de documento', documentLabels[tenant.documentType] || tenant.documentType], ['Número de documento', tenant.documentNumber],
    ['Correo electrónico', tenant.email], ['Teléfono', tenant.phone],
    ['Canal preferido', contactChannelLabel(tenant.preferredContactChannel)],
    ['Inmueble actual', tenant.currentPropertyName || 'Sin contrato activo'],
    ['Inicio del contrato', formatDate(tenant.contractStartDate)],
  ]
  return <article className="content-card"><h2>Información del inquilino</h2><div className="tenant-detail-status"><span className={`status-pill ${getTenantStatusClass(tenant.status)}`}>{getTenantStatusLabel(tenant.status)}</span></div><div className="detail-rows">{rows.map(([label, value]) => <div key={label}><span>{label}</span><b>{value || '—'}</b></div>)}</div></article>
}
