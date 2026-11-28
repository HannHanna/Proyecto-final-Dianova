import { useEffect, useState } from 'react';
import api from '../api/client';
import ConfirmModal from '../components/ConfirmModal';

const FORM_INICIAL = {
  nombre: '',
  profesor: '',
  color: '#6e472b',
};

export default function MateriasPage() {
  const [materias, setMaterias] = useState([]);
  const [form, setForm] = useState(FORM_INICIAL);
  const [editandoId, setEditandoId] = useState(null);
  const [errorCampo, setErrorCampo] = useState('');
  const [cargando, setCargando] = useState(true);
  const [guardando, setGuardando] = useState(false);
  const [error, setError] = useState('');
  const [aviso, setAviso] = useState('');
  const [materiaAEliminar, setMateriaAEliminar] = useState(null);
  const [eliminando, setEliminando] = useState(false);

  const cargarMaterias = async () => {
    setCargando(true);
    setError('');
    try {
      const { data } = await api.get('/materias/mias').catch(() => api.get('/materias'));
      setMaterias(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.mensaje || 'No se pudieron cargar las materias.');
    } finally {
      setCargando(false);
    }
  };

  useEffect(() => {
    cargarMaterias();
  }, []);

  const limpiar = () => {
    setForm(FORM_INICIAL);
    setEditandoId(null);
    setErrorCampo('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setAviso('');
    setError('');

    if (!form.nombre.trim() || form.nombre.trim().length < 2) {
      setErrorCampo('El nombre de la materia debe tener al menos 2 caracteres.');
      return;
    }
    if (!form.profesor.trim() || form.profesor.trim().length < 3) {
      setErrorCampo('El nombre del profesor debe tener al menos 3 caracteres.');
      return;
    }

    setErrorCampo('');
    setGuardando(true);

    const payload = {
      nombre: form.nombre.trim(),
      profesor: form.profesor.trim(),
      color: form.color,
    };

    try {
      if (editandoId) {
        await api.put(`/materias/${editandoId}`, payload);
        setAviso('Materia actualizada.');
      } else {
        await api.post('/materias', payload);
        setAviso('Materia registrada.');
      }
      limpiar();
      await cargarMaterias();
    } catch (err) {
      setError(err.mensaje || 'No se pudo guardar la materia.');
    } finally {
      setGuardando(false);
    }
  };

  const confirmarEliminar = async () => {
    if (!materiaAEliminar) return;
    setEliminando(true);
    setError('');
    try {
      await api.delete(`/materias/${materiaAEliminar.id}`);
      setAviso('Materia eliminada.');
      setMateriaAEliminar(null);
      await cargarMaterias();
    } catch (err) {
      setError(err.mensaje || 'No se pudo eliminar la materia.');
    } finally {
      setEliminando(false);
    }
  };

  return (
    <div>
      <h1 style={{ marginTop: 0, fontSize: '1.75rem' }}>Materias</h1>

      {aviso && <div className="alerta-exito">{aviso}</div>}
      {error && <div className="alerta-error">{error}</div>}

      <form className="tarjeta-simple" onSubmit={handleSubmit} style={{ marginBottom: '1.25rem' }} noValidate>
        <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>
          {editandoId ? 'Editar materia' : 'Agregar materia'}
        </h2>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '0.85rem' }}>
          <div className="campo-grupo" style={{ marginBottom: 0 }}>
            <label htmlFor="mat-nombre">Nombre</label>
            <input
              id="mat-nombre"
              type="text"
              placeholder="Ej. Álgebra"
              value={form.nombre}
              onChange={(e) => setForm({ ...form, nombre: e.target.value })}
            />
          </div>

          <div className="campo-grupo" style={{ marginBottom: 0 }}>
            <label htmlFor="mat-prof">Profesor</label>
            <input
              id="mat-prof"
              type="text"
              placeholder="Ej. Ing. Pérez"
              value={form.profesor}
              onChange={(e) => setForm({ ...form, profesor: e.target.value })}
            />
          </div>

          <div className="campo-grupo" style={{ marginBottom: 0 }}>
            <label htmlFor="mat-color">Color</label>
            <input
              id="mat-color"
              type="color"
              value={form.color}
              onChange={(e) => setForm({ ...form, color: e.target.value })}
              style={{ height: '40px', padding: '0.2rem' }}
            />
          </div>
        </div>

        {errorCampo && <div className="error-campo">{errorCampo}</div>}

        <div className="acciones-fila" style={{ marginTop: '0.85rem' }}>
          <button type="submit" className="btn-primario" disabled={guardando}>
            {guardando ? 'Guardando...' : editandoId ? 'Guardar cambios' : 'Guardar materia'}
          </button>
          {editandoId && (
            <button type="button" className="btn-secundario" onClick={limpiar}>
              Cancelar
            </button>
          )}
        </div>
      </form>

      {cargando ? (
        <div className="estado-carga">Cargando materias...</div>
      ) : materias.length === 0 ? (
        <div className="tarjeta-simple" style={{ color: 'var(--texto-muted)' }}>
          No hay materias registradas todavía.
        </div>
      ) : (
        <div className="resumen-grid">
          {materias.map((m) => (
            <div
              key={m.id}
              className="tarjeta-simple"
              style={{ borderTop: `5px solid ${m.color || '#6e472b'}` }}
            >
              <div style={{ fontWeight: 700, fontSize: '1.05rem' }}>{m.nombre}</div>
              <div style={{ fontSize: '0.88rem', color: 'var(--texto-muted)', marginTop: '0.25rem' }}>
                {m.profesor}
              </div>
              <div className="acciones-fila" style={{ marginTop: '0.9rem' }}>
                <button
                  type="button"
                  className="btn-secundario"
                  onClick={() => {
                    setEditandoId(m.id);
                    setForm({
                      nombre: m.nombre || '',
                      profesor: m.profesor || '',
                      color: m.color || '#6e472b',
                    });
                  }}
                >
                  Editar
                </button>
                <button
                  type="button"
                  className="btn-secundario"
                  style={{ color: 'var(--error)' }}
                  onClick={() => setMateriaAEliminar(m)}
                >
                  Eliminar
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      <ConfirmModal
        abierto={Boolean(materiaAEliminar)}
        titulo="Eliminar materia"
        mensaje={`¿Seguro que deseas eliminar "${materiaAEliminar?.nombre}"?`}
        textoConfirmar="Eliminar"
        onConfirmar={confirmarEliminar}
        onCancelar={() => setMateriaAEliminar(null)}
        cargando={eliminando}
      />
    </div>
  );
}