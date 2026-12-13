const fields = [
  { name: 'name', label: 'Nombre del inmueble', placeholder: 'Ej. Apartamento Miraflores', required: true, maxLength: 150 },
  { name: 'addressLine', label: 'Dirección', placeholder: 'Calle, número, piso', required: true, maxLength: 250, full: true },
  { name: 'postalCode', label: 'Código postal', placeholder: '15074', maxLength: 20 },
  { name: 'city', label: 'Ciudad', placeholder: 'Lima', maxLength: 100 },
  { name: 'region', label: 'Región', placeholder: 'Lima', maxLength: 100 },
  { name: 'areaM2', label: 'Superficie (m²)', placeholder: '85', type: 'number', min: '0.01', step: '0.01' },
  { name: 'bedrooms', label: 'Dormitorios', placeholder: '2', type: 'number', min: '1', step: '1' },
  { name: 'bathrooms', label: 'Baños', placeholder: '1', type: 'number', min: '1', step: '1' },
]

export default function PropertyForm({ values, onChange, propertyTypes = [], statuses = [], loadingTypes = false }) {
  return <div className="form-grid">
    <label>Tipo de inmueble<select name="typeId" required value={values.typeId} onChange={onChange} disabled={loadingTypes || !propertyTypes.length}><option value="">{loadingTypes ? 'Cargando tipos…' : propertyTypes.length ? 'Selecciona un tipo' : 'No hay tipos disponibles'}</option>{propertyTypes.map(type => <option key={type.id} value={type.id}>{type.description}</option>)}</select></label>
    {fields.map(field => <label className={field.full ? 'full-field' : ''} key={field.name}>{field.label}<input name={field.name} required={field.required} pattern={field.pattern} type={field.type || 'text'} min={field.min} step={field.step} maxLength={field.maxLength} placeholder={field.placeholder} value={values[field.name]} onChange={onChange} />{field.hint && <small>{field.hint}</small>}</label>)}
    <label>Estado<select name="status" required value={values.status} onChange={onChange} disabled={loadingTypes || !statuses.length}><option value="">{loadingTypes ? 'Cargando estados…' : 'Selecciona un estado'}</option>{statuses.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}</select></label>
  </div>
}
