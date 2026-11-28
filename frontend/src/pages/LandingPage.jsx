import { Link } from 'react-router-dom';

export default function LandingPage() {
  return (
    <div>
      <header className="landing-nav">
        <Link to="/" className="marca">
          <span>Dianova</span>
        </Link>
        <div className="acciones-fila">
          <Link to="/login" className="btn-secundario">
            Iniciar sesión
          </Link>
          <Link to="/registro" className="btn-primario">
            Crear cuenta
          </Link>
        </div>
      </header>

      <main className="landing-hero">
        <section>
          <h1 className="landing-titulo">Tus tareas y materias en un solo lugar</h1>
          <p className="landing-sub">
            Organiza tu semestre sin complicaciones: revisa tus entregas, administra tus materias y consulta tu calendario.
          </p>
          <div className="acciones-fila">
            <Link to="/registro" className="btn-primario">
              Crear cuenta
            </Link>
            <Link to="/login" className="btn-secundario">
              Ya tengo cuenta
            </Link>
          </div>
        </section>

        <aside className="vista-previa-card">
          <p style={{ marginTop: 0, fontWeight: 700, color: 'var(--marron-oscuro)' }}>
            Tareas de hoy
          </p>
          <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'grid', gap: '0.65rem' }}>
            <li style={{ background: 'var(--bg-crema)', padding: '0.65rem 0.85rem', borderRadius: 8 }}>
              ✓ Reporte de laboratorio
            </li>
            <li style={{ background: 'var(--bg-crema)', padding: '0.65rem 0.85rem', borderRadius: 8 }}>
              ✓ Ejercicios de álgebra
            </li>
            <li style={{ background: 'var(--bg-crema)', padding: '0.65rem 0.85rem', borderRadius: 8 }}>
              ○ Repasar para el parcial
            </li>
          </ul>
        </aside>
      </main>
    </div>
  );
}