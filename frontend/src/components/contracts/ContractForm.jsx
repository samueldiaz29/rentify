export default function ContractForm({ values, onChange, properties, tenants, statuses, loadingOptions, editing }) {
  return <div className="form-grid contract-form-grid">
    <label>Código de contrato<input name="reference" required maxLength="32" value={values.reference} readOnly aria-readonly="true" placeholder="Generando código…" /><small>{editing ? 'Código asignado por Rentify; no se puede modificar.' : 'Código generado por Rentify. Se guardará con el contrato.'}</small></label>
    <label>Inmueble<select name="propertyId" required value={values.propertyId} onChange={onChange} disabled={loadingOptions || !properties.length}><option value="">{loadingOptions ? 'Cargando inmuebles…' : properties.length ? 'Selecciona un inmueble' : 'No hay inmuebles disponibles'}</option>{properties.map(property => <option key={property.id} value={property.id}>{property.name} · {property.addressLine}</option>)}</select></label>
    <label>Inquilino<select name="tenantId" required value={values.tenantId} onChange={onChange} disabled={loadingOptions || !tenants.length}><option value="">{loadingOptions ? 'Cargando inquilinos…' : tenants.length ? 'Selecciona un inquilino' : 'No hay inquilinos disponibles'}</option>{tenants.map(tenant => <option key={tenant.id} value={tenant.id}>{tenant.fullName}{tenant.email ? ` · ${tenant.email}` : ''}</option>)}</select></label>
    <label>Fecha de inicio<input name="startDate" required type="date" value={values.startDate} onChange={onChange} /></label>
    <label>Fecha de vencimiento<input name="endDate" required type="date" min={values.startDate || undefined} value={values.endDate} onChange={onChange} /></label>
    <label>Renta mensual<input name="monthlyRent" required type="number" min="0.01" step="0.01" placeholder="0.00" value={values.monthlyRent} onChange={onChange} /></label>
    <label>Fianza<input name="depositAmount" required type="number" min="0" step="0.01" value={values.depositAmount} onChange={onChange} /></label>
    <label>Día de pago<input name="paymentDay" type="number" min="1" max="31" step="1" placeholder="Opcional" value={values.paymentDay} onChange={onChange} /></label>
    <label>Estado<select name="status" required value={values.status} onChange={onChange} disabled={loadingOptions || !statuses.length}><option value="">{loadingOptions ? 'Cargando estados…' : 'Selecciona un estado'}</option>{statuses.map(status => <option key={status.value} value={status.value}>{status.label}</option>)}</select></label>
    <p className="contract-form-note">Solo los contratos activos bloquean fechas que se solapan. Los borradores no reservan el inmueble.</p>
  </div>
}
