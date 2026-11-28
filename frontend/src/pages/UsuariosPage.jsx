import { useCallback, useEffect, useState } from 'react';
import api from '../api/client';
import ConfirmModal from '../components/ConfirmModal';
import { useAuth } from '../context/AuthContext';
import { validarContrasena, validarCorreo, validarTelefono } from '../utils/validaciones';

const ROLES = ['ADMIN', 'DOCENTE', 'ESTUDIANTE'];
const FORM_INICIAL = { nombreCompleto: '', correo: '', contrasena: '', telefono: '', rol: 'ESTUDIANTE', activo: true };

// ADMIN: alta, edicion, activar/desactivar y eliminar. DOCENTE: solo consulta
// (el servidor ya le devuelve unicamente estudiantes).
export default function UsuariosPage() {
  const { usuario } = useAuth();
  const esAdmin = usuario?.rol === 'ADMIN';

  const [usuarios, setUsuarios] = useState([]);
  const [pagina, setPagina] = useState(0);
  const [totalPaginas, setTotalPaginas] = useState(0);
  const [totalElementos, setTotalElementos] = useState(0);
  const [busqueda, setBusqueda] = useState('');
  const [filtroRol, setFiltroRol] = useState('');
  const [filtroActivo, setFiltroActivo] = useState('');
  const [cargando, setCargando] = useState(true);
  const [error, setError] = useState('');
  const [aviso, setAviso] = useState('');

  // Modal de alta / edicion
  const [modalAbierto, setModalAbierto] = useState(false);
  const [editandoId, setEditandoId] = useState(null);
  const [form, setForm] = useState(FORM_INICIAL);
  const [errores, setErrores] = useState({});
  const [errorModal, setErrorModal] = useState('');
  const [guardando, setGuardando] = useState(false);

  const [aEliminar, setAEliminar] = useState(null);
  const [eliminando, setEliminando] = useState(false);

  const cargar = useCallback(async () => {
    setCargando(true);
    setError('');
    try {
      const params = { page: pagina, size: 8 };
      if (busqueda.trim()) params.q = busqueda.trim();
      if (filtroRol) params.rol = filtroRol;
      if (filtroActivo) params.activo = filtroActivo;
      const { data } = await api.get('/usuarios', { params });
      setUsuarios(data.contenido);
      setTotalPaginas(data.totalPaginas);
      setTotalElementos(data.totalElementos);
    } catch (err) {
      setError(err.mensaje);
    } finally {
      setCargando(false);
    }
  }, [pagina, busqueda, filtroRol, filtroActivo]);

  useEffect(() => {
    const espera = setTimeout(cargar, 300);
    return () => clearTimeout(espera);
  }, [cargar]);

  const abrirNuevo = () => {
    setEditandoId(null);
    setForm(FORM_INICIAL);
    setErrores({});
    setErrorModal('');
    setModalAbierto(true);
  };

  const abrirEdicion = (u) => {
    setEditandoId(u.id);
    setForm({ nombreCompleto: u.nombreCompleto, correo: u.correo, contrasena: '', telefono: u.telefono || '', rol: u.rol, activo: u.activo });
    setErrores({});
    setErrorModal('');
    setModalAbierto(true);
  };

  const validar = (campo, valor) => {
    switch (campo) {
      case 'nombreCompleto':
        return valor.trim().length < 3 ? 'El nombre debe tener al menos 3 caracteres.' : '';
      case 'correo':
        return editandoId ? '' : validarCorreo(valor);
      case 'contrasena':
        // Al editar es opcional: vacia = no se cambia.
        return editandoId && !valor ? '' : validarContrasena(valor);
      case 'telefono':
        return validarTelefono(valor);
      default:
        return '';
    }
  };

  const cambiar = (campo, valor) => {
    setForm((f) => ({ ...f, [campo]: valor }));
    setErrores((e) => ({ ...e, [campo]: validar(campo, valor) }));
  };

  const guardar = async (e) => {
    e.preventDefault();
    setErrorModal('');
    const nuevos = {};
    ['nombreCompleto', 'correo', 'contrasena', 'telefono'].forEach((c) => {
      const msg = validar(c, form[c]);
      if (msg) nuevos[c] = msg;
    });
    setErrores(nuevos);
    if (Object.keys(nuevos).length) return;

    setGuardando(true);
    try {
      if (editandoId) {
        await api.put(`/usuarios/${editandoId}`, {
          nombreCompleto: form.nombreCompleto.trim(),
          telefono: form.telefono.trim(),
          rol: form.rol,
          activo: form.activo,
          contrasenaNueva: form.contrasena || null,
        });
        setAviso('Usuario actualizado.');
      } else {
        await api.post('/usuarios', {
          nombreCompleto: form.nombreCompleto.trim(),
          correo: form.correo.trim(),
          contrasena: form.contrasena,
          telefono: form.telefono.trim(),
          rol: form.rol,
        });
        setAviso('Usuario creado.');
      }
      setModalAbierto(false);
      cargar();
    } catch (err) {
      // Errores de Bean Validation o de reglas (422) debajo de su campo.
      const porCampo = {};
      (err.detalles || []).forEach((d) => {
        porCampo[d.campo === 'contrasenaNueva' ? 'contrasena' : d.campo] = d.mensaje;
      });
      setErrores(porCampo);
      setErrorModal(err.mensaje);
    } finally {
      setGuardando(false);
    }
  };

  const confirmarEliminar = async () => {
    setEliminando(true);
    try {
      await api.delete(`/usuarios/${aEliminar.id}`);
      setAviso('Usuario eliminado.');
      setAEliminar(null);
      cargar();
    } catch (err) {
      setError(err.mensaje);
      setAEliminar(null);
    } finally {
      setEliminando(false);
    }
  };

  const filtro = (setter) => (e) => {
    setter(e.target.value);
    setPagina(0);
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
        <h1 style={{ marginTop: 0, fontSize: '1.75rem' }}>{esAdmin ? 'Usuarios' : 'Estudiantes'}</h1>
        {esAdmin && (
          <button type="button" className="btn-primario" onClick={abrirNuevo}>
            + Nuevo usuario
          </button>
        )}
      </div>

      {aviso && <div className="alerta-exito">{aviso}</div>}
      {error && <div className="alerta-error">{error}</div>}

      {/* Filtros enviados al servidor */}
      <div className="tarjeta-simple" style={{ marginBottom: '1.25rem' }}>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(170px, 1fr))', gap: '0.75rem' }}>
          <input type="text" placeholder="Buscar por nombre o correo..." value={busqueda} onChange={filtro(setBusqueda)} />
          {esAdmin && (
            <select value={filtroRol} onChange={filtro(setFiltroRol)}>
              <option value="">Todos los roles</option>
              {ROLES.map((r) => (
                <option key={r} value={r}>{r}</option>
              ))}
            </select>
          )}
          <select value={filtroActivo} onChange={filtro(setFiltroActivo)}>
            <option value="">Activos e inactivos</option>
            <option value="true">Solo activos</option>
            <option value="false">Solo inactivos</option>
          </select>
        </div>
      </div>

      {cargando ? (
        <div className="estado-carga">Cargando usuarios...</div>
      ) : usuarios.length === 0 ? (
        <div className="tarjeta-simple" style={{ color: 'var(--texto-muted)' }}>No hay usuarios que coincidan con el filtro.</div>
      ) : (
        <div style={{ display: 'grid', gap: '0.75rem' }}>
          {usuarios.map((u) => (
            <div key={u.id} className="tarjeta-simple" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', flexWrap: 'wrap' }}>
                  <strong>{u.nombreCompleto}</strong>
                  <span style={{ fontSize: '0.78rem', padding: '0.15rem 0.5rem', borderRadius: 6, background: 'var(--bg-suave)' }}>{u.rol}</span>
                  {!u.activo && <span style={{ fontSize: '0.78rem', color: 'var(--error)', fontWeight: 600 }}>• Inactivo</span>}
                </div>
                <div style={{ fontSize: '0.85rem', color: 'var(--texto-muted)', marginTop: '0.25rem' }}>
                  {u.correo} • {u.telefono}
                </div>
              </div>
              {esAdmin && (
                <div className="acciones-fila">
                  <button type="button" className="btn-secundario" onClick={() => abrirEdicion(u)}>Editar</button>
                  {u.id !== usuario?.id && (
                    <button type="button" className="btn-secundario" style={{ color: 'var(--error)' }} onClick={() => setAEliminar(u)}>
                      Eliminar
                    </button>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {totalPaginas > 0 && (
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem', marginTop: '1.25rem' }}>
          <span style={{ fontSize: '0.85rem', color: 'var(--texto-muted)' }}>
            Total: {totalElementos} usuarios • Página {pagina + 1} de {totalPaginas}
          </span>
          <div className="acciones-fila">
            <button type="button" className="btn-secundario" disabled={pagina <= 0} onClick={() => setPagina((p) => p - 1)}>Anterior</button>
            <button type="button" className="btn-secundario" disabled={pagina + 1 >= totalPaginas} onClick={() => setPagina((p) => p + 1)}>Siguiente</button>
          </div>
        </div>
      )}

      {modalAbierto && (
        <div className="modal-fondo" role="dialog" aria-modal="true">
          <form className="modal-caja" onSubmit={guardar} noValidate style={{ maxHeight: '90vh', overflowY: 'auto' }}>
            <h3 style={{ marginTop: 0 }}>{editandoId ? 'Editar usuario' : 'Nuevo usuario'}</h3>
            {errorModal && <div className="alerta-error">{errorModal}</div>}

            <div className="campo-grupo">
              <label htmlFor="usr-nombre">Nombre completo</label>
              <input id="usr-nombre" type="text" value={form.nombreCompleto} onChange={(e) => cambiar('nombreCompleto', e.target.value)} />
              {errores.nombreCompleto && <div className="error-campo">{errores.nombreCompleto}</div>}
            </div>

            <div className="campo-grupo">
              <label htmlFor="usr-correo">Correo</label>
              <input id="usr-correo" type="email" value={form.correo} disabled={Boolean(editandoId)} onChange={(e) => cambiar('correo', e.target.value)} />
              {errores.correo && <div className="error-campo">{errores.correo}</div>}
            </div>

            <div className="campo-grupo">
              <label htmlFor="usr-pass">{editandoId ? 'Nueva contraseña (opcional)' : 'Contraseña'}</label>
              <input id="usr-pass" type="password" value={form.contrasena} onChange={(e) => cambiar('contrasena', e.target.value)} />
              {errores.contrasena && <div className="error-campo">{errores.contrasena}</div>}
            </div>

            <div className="campo-grupo">
              <label htmlFor="usr-tel">Teléfono</label>
              <input id="usr-tel" type="tel" placeholder="+525512345678" value={form.telefono} onChange={(e) => cambiar('telefono', e.target.value)} />
              {errores.telefono && <div className="error-campo">{errores.telefono}</div>}
            </div>

            <div className="campo-grupo">
              <label htmlFor="usr-rol">Rol</label>
              <select id="usr-rol" value={form.rol} onChange={(e) => cambiar('rol', e.target.value)}>
                {ROLES.map((r) => (
                  <option key={r} value={r}>{r}</option>
                ))}
              </select>
              {errores.rol && <div className="error-campo">{errores.rol}</div>}
            </div>

            {editandoId && (
              <label style={{ display: 'flex', gap: '0.5rem', alignItems: 'center', marginBottom: '0.75rem' }}>
                <input type="checkbox" checked={form.activo} onChange={(e) => cambiar('activo', e.target.checked)} />
                Cuenta activa
              </label>
            )}
            {errores.activo && <div className="error-campo">{errores.activo}</div>}

            <div className="acciones-fila" style={{ justifyContent: 'flex-end' }}>
              <button type="button" className="btn-secundario" onClick={() => setModalAbierto(false)} disabled={guardando}>Cancelar</button>
              <button type="submit" className="btn-primario" disabled={guardando}>{guardando ? 'Guardando...' : 'Guardar'}</button>
            </div>
          </form>
        </div>
      )}

      <ConfirmModal
        abierto={Boolean(aEliminar)}
        titulo="Eliminar usuario"
        mensaje={`¿Seguro que deseas eliminar a "${aEliminar?.nombreCompleto}"? Se borrarán también sus materias y tareas.`}
        textoConfirmar="Eliminar"
        onConfirmar={confirmarEliminar}
        onCancelar={() => setAEliminar(null)}
        cargando={eliminando}
      />
    </div>
  );
}
