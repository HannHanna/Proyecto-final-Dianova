import { useEffect, useState } from 'react';
import api from '../api/client';

export default function CalendarioPage() {
  const [dias, setDias] = useState([]);
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const cargarCalendario = async () => {
      setCargando(true);
      setError('');
      try {
        const { data } = await api.get('/tareas/calendario');
        if (Array.isArray(data)) {
          setDias(data);
        } else {
          setDias([]);
        }
      } catch (err) {
        setError(err.mensaje || 'No se pudo cargar el calendario.');
      } finally {
        setCargando(false);
      }
    };

    cargarCalendario();
  }, []);

  if (cargando) {
    return <div className="estado-carga">Cargando calendario...</div>;
  }

  if (error) {
    return <div className="alerta-error">{error}</div>;
  }

  return (
    <div>
      <h1 style={{ marginTop: 0, fontSize: '1.75rem' }}>Calendario de entregas</h1>

      {dias.length === 0 ? (
        <div className="tarjeta-simple" style={{ color: 'var(--texto-muted)' }}>
          No hay fechas de entrega programadas por mostrar.
        </div>
      ) : (
        <div style={{ display: 'grid', gap: '0.9rem' }}>
          {dias.map((item, idx) => (
            <div key={item.dia || idx} className="tarjeta-simple">
              <div style={{ fontWeight: 700, marginBottom: '0.5rem', color: 'var(--marron-oscuro)' }}>
                {item.dia || `Entrega #${idx + 1}`}
              </div>

              {Array.isArray(item.tareas) && item.tareas.length > 0 ? (
                <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'grid', gap: '0.45rem' }}>
                  {item.tareas.map((t) => (
                    <li
                      key={t.id}
                      style={{
                        backgroundColor: 'var(--bg-crema)',
                        padding: '0.55rem 0.75rem',
                        borderRadius: 8,
                        display: 'flex',
                        justifyContent: 'space-between',
                        gap: '0.5rem',
                      }}
                    >
                      <span>{t.titulo}</span>
                      <span style={{ fontSize: '0.8rem', color: 'var(--texto-muted)' }}>
                        {t.materia?.nombre || t.prioridad}
                      </span>
                    </li>
                  ))}
                </ul>
              ) : (
                <div style={{ fontSize: '0.88rem', color: 'var(--texto-muted)' }}>
                  {item.titulo || 'Sin tareas en esta fecha'}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
}