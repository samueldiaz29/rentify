export default function PropertyInfo({ property }) {
  const rows = [
    ['Tipo de inmueble', property.type], ['Dirección', property.addressLine],
    ['Código postal', property.postalCode], ['Ciudad', property.city], ['Región', property.region],
    ['Superficie', property.areaM2 != null ? `${property.areaM2} m²` : null], ['Dormitorios', property.bedrooms], ['Baños', property.bathrooms],
  ]
  return <article className="content-card"><h2>Información del inmueble</h2><div className="detail-rows">{rows.map(([label, value]) => <div key={label}><span>{label}</span><b>{value || '—'}</b></div>)}</div></article>
}
