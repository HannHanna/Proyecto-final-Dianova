import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import ProtectedRoute from './components/ProtectedRoute';
import AppLayout from './layouts/AppLayout';
import LandingPage from './pages/LandingPage';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import VerificarCorreoPage from './pages/VerificarCorreoPage';
import RecuperarPage from './pages/RecuperarPage';
import RestablecerPage from './pages/RestablecerPage';
import ResumenPage from './pages/ResumenPage';
import TareasPage from './pages/TareasPage';
import MateriasPage from './pages/MateriasPage';
import CalendarioPage from './pages/CalendarioPage';
import PerfilPage from './pages/PerfilPage';
import UsuariosPage from './pages/UsuariosPage';

export default function App() {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          <Route path="/" element={<LandingPage />} />
          <Route path="/login" element={<LoginPage />} />
          <Route path="/registro" element={<RegisterPage />} />
          <Route path="/verificar" element={<VerificarCorreoPage />} />
          <Route path="/recuperar" element={<RecuperarPage />} />
          <Route path="/restablecer" element={<RestablecerPage />} />

          <Route
            path="/app"
            element={
              <ProtectedRoute>
                <AppLayout />
              </ProtectedRoute>
            }
          >
            <Route index element={<Navigate to="/app/resumen" replace />} />
            <Route path="resumen" element={<ResumenPage />} />
            <Route path="tareas" element={<TareasPage />} />
            <Route path="materias" element={<MateriasPage />} />
            <Route path="calendario" element={<CalendarioPage />} />
            <Route path="perfil" element={<PerfilPage />} />
            {/* Solo ADMIN (gestiona) y DOCENTE (consulta estudiantes). */}
            <Route
              path="usuarios"
              element={
                <ProtectedRoute rolesPermitidos={['ADMIN', 'DOCENTE']}>
                  <UsuariosPage />
                </ProtectedRoute>
              }
            />
          </Route>

          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
}