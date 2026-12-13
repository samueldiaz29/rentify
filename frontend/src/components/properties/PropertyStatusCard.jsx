import { getPropertyStatusClass, getPropertyStatusLabel } from '../../utils/property'

export default function PropertyStatusCard({ status }) {
  return <article className="status-card"><p>ESTADO ACTUAL</p><span className={`status-pill ${getPropertyStatusClass(status)}`}>{getPropertyStatusLabel(status)}</span><strong>—</strong><small>Renta mensual</small></article>
}
