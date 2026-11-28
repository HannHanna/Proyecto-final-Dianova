import { useState } from 'react';
import api from '../api/client';
import { useAuth } from '../context/AuthContext';
import { validarContrasena, validarContrasenaReglas, validarTelefono } from '../utils/validaciones';

// Errores del servidor ({campo, mensaje}) convertidos a un objeto por campo.
const porCampo = (detalles) =>
  (detalles || []).reduce((acc, d) => ({ ...acc, [d.campo]: d.mensaje }), {});

export default function PerfilPage() {
  const { usuario, setUsuario, guardarSesion } = useAuth();

  const [datos, setDatos] = useState({
    nombreCompleto: usuario?.nombreCompleto || '',
    telefono: usuario?.telefono || '',
    avatarUrl: usuario?.avatarUrl || '',
  });
  const [erroresDatos, setErroresDatos] = useState({});
  const [avisoDatos, setAvisoDatos] = useState('');
  const [guardandoDatos, setGuardandoDatos] = useState(false);

  const [pass, setPass] = useState({ contrasenaActual: '', contrasenaNueva: '', confirmacion: '' });
  const [erroresPass, setErroresPass] = useState({});
  const [avisoPass, setAvisoPass] = useState('');
  const [guardandoPass, setGuardandoPass] = useState(false);

  const reglas = validarContrasenaReglas(pass.contrasenaNueva);

  const validarDatos = (campo, valor) => {
    if (campo === 'nombreCompleto') return valor.trim().length < 3 ? 'El nombre debe tener al menos 3 caracteres.' : '';
    if (campo === 'telefono') return validarTelefono(valor);
    if (campo === 'avatarUrl') return valor && !/^https?:\/\/\S+$/.test(valor) ? 'Debe ser una URL que empiece con http:// o https://' : '';
    return '';
  };

  const guardarDatos = async (e) => {
    e.preventDefault();
    setAvisoDatos('');
    const errores = {};
    Object.keys(datos).forEach((c) => {
      const msg = validarDatos(c, datos[c]);
      if (msg) errores[c] = msg;
    });
    setErroresDatos(errores);
    if (Object.keys(errores).length) return;

    setGuardandoDatos(true);
    try {
      const { data } = await api.put('/perfil', {
        nombreCompleto: datos.nombreCompleto.trim(),
        telefono: datos.telefono.trim(),
        avatarUrl: datos.avatarUrl.trim(),
      });
      setUsuario(data);
      localStorage.setItem('dianova_usuario', JSON.stringify(data));
      setAvisoDatos('Perfil actualizado.');
    } catch (err) {
      setErroresDatos({ ...porCampo(err.detalles), general: err.mensaje });
    } finally {
      setGuardandoDatos(false);
    }
  };

  const cambiarContrasena = async (e) => {
    e.preventDefault();
    setAvisoPass('');
    const errores = {};
    if (!pass.contrasenaActual) errores.contrasenaActual = 'Escribe tu contraseña actual.';
    const eNueva = validarContrasena(pass.contrasenaNueva);
    if (eNueva) errores.contrasenaNueva = eNueva;
    if (pass.confirmacion !== pass.contrasenaNueva) errores.confirmacion = 'Las contraseñas no coinciden.';
    setErroresPass(errores);
    if (Object.keys(errores).length) return;

    setGuardandoPass(true);
    try {
      // El servidor revoca los tokens anteriores y responde con uno nuevo.
      const { data } = await api.put('/perfil/contrasena', pass);
      guardarSesion(data.token, data.usuario);
      setPass({ contrasenaActual: '', contrasenaNueva: '', confirmacion: '' });
      setAvisoPass('Contraseña actualizada. Las demás sesiones abiertas se cerraron.');
    } catch (err) {
      const errs = porCampo(err.detalles);
      if (errs.confirmacionCoincide) errs.confirmacion = errs.confirmacionCoincide;
      setErroresPass({ ...errs, general: err.mensaje });
    } finally {
      setGuardandoPass(false);
    }
  };

  const campoDatos = (campo, etiqueta, props = {}) => (
    <div className="campo-grupo">
      <label htmlFor={`perfil-${campo}`}>{etiqueta}</label>
      <input
        id={`perfil-${campo}`}
        value={datos[campo]}
        onChange={(e) => {
          setDatos({ ...datos, [campo]: e.target.value });
          setErroresDatos({ ...erroresDatos, [campo]: validarDatos(campo, e.target.value) });
        }}
        {...props}
      />
      {erroresDatos[campo] && <div className="error-campo">{erroresDatos[campo]}</div>}
    </div>
  );

  const campoPass = (campo, etiqueta) => (
    <div className="campo-grupo">
      <label htmlFor={`perfil-${campo}`}>{etiqueta}</label>
      <input
        id={`perfil-${campo}`}
        type="password"
        placeholder="••••••••"
        value={pass[campo]}
        onChange={(e) => setPass({ ...pass, [campo]: e.target.value })}
      />
      {erroresPass[campo] && <div className="error-campo">{erroresPass[campo]}</div>}
    </div>
  );

  return (
    <div>
      <h1 style={{ marginTop: 0, fontSize: '1.75rem' }}>Mi perfil</h1>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '1.25rem' }}>
        <form className="tarjeta-simple" onSubmit={guardarDatos} noValidate>
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>Mis datos</h2>
          {avisoDatos && <div className="alerta-exito">{avisoDatos}</div>}
          {erroresDatos.general && <div className="alerta-error">{erroresDatos.general}</div>}

          <div className="campo-grupo">
            <label>Correo</label>
            <input value={usuario?.correo || ''} disabled />
          </div>
          {campoDatos('nombreCompleto', 'Nombre completo', { type: 'text' })}
          {campoDatos('telefono', 'Teléfono (para recuperar tu contraseña por SMS)', { type: 'tel', placeholder: '+525512345678' })}
          {campoDatos('avatarUrl', 'URL de tu foto (opcional)', { type: 'url', placeholder: 'https://...' })}

          <button type="submit" className="btn-primario" disabled={guardandoDatos}>
            {guardandoDatos ? 'Guardando...' : 'Guardar datos'}
          </button>
        </form>

        <form className="tarjeta-simple" onSubmit={cambiarContrasena} noValidate>
          <h2 style={{ marginTop: 0, fontSize: '1.1rem' }}>Cambiar contraseña</h2>
          {avisoPass && <div className="alerta-exito">{avisoPass}</div>}
          {erroresPass.general && <div className="alerta-error">{erroresPass.general}</div>}

          {campoPass('contrasenaActual', 'Contraseña actual')}
          {campoPass('contrasenaNueva', 'Contraseña nueva')}
          <div className="reglas-pass" style={{ marginTop: '-0.5rem', marginBottom: '0.75rem' }}>
            <span className={reglas.longitud ? 'regla-ok' : 'regla-pendiente'}>• Al menos 8 caracteres</span>
            <span className={reglas.mayuscula ? 'regla-ok' : 'regla-pendiente'}>• Una letra mayúscula</span>
            <span className={reglas.numero ? 'regla-ok' : 'regla-pendiente'}>• Un número</span>
            <span className={reglas.especial ? 'regla-ok' : 'regla-pendiente'}>• Un carácter especial</span>
          </div>
          {campoPass('confirmacion', 'Confirmar contraseña nueva')}

          <button type="submit" className="btn-primario" disabled={guardandoPass}>
            {guardandoPass ? 'Guardando...' : 'Cambiar contraseña'}
          </button>
        </form>
      </div>
    </div>
  );
}
