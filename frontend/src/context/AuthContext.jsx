import { createContext, useContext, useEffect, useState } from 'react';
import api from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('dianova_token'));
  const [usuario, setUsuario] = useState(() => {
    const guardado = localStorage.getItem('dianova_usuario');
    return guardado ? JSON.parse(guardado) : null;
  });
  const [cargandoSesion, setCargandoSesion] = useState(true);

  const guardarSesion = (nuevoToken, datosUsuario) => {
    localStorage.setItem('dianova_token', nuevoToken);
    localStorage.setItem('dianova_usuario', JSON.stringify(datosUsuario));
    setToken(nuevoToken);
    setUsuario(datosUsuario);
  };

  const limpiarSesionLocal = () => {
    localStorage.removeItem('dianova_token');
    localStorage.removeItem('dianova_usuario');
    setToken(null);
    setUsuario(null);
  };

  useEffect(() => {
    const verificarUsuario = async () => {
      if (!token) {
        setCargandoSesion(false);
        return;
      }
      try {
        const { data } = await api.get('/auth/yo');
        setUsuario(data);
        localStorage.setItem('dianova_usuario', JSON.stringify(data));
      } catch {
        limpiarSesionLocal();
      } finally {
        setCargandoSesion(false);
      }
    };
    verificarUsuario();
  }, [token]);

  const login = async (correo, contrasena) => {
    const { data } = await api.post('/auth/login', { correo, contrasena });
    guardarSesion(data.token, data.usuario);
    return data.usuario;
  };

  const registro = async (payload) => {
    const { data } = await api.post('/auth/registro', payload);
    if (data.token && data.usuario) {
      guardarSesion(data.token, data.usuario);
    }
    return data;
  };

  const logout = async () => {
    try {
      await api.post('/auth/logout');
    } catch {
      // Si el token ya expiró o falló la red, limpiamos sesión local igualmente
    } finally {
      limpiarSesionLocal();
    }
  };

  return (
    <AuthContext.Provider
      value={{
        token,
        usuario,
        estaAutenticado: Boolean(token && usuario),
        cargandoSesion,
        login,
        registro,
        logout,
        setUsuario,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}