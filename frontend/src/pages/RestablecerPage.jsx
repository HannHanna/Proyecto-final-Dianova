import { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import api from '../api/client';
import AuthMarco from '../components/AuthMarco';
import { validarContrasena, validarContrasenaReglas } from '../utils/validaciones';

// Destino del enlace que llega por SMS: /restablecer?token=...
export default function RestablecerPage() {
  const [params] = useSearchParams();
  const token = params.get('token');

  const [contrasena, setContrasena] = useState('');
  const [confirmar, setConfirmar] = useState('');
  const [errores, setErrores] = useState({});
  const [errorGeneral, setErrorGeneral] = useState(token ? '' : 'El enlace no trae el token de recuperación.');
  const [listo, setListo] = useState('');
  const [enviando, setEnviando] = useState(false);

  const reglas = validarContrasenaReglas(contrasena);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrorGeneral('');
    const ePass = validarContrasena(contrasena);
    const eConf = !confirmar ? 'Confirma tu contraseña.' : confirmar !== contrasena ? 'Las contraseñas no coinciden.' : '';
    setErrores({ contrasena: ePass, confirmar: eConf });
    if (ePass || eConf || !token) return;

    setEnviando(true);
    try {
      const { data } = await api.post('/auth/restablecer', { token, contrasena });
      setListo(data.mensaje);
    } catch (err) {
      setErrorGeneral(err.mensaje || 'No se pudo cambiar la contraseña.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <AuthMarco titulo="Crea una nueva contraseña" texto="El enlace vence en 30 minutos y solo se puede usar una vez.">
      <form className="auth-tarjeta" onSubmit={handleSubmit} noValidate>
        <h2 style={{ margin: '0 0 1.25rem', textAlign: 'center' }}>Restablecer contraseña</h2>

        {errorGeneral && <div className="alerta-error">{errorGeneral}</div>}

        {listo ? (
          <>
            <div className="alerta-exito">{listo}</div>
            <Link to="/login" className="btn-primario" style={{ display: 'block', textAlign: 'center', marginTop: '0.75rem' }}>
              Ir a iniciar sesión
            </Link>
          </>
        ) : (
          <>
            <div className="campo-grupo">
              <label htmlFor="res-pass">Nueva contraseña</label>
              <input
                id="res-pass"
                type="password"
                placeholder="••••••••"
                value={contrasena}
                onChange={(e) => setContrasena(e.target.value)}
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
              <label htmlFor="res-confirmar">Confirmar contraseña</label>
              <input
                id="res-confirmar"
                type="password"
                placeholder="••••••••"
                value={confirmar}
                onChange={(e) => setConfirmar(e.target.value)}
              />
              {errores.confirmar && <div className="error-campo">{errores.confirmar}</div>}
            </div>

            <button type="submit" className="btn-primario" style={{ width: '100%', marginTop: '0.5rem' }} disabled={enviando || !token}>
              {enviando ? 'Guardando...' : 'Guardar contraseña'}
            </button>
          </>
        )}
      </form>
    </AuthMarco>
  );
}
