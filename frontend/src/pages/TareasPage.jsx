import { useEffect, useState } from 'react';
import api from '../api/client';
import ConfirmModal from '../components/ConfirmModal';

const FORM_INICIAL = {
  titulo: '',
  descripcion: '',
  fechaEntrega: '',
  prioridad: 'MEDIA',
  materiaId: '',
  etiquetaIds: [],
};

export default function TareasPage() {
  const [tareas, setTareas] = useState([]);
  const [materias, setMaterias] = useState([]);
  const [etiquetas, setEtiquetas] = useState([]);

  // Filtros y paginación enviados al servidor
  const [pagina, setPagina] = useState(0);
  const [tamano] = useState(8);
  const [totalPaginas, setTotalPaginas] = useState(0);
  const [totalElementos, setTotalElementos] = useState(0);
  const [busqueda, setBusqueda] = useState('');
  const [filtroPrioridad, setFiltroPrioridad] = useState('');
  const [filtroCompletada, setFiltroCompletada] = useState('');
  const [filtroMateria, setFiltroMateria] = useState('');

  // Formulario crear/editar
  const [form, setForm] = useState(FORM_INICIAL);
  const [editandoId, setEditandoId] = useState(null);
  const [errorCampo, setErrorCampo] = useState('');
  const [guardando, setGuardando] = useState(false);

  // Estado general y modal
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [aviso, setAviso] = useState('');
  const [tareaAEliminar, setTareaAEliminar] = useState(null);
  const [eliminando, setEliminando] = useState(false);

  const cargarCatalogos = async () => {
    try {
      const [resMat, resEtiq] = await Promise.all([
        api.get('/materias/mias').catch(() => api.get('/materias')),
        api.get('/tareas/etiquetas').catch(() => ({ data: [] })),
      ]);
      setMaterias(Array.isArray(resMat.data) ? resMat.data : []);
      setEtiquetas(Array.isArray(resEtiq.data) ? resEtiq.data : []);
    } catch {
      // Si falla catálogo secundario, no bloquea el listado principal
    }
  };

  const cargarTareas = async () => {
    setCargando(true);
    setError('');
    try {
      const params = {
        page: pagina,
        size: tamano,
      };
      if (busqueda.trim()) params.titulo = busqueda.trim();
      if (filtroPrioridad) params.prioridad = filtroPrioridad;
      if (filtroCompletada !== '') params.completada = filtroCompletada;
      if (filtroMateria) params.materiaId = filtroMateria;

      const { data } = await api.get('/tareas', { params });
      if (data && Array.isArray(data.contenido)) {
        setTareas(data.contenido);
        setTotalPaginas(data.totalPaginas ?? 0);
        setTotalElementos(data.totalElementos ?? 0);
      } else if (Array.isArray(data)) {
        setTareas(data);
        setTotalPaginas(1);
        setTotalElementos(data.length);
      } else {
        setTareas([]);
      }
    } catch (err) {
      setError(err.mensaje || 'No se pudieron cargar las tareas.');
    } finally {
      setCargando(false);
    }
  };

  useEffect(() => {
    cargarCatalogos();
  }, []);

  useEffect(() => {
    cargarTareas();
  }, [pagina, busqueda, filtroPrioridad, filtroCompletada, filtroMateria]);

  const toggleEtiqueta = (id) => {
    setForm((prev) => {
      const existe = prev.etiquetaIds.includes(id);
      return {
        ...prev,
        etiquetaIds: existe
          ? prev.etiquetaIds.filter((item) => item !== id)
          : [...prev.etiquetaIds, id],
      };
    });
  };

  const limpiarFormulario = () => {
    setForm(FORM_INICIAL);
    setEditandoId(null);
    setErrorCampo('');
  };

  const handleGuardar = async (e) => {
    e.preventDefault();
    setAviso('');
    setError('');

    if (!form.titulo.trim() || form.titulo.trim().length < 3) {
      setErrorCampo('El título es obligatorio y debe tener al menos 3 caracteres.');
      return;
    }
    if (!form.fechaEntrega) {
      setErrorCampo('La fecha de entrega es obligatoria.');
      return;
    }

    setErrorCampo('');
    setGuardando(true);

    const payload = {
      titulo: form.titulo.trim(),
      descripcion: form.descripcion.trim(),
      fechaEntrega: form.fechaEntrega.length === 16 ? `${form.fechaEntrega}:00` : form.fechaEntrega,
      prioridad: form.prioridad,
      materiaId: form.materiaId ? Number(form.materiaId) : null,
      etiquetaIds: form.etiquetaIds,
    };

    try {
      if (editandoId) {
        await api.put(`/tareas/${editandoId}`, payload);
        setAviso('Tarea actualizada correctamente.');
      } else {
        await api.post('/tareas', payload);
        setAviso('Tarea creada correctamente.');
        setPagina(0);
      }
      limpiarFormulario();
      await cargarTareas();
    } catch (err) {
      setError(err.mensaje || 'No se pudo guardar la tarea.');
    } finally {
      setGuardando(false);
    }
  };

  const empezarEdicion = (tarea) => {
    setEditandoId(tarea.id);
    setErrorCampo('');
    setAviso('');
    setForm({
      titulo: tarea.titulo || '',
      descripcion: tarea.descripcion || '',
      fechaEntrega: tarea.fechaEntrega ? String(tarea.fechaEntrega).slice(0, 16) : '',
      prioridad: tarea.prioridad || 'MEDIA',
      materiaId: tarea.materia?.id ? String(tarea.materia.id) : '',
      etiquetaIds: Array.isArray(tarea.etiquetas) ? tarea.etiquetas.map((et) => et.id) : [],
    });
  };

  const toggleCompletada = async (tarea) => {
    setError('');
    setAviso('');
    try {
      await api.patch(`/tareas/${tarea.id}/completada`, {
        completada: !tarea.completada,
      });
      await cargarTareas();
    } catch (err) {
      setError(err.mensaje || 'No se pudo actualizar el estado de la tarea.');
    }
  };

  const confirmarEliminacion = async () => {
    if (!tareaAEliminar) return;
    setEliminando(true);
    setError('');
    setAviso('');
    try {
      await api.delete(`/tareas/${tareaAEliminar.id}`);
      setAviso('Tarea eliminada.');
      setTareaAEliminar(null);
      await cargarTareas();
    } catch (err) {
      setError(err.mensaje || 'No se pudo eliminar la tarea.');
    } finally {
      setEliminando(false);
    }
  };

  return (
    <div>
      <h1 style={{ marginTop: 0, fontSize: '1.75rem' }}>Tareas</h1>

      {aviso && <div className="alerta-exito">{aviso}</div>}
      {error && <div className="alerta-error">{error}</div>}

      {/* Formulario crear / editar */}
      <form className="tarjeta-simple" onSubmit={handleGuardar} style={{ marginBottom: '1.25rem' }} noValidate>
        <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>
          {editandoId ? 'Editar tarea' : 'Nueva tarea'}
        </h2>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '0.85rem' }}>
          <div className="campo-grupo" style={{ marginBottom: 0 }}>
            <label htmlFor="tarea-titulo">Título</label>
            <input
              id="tarea-titulo"
              type="text"
              placeholder="Ej. Entregar práctica"
              value={form.titulo}
              onChange={(e) => {
                setForm({ ...form, titulo: e.target.value });
                if (errorCampo) setErrorCampo('');
              }}
            />
            {errorCampo && <div className="error-campo">{errorCampo}</div>}
          </div>

          <div className="campo-grupo" style={{ marginBottom: 0 }}>
            <label htmlFor="tarea-fecha">Fecha de entrega</label>
            <input
              id="tarea-fecha"
              type="datetime-local"
              value={form.fechaEntrega}
              onChange={(e) => setForm({ ...form, fechaEntrega: e.target.value })}
            />
          </div>

          <div className="campo-grupo" style={{ marginBottom: 0 }}>
            <label htmlFor="tarea-prioridad">Prioridad</label>
            <select
              id="tarea-prioridad"
              value={form.prioridad}
              onChange={(e) => setForm({ ...form, prioridad: e.target.value })}
            >
              <option value="BAJA">Baja</option>
              <option value="MEDIA">Media</option>
              <option value="ALTA">Alta</option>
            </select>
          </div>

          <div className="campo-grupo" style={{ marginBottom: 0 }}>
            <label htmlFor="tarea-materia">Materia</label>
            <select
              id="tarea-materia"
              value={form.materiaId}
              onChange={(e) => setForm({ ...form, materiaId: e.target.value })}
            >
              <option value="">Sin materia</option>
              {materias.map((m) => (
                <option key={m.id} value={m.id}>
                  {m.nombre}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="campo-grupo" style={{ marginTop: '0.85rem', marginBottom: '0.85rem' }}>
          <label htmlFor="tarea-desc">Descripción (opcional)</label>
          <input
            id="tarea-desc"
            type="text"
            placeholder="Notas breves de la tarea"
            value={form.descripcion}
            onChange={(e) => setForm({ ...form, descripcion: e.target.value })}
          />
        </div>

        {etiquetas.length > 0 && (
          <div style={{ marginBottom: '0.85rem', display: 'flex', flexWrap: 'wrap', gap: '0.5rem', alignItems: 'center' }}>
            <span style={{ fontSize: '0.85rem', fontWeight: 600 }}>Etiquetas:</span>
            {etiquetas.map((et) => {
              const activa = form.etiquetaIds.includes(et.id);
              return (
                <button
                  key={et.id}
                  type="button"
                  className={activa ? 'btn-primario' : 'btn-secundario'}
                  style={{ padding: '0.3rem 0.65rem', fontSize: '0.8rem' }}
                  onClick={() => toggleEtiqueta(et.id)}
                >
                  {et.nombre}
                </button>
              );
            })}
          </div>
        )}

        <div className="acciones-fila">
          <button type="submit" className="btn-primario" disabled={guardando}>
            {guardando ? 'Guardando...' : editandoId ? 'Guardar cambios' : 'Agregar tarea'}
          </button>
          {editandoId && (
            <button type="button" className="btn-secundario" onClick={limpiarFormulario}>
              Cancelar edición
            </button>
          )}
        </div>
      </form>

      {/* Filtros enviados al servidor */}
      <div className="tarjeta-simple" style={{ marginBottom: '1.25rem' }}>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(170px, 1fr))', gap: '0.75rem' }}>
          <input
            type="text"
            placeholder="Buscar por título..."
            value={busqueda}
            onChange={(e) => {
              setBusqueda(e.target.value);
              setPagina(0);
            }}
          />

          <select
            value={filtroMateria}
            onChange={(e) => {
              setFiltroMateria(e.target.value);
              setPagina(0);
            }}
          >
            <option value="">Todas las materias</option>
            {materias.map((m) => (
              <option key={m.id} value={m.id}>
                {m.nombre}
              </option>
            ))}
          </select>

          <select
            value={filtroPrioridad}
            onChange={(e) => {
              setFiltroPrioridad(e.target.value);
              setPagina(0);
            }}
          >
            <option value="">Todas las prioridades</option>
            <option value="ALTA">Alta</option>
            <option value="MEDIA">Media</option>
            <option value="BAJA">Baja</option>
          </select>

          <select
            value={filtroCompletada}
            onChange={(e) => {
              setFiltroCompletada(e.target.value);
              setPagina(0);
            }}
          >
            <option value="">Todas (estado)</option>
            <option value="false">Pendientes</option>
            <option value="true">Completadas</option>
          </select>
        </div>
      </div>

      {/* Listado paginado desde el servidor */}
      {cargando ? (
        <div className="estado-carga">Cargando tareas...</div>
      ) : tareas.length === 0 ? (
        <div className="tarjeta-simple" style={{ color: 'var(--texto-muted)' }}>
          No hay tareas que coincidan con el filtro actual.
        </div>
      ) : (
        <div style={{ display: 'grid', gap: '0.75rem' }}>
          {tareas.map((tarea) => (
            <div
              key={tarea.id}
              className="tarjeta-simple"
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                flexWrap: 'wrap',
                gap: '0.75rem',
              }}
            >
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                  <input
                    type="checkbox"
                    checked={Boolean(tarea.completada)}
                    onChange={() => toggleCompletada(tarea)}
                  />
                  <strong
                    style={{
                      textDecoration: tarea.completada ? 'line-through' : 'none',
                      color: tarea.completada ? 'var(--texto-muted)' : 'var(--texto)',
                    }}
                  >
                    {tarea.titulo}
                  </strong>
                  <span style={{ fontSize: '0.78rem', padding: '0.15rem 0.5rem', borderRadius: 6, background: 'var(--bg-suave)' }}>
                    {tarea.prioridad}
                  </span>
                  {tarea.materia && (
                    <span style={{ fontSize: '0.78rem', color: 'var(--texto-muted)' }}>
                      • {tarea.materia.nombre}
                    </span>
                  )}
                  {tarea.vencida && !tarea.completada && (
                    <span style={{ fontSize: '0.78rem', color: 'var(--error)', fontWeight: 600 }}>
                      • Vencida
                    </span>
                  )}
                </div>
                {tarea.descripcion && (
                  <div style={{ fontSize: '0.88rem', color: 'var(--texto-muted)', marginTop: '0.25rem' }}>
                    {tarea.descripcion}
                  </div>
                )}
              </div>

              <div className="acciones-fila">
                <button type="button" className="btn-secundario" onClick={() => empezarEdicion(tarea)}>
                  Editar
                </button>
                <button
                  type="button"
                  className="btn-secundario"
                  style={{ color: 'var(--error)' }}
                  onClick={() => setTareaAEliminar(tarea)}
                >
                  Eliminar
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Paginador servidor */}
      {totalPaginas > 0 && (
        <div
          style={{
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            flexWrap: 'wrap',
            gap: '0.75rem',
            marginTop: '1.25rem',
          }}
        >
          <span style={{ fontSize: '0.85rem', color: 'var(--texto-muted)' }}>
            Total: {totalElementos} tareas • Página {pagina + 1} de {Math.max(totalPaginas, 1)}
          </span>
          <div className="acciones-fila">
            <button
              type="button"
              className="btn-secundario"
              disabled={pagina <= 0}
              onClick={() => setPagina((p) => Math.max(0, p - 1))}
            >
              Anterior
            </button>
            <button
              type="button"
              className="btn-secundario"
              disabled={pagina + 1 >= totalPaginas}
              onClick={() => setPagina((p) => p + 1)}
            >
              Siguiente
            </button>
          </div>
        </div>
      )}

      <ConfirmModal
        abierto={Boolean(tareaAEliminar)}
        titulo="Eliminar tarea"
        mensaje={`¿Seguro que deseas eliminar "${tareaAEliminar?.titulo}"?`}
        textoConfirmar="Eliminar"
        onConfirmar={confirmarEliminacion}
        onCancelar={() => setTareaAEliminar(null)}
        cargando={eliminando}
      />
    </div>
  );
}