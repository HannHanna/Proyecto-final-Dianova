import { useEffect, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import api from '../api/client';
import AuthMarco from '../components/AuthMarco';

// Destino del enlace que llega por correo al registrarse: /verificar?token=...
export default function VerificarCorreoPage() {
  const [params] = useSearchParams();
  const token = params.get('token');
  const [estado, setEstado] = useState(token ? 'cargando' : 'error');
  const [mensaje, setMensaje] = useState(token ? '' : 'El enlace no trae el token de verificación.');
  const enviado = useRef(false);

  useEffect(() => {
    // En modo desarrollo React monta dos veces: el token solo sirve una vez.
    if (!token || enviado.current) return;
    enviado.current = true;
    api
      .post('/auth/verificar', { token })
      .then(({ data }) => {
        setEstado('ok');
        setMensaje(data.mensaje);
      })
      .catch((err) => {
        setEstado('error');
        setMensaje(err.mensaje || 'No se pudo verificar el correo.');
      });
  }, [token]);

  return (
    <AuthMarco titulo="Confirma tu correo" texto="Un último paso para activar tu cuenta de Dianova.">
      <div className="auth-tarjeta" style={{ textAlign: 'center' }}>
        <h2 style={{ margin: '0 0 1.25rem' }}>Verificación de correo</h2>
        {estado === 'cargando' && <p>Verificando tu correo...</p>}
        {estado === 'ok' && <div className="alerta-exito">{mensaje}</div>}
        {estado === 'error' && <div className="alerta-error">{mensaje}</div>}
        {estado !== 'cargando' && (
          <Link to="/login" className="btn-primario" style={{ display: 'inline-block', marginTop: '0.75rem' }}>
            Ir a iniciar sesión
          </Link>
        )}
      </div>
    </AuthMarco>
  );
}
