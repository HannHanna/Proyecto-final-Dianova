import { useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api/client';
import AuthMarco from '../components/AuthMarco';
import { validarTelefono } from '../utils/validaciones';

// Contraseña olvidada: se escribe el teléfono registrado y llega un SMS con el enlace.
export default function RecuperarPage() {
  const [telefono, setTelefono] = useState('');
  const [error, setError] = useState('');
  const [aviso, setAviso] = useState(null);
  const [enviando, setEnviando] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    const err = validarTelefono(telefono);
    setError(err);
    if (err) return;

    setEnviando(true);
    try {
      const { data } = await api.post('/auth/recuperar', { telefono: telefono.trim() });
      setAviso(data);
    } catch (errApi) {
      setError(errApi.mensaje || 'No se pudo enviar el SMS.');
    } finally {
      setEnviando(false);
    }
  };

  return (
    <AuthMarco titulo="¿Olvidaste tu contraseña?" texto="Te enviaremos un SMS con un enlace para crear una nueva.">
      <form className="auth-tarjeta" onSubmit={handleSubmit} noValidate>
        <h2 style={{ margin: '0 0 1.25rem', textAlign: 'center' }}>Recuperar contraseña</h2>

        {aviso ? (
          <>
            <div className="alerta-exito">{aviso.mensaje}</div>
            {aviso.tokenDemo && (
              <p style={{ fontSize: '0.85rem' }}>
                Modo desarrollo:{' '}
                <Link to={`/restablecer?token=${aviso.tokenDemo}`} style={{ color: 'var(--guinda)', fontWeight: 600 }}>
                  abrir el enlace del SMS
                </Link>
              </p>
            )}
          </>
        ) : (
          <>
            <div className="campo-grupo">
              <label htmlFor="rec-tel">Teléfono registrado</label>
              <input
                id="rec-tel"
                type="tel"
                placeholder="+525512345678"
                value={telefono}
                onChange={(e) => {
                  setTelefono(e.target.value);
                  setError(validarTelefono(e.target.value));
                }}
              />
              {error && <div className="error-campo">{error}</div>}
            </div>

            <button type="submit" className="btn-primario" style={{ width: '100%', marginTop: '0.5rem' }} disabled={enviando}>
              {enviando ? 'Enviando...' : 'Enviar SMS'}
            </button>
          </>
        )}

        <p style={{ textAlign: 'center', marginTop: '1rem', marginBottom: 0, fontSize: '0.9rem' }}>
          <Link to="/login" style={{ color: 'var(--guinda)', fontWeight: 600 }}>Volver a iniciar sesión</Link>
        </p>
      </form>
    </AuthMarco>
  );
}
