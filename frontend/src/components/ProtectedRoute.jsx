import { Navigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function ProtectedRoute({ children, rolesPermitidos }) {
  const { estaAutenticado, cargandoSesion, usuario } = useAuth();

  if (cargandoSesion) {
    return <div className="estado-carga">Verificando sesión...</div>;
  }

  if (!estaAutenticado) {
    return <Navigate to="/login" replace />;
  }

  if (rolesPermitidos && rolesPermitidos.length > 0) {
    const rolUsuario = usuario?.rol;
    if (!rolesPermitidos.includes(rolUsuario)) {
      return <Navigate to="/app/resumen" replace />;
    }
  }

  return children;
}