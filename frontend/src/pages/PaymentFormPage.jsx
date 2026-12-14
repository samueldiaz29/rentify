import { useEffect,useState } from 'react'
import { paymentService } from '../services/paymentService'
import { contractService } from '../services/contractService'
import Button from '../components/ui/Button'
import Notice from '../components/ui/Notice'

export default function PaymentFormPage({session,navigate}){
 const [contracts,setContracts]=useState([]),[error,setError]=useState(''),[saving,setSaving]=useState(false)
 const [values,setValues]=useState({contractId:'',periodStart:'',concept:'',amountDue:'',dueDate:''})
 useEffect(()=>{let active=true;contractService.list(session,{page:0,size:100}).then(d=>{if(active)setContracts(d.content||[])}).catch(e=>{if(active)setError(e.message)});return()=>{active=false}},[session])
 const change=e=>setValues(v=>({...v,[e.target.name]:e.target.value}))
 async function submit(e){e.preventDefault();setError('');setSaving(true);try{const p=await paymentService.create(session,{...values,amountDue:Number(values.amountDue),periodStart:`${values.periodStart}-01`});navigate(`/pagos/${p.id}?notice=created`)}catch(reason){setError(reason.message)}finally{setSaving(false)}}
 return <section><Button className="back-button" onClick={()=>navigate('/pagos')}>← Volver a pagos</Button><div className="detail-heading form-heading"><div><p className="eyebrow-blue">NUEVA OBLIGACIÓN</p><h1>Registrar pago</h1><p className="page-description">Crea una obligación asociada a uno de tus contratos. El cobro se registra manualmente.</p></div></div><Notice error>{error}</Notice><form className="content-card payment-form" onSubmit={submit}><div className="form-grid"><label className="full-field">Contrato<select name="contractId" required value={values.contractId} onChange={change}><option value="">Selecciona un contrato</option>{contracts.map(c=><option key={c.id} value={c.id}>{c.reference} · {c.propertyName} · {c.tenantName}</option>)}</select></label><label>Período<input type="month" name="periodStart" required value={values.periodStart} onChange={change}/></label><label>Concepto<input name="concept" required maxLength="160" value={values.concept} onChange={change} placeholder="Ej. Renta mensual"/></label><label>Importe<input name="amountDue" type="number" min="0.01" step="0.01" required value={values.amountDue} onChange={change}/></label><label>Fecha de vencimiento<input type="date" name="dueDate" required value={values.dueDate} onChange={change}/></label></div><div className="form-footer"><Button onClick={()=>navigate('/pagos')}>Cancelar</Button><Button className="primary" type="submit" disabled={saving}>{saving?'Guardando…':'Crear obligación'}</Button></div></form></section>
}
