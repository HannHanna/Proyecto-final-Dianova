import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { validarCorreo } from '../utils/validaciones';

export default function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();

  const [correo, setCorreo] = useState('');
  const [contrasena, setContrasena] = useState('');
  const [tocados, setTocados] = useState({});
  const [errorCorreo, setErrorCorreo] = useState('');
  const [errorPass, setErrorPass] = useState('');
  const [errorGeneral, setErrorGeneral] = useState('');
  const [enviando, setEnviando] = useState(false);

  const handleCorreoChange = (e) => {
    const val = e.target.value;
    setCorreo(val);
    if (tocados.correo) setErrorCorreo(validarCorreo(val));
  };

  const handlePassChange = (e) => {
    const val = e.target.value;
    setContrasena(val);
    if (tocados.contrasena) {
      setErrorPass(!val ? 'La contraseña es obligatoria.' : '');
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setTocados({ correo: true, contrasena: true });
    setErrorGeneral('');

    const errMail = validarCorreo(correo);
    const errPwd = !contrasena ? 'La contraseña es obligatoria.' : '';
    setErrorCorreo(errMail);
    setErrorPass(errPwd);

    if (errMail || errPwd) return;

    setEnviando(true);
    try {
      await login(correo.trim(), contrasena);
      navigate('/app/resumen', { replace: true });
    } catch (err) {
      setErrorGeneral(err.mensaje || 'No se pudo iniciar sesión.');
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
          Inicia sesión con tu correo para consultar tus materias, tareas y fechas próximas.
        </p>
      </section>

      <section className="auth-panel-der">
        <form className="auth-tarjeta" onSubmit={handleSubmit} noValidate>
          <h2 style={{ margin: '0 0 1.25rem', textAlign: 'center' }}>Inicia sesión</h2>

          {errorGeneral && <div className="alerta-error">{errorGeneral}</div>}

          <div className="campo-grupo">
            <label htmlFor="login-correo">Correo electrónico</label>
            <input
              id="login-correo"
              type="email"
              placeholder="correo@ejemplo.com"
              value={correo}
              onChange={handleCorreoChange}
              onBlur={() => {
                setTocados((p) => ({ ...p, correo: true }));
                setErrorCorreo(validarCorreo(correo));
              }}
            />
            {errorCorreo && <div className="error-campo">{errorCorreo}</div>}
          </div>

          <div className="campo-grupo">
            <label htmlFor="login-pass">Contraseña</label>
            <input
              id="login-pass"
              type="password"
              placeholder="••••••••"
              value={contrasena}
              onChange={handlePassChange}
              onBlur={() => {
                setTocados((p) => ({ ...p, contrasena: true }));
                setErrorPass(!contrasena ? 'La contraseña es obligatoria.' : '');
              }}
            />
            {errorPass && <div className="error-campo">{errorPass}</div>}
            <div style={{ textAlign: 'right', marginTop: '0.35rem', fontSize: '0.85rem' }}>
              <Link to="/recuperar" style={{ color: 'var(--guinda)' }}>¿Olvidaste tu contraseña?</Link>
            </div>
          </div>

          <button type="submit" className="btn-primario" style={{ width: '100%', marginTop: '0.5rem' }} disabled={enviando}>
            {enviando ? 'Ingresando...' : 'Iniciar sesión'}
          </button>

          <p style={{ textAlign: 'center', marginTop: '1rem', marginBottom: 0, fontSize: '0.9rem' }}>
            ¿No tienes cuenta? <Link to="/registro" style={{ color: 'var(--guinda)', fontWeight: 600 }}>Regístrate</Link>
          </p>
        </form>
      </section>
    </div>
  );
}