function HouseMark() {
  return <svg viewBox="0 0 24 24" aria-hidden="true"><path d="m3 10 9-7 9 7v10a1 1 0 0 1-1 1h-6v-7h-4v7H4a1 1 0 0 1-1-1z" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinejoin="round" /></svg>
}

function FloorPlan() {
  return <svg className="floor-plan" viewBox="0 0 560 270" role="img" aria-label="Plano arquitectónico de una vivienda">
    <defs><pattern id="grid" width="18" height="18" patternUnits="userSpaceOnUse"><path d="M18 0H0V18" fill="none" stroke="#315078" strokeWidth=".7" opacity=".46" /></pattern></defs>
    <rect width="560" height="270" fill="url(#grid)" />
    <g fill="none" stroke="#8DB6E8" strokeWidth="3" strokeLinejoin="round"><path d="M118 48h302v173H118z" /><path d="M265 48v78h155M265 126v95M118 151h147" /><path d="M155 48v39m0 0h43M155 87v64m110-64h42m0 0v39" strokeWidth="1.5" /><path d="M118 151h38m0 0v40m0 0h54m0 0v30M265 178h53m0 0v43m52-95v47m0 0h50" strokeWidth="1.5" /></g>
    <g fill="#2563EB" opacity=".37"><path d="M280 61h126v54H280z"/><path d="M130 163h115v46H130z"/><path d="M330 137h28v72h-28z"/></g>
    <g fill="none" stroke="#60A5FA" strokeWidth="1.4"><path d="M118 33h302M118 27v12m302-12v12M100 48v173m-6-173h12m-12 173h12"/><path d="M236 78a29 29 0 0 1 29 29M265 151a27 27 0 0 0-27 27M156 151a25 25 0 0 1 25 25" strokeDasharray="3 3"/></g>
    <g fill="#A9C7EB" fontFamily="sans-serif" fontSize="10" letterSpacing="1"><text x="247" y="25">12.40 m</text><text x="70" y="139" transform="rotate(-90 70 139)">8.20 m</text><text x="306" y="95">DORMITORIO</text><text x="151" y="187">SALÓN</text><text x="290" y="197">COCINA</text></g>
  </svg>
}

export default function BrandPanel() {
  return <aside className="brand-panel">
    <a className="brand" href="/login" aria-label="Rentify, inicio"><span className="brand-icon"><HouseMark /></span><span>Rentify</span></a>
    <div className="brand-copy">
      <p className="eyebrow">TU CARTERA, EN UN SOLO LUGAR</p>
      <h1>Gestiona tus alquileres con claridad.</h1>
      <p className="brand-description">Inmuebles, inquilinos, cobros y mantenimiento reunidos en un mismo espacio de trabajo.</p>
      <div className="plan-card"><div className="plan-caption"><span>VISTA DE PLANO</span><span className="plan-dot">● <i>ACTIVO</i></span></div><FloorPlan /></div>
    </div>
    <footer className="brand-footer">PROTOTIPO ACADÉMICO <span>·</span> Madrid, España</footer>
  </aside>
}
