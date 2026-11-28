import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  validarContrasena,
  validarContrasenaReglas,
  validarCorreo,
  validarTelefono,
} from '../utils/validaciones';

export default function RegisterPage() {
  const { registro } = useAuth();
  const navigate = useNavigate();

  const [nombreCompleto, setNombreCompleto] = useState('');
  const [correo, setCorreo] = useState('');
  const [contrasena, setContrasena] = useState('');
  const [confirmar, setConfirmar] = useState('');
  const [telefono, setTelefono] = useState('');
  const [errores, setErrores] = useState({});
  const [errorGeneral, setErrorGeneral] = useState('');
  const [enviando, setEnviando] = useState(false);
  const [creada, setCreada] = useState(null);

  const reglas = validarContrasenaReglas(contrasena);

  const validarCampo = (campo, valor) => {
    switch (campo) {
      case 'nombreCompleto':
        if (!valor.trim()) return 'El nombre completo es obligatorio.';
        if (valor.trim().length < 3) return 'Debe tener al menos 3 caracteres.';
        return '';
      case 'correo':
        return validarCorreo(valor);
      case 'contrasena':
        return validarContrasena(valor);
      case 'confirmar':
        if (!valor) return 'Confirma tu contraseña.';
        if (valor !== contrasena) return 'Las contraseñas no coinciden.';
        return '';
      case 'telefono':
        return validarTelefono(valor);
      default:
        return '';
    }
  };

  const actualizarError = (campo, valor) => {
    const msg = validarCampo(campo, valor);
    setErrores((prev) => ({ ...prev, [campo]: msg }));
    return msg;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorGeneral('');

    const eNombre = actualizarError('nombreCompleto', nombreCompleto);
    const eCorreo = actualizarError('correo', correo);
    const ePass = actualizarError('contrasena', contrasena);
    const eConf = actualizarError('confirmar', confirmar);
    const eTel = actualizarError('telefono', telefono);

    if (eNombre || eCorreo || ePass || eConf || eTel) return;

    setEnviando(true);
    try {
      const resp = await registro({
        nombreCompleto: nombreCompleto.trim(),
        correo: correo.trim(),
        contrasena,
        telefono: telefono.trim(),
      });
      // La cuenta queda pendiente hasta abrir el enlace que llega al correo.
      setCreada(resp);
    } catch (err) {
      setErrorGeneral(err.mensaje || 'No se pudo crear la cuenta.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <div className="auth-layout" style={{ position: 'relative' }}>
      <Link to="/" className="marca" style={{ position: 'absolute', top: '1.25rem', left: '1.75rem', color: '#fff', zIndex: 2 }}>
        Dianova
      </Link>

      <section className="auth-panel-izq">
        <h1 style={{ fontSize: '2.2rem', margin: '0 0 0.75rem' }}>Tu semestre empieza con orden</h1>
        <p style={{ margin: 0, opacity: 0.9 }}>
          Crea tu cuenta en segundos para administrar tus materias y tareas.
        </p>
      </section>

      <section className="auth-panel-der">
        {creada ? (
          <div className="auth-tarjeta" style={{ textAlign: 'center' }}>
            <h2 style={{ margin: '0 0 1.25rem' }}>Revisa tu correo</h2>
            <div className="alerta-exito">{creada.mensaje}</div>
            <p style={{ fontSize: '0.9rem' }}>
              Enviamos el enlace a <strong>{correo.trim()}</strong>. Ábrelo para activar tu cuenta y después inicia sesión.
            </p>
            {creada.tokenDemo && (
              <p style={{ fontSize: '0.85rem' }}>
                Modo desarrollo:{' '}
                <Link to={`/verificar?token=${creada.tokenDemo}`} style={{ color: 'var(--guinda)', fontWeight: 600 }}>
                  abrir el enlace del correo
                </Link>
              </p>
            )}
            <button type="button" className="btn-secundario" onClick={() => navigate('/login')}>
              Ir a iniciar sesión
            </button>
          </div>
        ) : (
        <form className="auth-tarjeta" onSubmit={handleSubmit} noValidate>
          <h2 style={{ margin: '0 0 1.25rem', textAlign: 'center' }}>Crea tu cuenta</h2>

          {errorGeneral && <div className="alerta-error">{errorGeneral}</div>}

          <div className="campo-grupo">
            <label htmlFor="reg-nombre">Nombre completo</label>
            <input
              id="reg-nombre"
              type="text"
              placeholder="Ej. Ana Gómez Gómez"
              value={nombreCompleto}
              onChange={(e) => {
                setNombreCompleto(e.target.value);
                actualizarError('nombreCompleto', e.target.value);
              }}
            />
            {errores.nombreCompleto && <div className="error-campo">{errores.nombreCompleto}</div>}
          </div>

          <div className="campo-grupo">
            <label htmlFor="reg-correo">Correo electrónico</label>
            <input
              id="reg-correo"
              type="email"
              placeholder="correo@ejemplo.com"
              value={correo}
              onChange={(e) => {
                setCorreo(e.target.value);
                actualizarError('correo', e.target.value);
              }}
            />
            {errores.correo && <div className="error-campo">{errores.correo}</div>}
          </div>

          <div className="campo-grupo">
            <label htmlFor="reg-pass">Contraseña</label>
            <input
              id="reg-pass"
              type="password"
              placeholder="••••••••"
              value={contrasena}
              onChange={(e) => {
                setContrasena(e.target.value);
                actualizarError('contrasena', e.target.value);
                if (confirmar) {
                  setErrores((prev) => ({
                    ...prev,
                    confirmar: e.target.value !== confirmar ? 'Las contraseñas no coinciden.' : '',
                  }));
                }
              }}
            />
            <div className="reglas-pass">
              <span className={reglas.longitud ? 'regla-ok' : 'regla-pendiente'}>• Al menos 8 caracteres</span>
              <span className={reglas.mayuscula ? 'regla-ok' : 'regla-pendiente'}>• Una letra mayúscula</span>
              <span className={reglas.numero ? 'regla-ok' : 'regla-pendiente'}>• Un número</span>
              <span className={reglas.especial ? 'regla-ok' : 'regla-pendiente'}>• Un carácter especial</span>
            </div>
            {errores.contrasena && <div className="error-campo">{errores.contrasena}</div>}
          </div>

          <div className="campo-grupo">
            <label htmlFor="reg-confirmar">Confirmar contraseña</label>
            <input
              id="reg-confirmar"
              type="password"
              placeholder="••••••••"
              value={confirmar}
              onChange={(e) => {
                setConfirmar(e.target.value);
                actualizarError('confirmar', e.target.value);
              }}
            />
            {errores.confirmar && <div className="error-campo">{errores.confirmar}</div>}
          </div>

          <div className="campo-grupo">
            <label htmlFor="reg-tel">Teléfono (para recuperar tu contraseña por SMS)</label>
            <input
              id="reg-tel"
              type="tel"
              placeholder="+525512345678"
              value={telefono}
              onChange={(e) => {
                setTelefono(e.target.value);
                actualizarError('telefono', e.target.value);
              }}
            />
            {errores.telefono && <div className="error-campo">{errores.telefono}</div>}
          </div>

          <button type="submit" className="btn-primario" style={{ width: '100%', marginTop: '0.5rem' }} disabled={enviando}>
            {enviando ? 'Creando cuenta...' : 'Crear mi cuenta'}
          </button>

          <p style={{ textAlign: 'center', marginTop: '1rem', marginBottom: 0, fontSize: '0.9rem' }}>
            ¿Ya tienes cuenta? <Link to="/login" style={{ color: 'var(--guinda)', fontWeight: 600 }}>Inicia sesión</Link>
          </p>
        </form>
        )}
      </section>
    </div>
  );
}