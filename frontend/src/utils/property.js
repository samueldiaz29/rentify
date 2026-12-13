export function getPropertyAddress(property) {
  return [property.addressLine, property.city, property.region, property.postalCode]
    .filter(Boolean)
    .join(', ')
}

export function getPropertyStatusLabel(status) {
  return status === 'OCCUPIED' ? 'Ocupado' : 'Disponible'
}

export function getPropertyStatusClass(status) {
  return status === 'OCCUPIED' ? 'occupied' : 'available'
}
