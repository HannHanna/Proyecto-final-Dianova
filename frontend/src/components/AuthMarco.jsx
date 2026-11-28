import { Link } from 'react-router-dom';

// Marco comun de las pantallas de acceso: panel guinda a la izquierda y tarjeta a la derecha.
export default function AuthMarco({ titulo, texto, children }) {
  return (
    <div className="auth-layout" style={{ position: 'relative' }}>
      <Link to="/" className="marca" style={{ position: 'absolute', top: '1.25rem', left: '1.75rem', color: '#fff', zIndex: 2 }}>
        Dianova
      </Link>

      <section className="auth-panel-izq">
        <h1 style={{ fontSize: '2.2rem', margin: '0 0 0.75rem' }}>{titulo}</h1>
        <p style={{ margin: 0, opacity: 0.9 }}>{texto}</p>
      </section>

      <section className="auth-panel-der">{children}</section>
    </div>
  );
}
