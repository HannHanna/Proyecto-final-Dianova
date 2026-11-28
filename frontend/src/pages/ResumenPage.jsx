import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function ResumenPage() {
  const { usuario } = useAuth();
  const [resumen, setResumen] = useState(null);
  const [materias, setMaterias] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const cargarDatos = async () => {
      setCargando(true);
      setError('');
      try {
        const [resResumen, resMaterias] = await Promise.all([
          api.get('/resumen'),
          api.get('/materias/mias'),
        ]);
        setResumen(resResumen.data);
        setMaterias(Array.isArray(resMaterias.data) ? resMaterias.data : []);
      } catch (err) {
        setError(err.mensaje || 'No se pudo cargar el resumen.');
      } finally {
        setCargando(false);
      }
    };

    cargarDatos();
  }, []);

  if (cargando) {
    return <div className="estado-carga">Cargando resumen...</div>;
  }

  if (error) {
    return <div className="alerta-error">{error}</div>;
  }

  const primerNombre = (usuario?.nombreCompleto || 'Estudiante').split(' ')[0];

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', marginBottom: '1.5rem' }}>
        <h1 style={{ margin: 0, fontSize: '1.75rem' }}>¡Hola, {primerNombre}!</h1>
        <Link to="/app/tareas" className="btn-primario">
          + Ir a tareas
        </Link>
      </div>

      <div className="resumen-grid">
        <div className="tarjeta-simple">
          <div style={{ fontSize: '0.85rem', color: 'var(--texto-muted)' }}>Progreso de avance</div>
          <div style={{ fontSize: '1.8rem', fontWeight: 700, marginTop: '0.25rem' }}>
            {resumen?.porcentajeAvance ?? 0}%
          </div>
          <div style={{ fontSize: '0.82rem', color: 'var(--texto-muted)', marginTop: '0.25rem' }}>
            {resumen?.completadas ?? 0} completadas de {resumen?.totalTareas ?? 0}
          </div>
        </div>

        <div className="tarjeta-simple">
          <div style={{ fontSize: '0.85rem', color: 'var(--texto-muted)' }}>Tareas pendientes</div>
          <div style={{ fontSize: '1.8rem', fontWeight: 700, marginTop: '0.25rem' }}>
            {resumen?.pendientes ?? 0}
          </div>
          <div style={{ fontSize: '0.82rem', color: 'var(--texto-muted)', marginTop: '0.25rem' }}>
            Próximos 7 días: {resumen?.proximos7Dias ?? 0}
          </div>
        </div>

        <div className="tarjeta-simple">
          <div style={{ fontSize: '0.85rem', color: 'var(--texto-muted)' }}>Tareas vencidas</div>
          <div style={{ fontSize: '1.8rem', fontWeight: 700, marginTop: '0.25rem', color: 'var(--error)' }}>
            {resumen?.vencidas ?? 0}
          </div>
          <div style={{ fontSize: '0.82rem', color: 'var(--texto-muted)', marginTop: '0.25rem' }}>
            Materias activas: {resumen?.totalMaterias ?? materias.length}
          </div>
        </div>
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '1.25rem' }}>
        <section className="tarjeta-simple">
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>Próximas entregas</h2>
          {resumen?.proximasTareas?.length ? (
            <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'grid', gap: '0.6rem' }}>
              {resumen.proximasTareas.map((t) => (
                <li
                  key={t.id}
                  style={{
                    padding: '0.65rem 0.8rem',
                    borderRadius: 8,
                    backgroundColor: 'var(--bg-crema)',
                    display: 'flex',
                    justifyContent: 'space-between',
                    gap: '0.5rem',
                  }}
                >
                  <span>{t.titulo}</span>
                  <span style={{ fontSize: '0.8rem', color: 'var(--texto-muted)' }}>
                    {t.materia?.nombre || 'Sin materia'}
                  </span>
                </li>
              ))}
            </ul>
          ) : (
            <p style={{ color: 'var(--texto-muted)', marginBottom: 0 }}>Sin entregas próximas.</p>
          )}
        </section>

        <section className="tarjeta-simple">
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>Mis materias</h2>
          {materias.length ? (
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.5rem' }}>
              {materias.map((m) => (
                <span
                  key={m.id}
                  style={{
                    padding: '0.45rem 0.75rem',
                    borderRadius: 8,
                    backgroundColor: 'var(--bg-suave)',
                    borderLeft: `4px solid ${m.color || '#6e472b'}`,
                    fontSize: '0.9rem',
                    fontWeight: 500,
                  }}
                >
                  {m.nombre}
                </span>
              ))}
            </div>
          ) : (
            <p style={{ color: 'var(--texto-muted)', marginBottom: 0 }}>Aún no tienes materias registradas.</p>
          )}
        </section>
      </div>
    </div>
  );
}