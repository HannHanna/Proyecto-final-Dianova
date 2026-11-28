import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function AppLayout() {
  const { usuario, logout } = useAuth();
  const navigate = useNavigate();

  const iniciales = (usuario?.nombreCompleto || 'U')
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((p) => p[0].toUpperCase())
    .join('');

  const handleSalir = async () => {
    await logout();
    navigate('/login', { replace: true });
  };

  return (
    <div className="app-shell">
      <aside className="app-sidebar">
        <div>
          <NavLink to="/app/resumen" className="marca">
            Dianova
          </NavLink>

          <ul className="app-nav-lista">
            <li>
              <NavLink
                to="/app/resumen"
                className={({ isActive }) => `app-nav-link ${isActive ? 'activo' : ''}`}
              >
                Resumen
              </NavLink>
            </li>
            <li>
              <NavLink
                to="/app/tareas"
                className={({ isActive }) => `app-nav-link ${isActive ? 'activo' : ''}`}
              >
                Tareas
              </NavLink>
            </li>
            <li>
              <NavLink
                to="/app/materias"
                className={({ isActive }) => `app-nav-link ${isActive ? 'activo' : ''}`}
              >
                Materias
              </NavLink>
            </li>
            <li>
              <NavLink
                to="/app/calendario"
                className={({ isActive }) => `app-nav-link ${isActive ? 'activo' : ''}`}
              >
                Calendario
              </NavLink>
            </li>
            {/* El enlace solo aparece para los roles que pueden entrar. */}
            {(usuario?.rol === 'ADMIN' || usuario?.rol === 'DOCENTE') && (
              <li>
                <NavLink
                  to="/app/usuarios"
                  className={({ isActive }) => `app-nav-link ${isActive ? 'activo' : ''}`}
                >
                  {usuario.rol === 'ADMIN' ? 'Usuarios' : 'Estudiantes'}
                </NavLink>
              </li>
            )}
            <li>
              <NavLink
                to="/app/perfil"
                className={({ isActive }) => `app-nav-link ${isActive ? 'activo' : ''}`}
              >
                Mi perfil
              </NavLink>
            </li>
          </ul>
        </div>

        <div style={{ fontSize: '0.8rem', color: 'var(--texto-muted)', paddingTop: '1rem' }}>
          {usuario?.nombreCompleto}
        </div>
      </aside>

      <div className="app-main-area">
        <header className="app-topbar">
          <span style={{ fontWeight: 600, color: 'var(--marron-oscuro)' }}>
            {usuario?.rol === 'ADMIN' ? 'Panel de administración' : usuario?.rol === 'DOCENTE' ? 'Panel docente' : 'Panel estudiantil'}
          </span>

          <div className="app-usuario-box">
            {usuario?.avatarUrl ? (
              <img
                src={usuario.avatarUrl}
                alt={usuario.nombreCompleto}
                className="app-avatar"
                style={{ objectFit: 'cover' }}
              />
            ) : (
              <div className="app-avatar">{iniciales}</div>
            )}

            <div onClick={() => navigate('/app/perfil')} style={{ cursor: 'pointer' }} title="Mi perfil">
              <div style={{ fontWeight: 600 }}>{usuario?.nombreCompleto}</div>
              <div style={{ fontSize: '0.78rem', color: 'var(--texto-muted)' }}>
                {usuario?.correo}
              </div>
            </div>

            <button type="button" className="btn-secundario" onClick={handleSalir}>
              Cerrar sesión
            </button>
          </div>
        </header>

        <main className="app-contenido">
          <Outlet />
        </main>
      </div>
    </div>
  );
}