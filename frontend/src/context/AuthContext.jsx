import { createContext, useCallback, useEffect, useState } from 'react';
import { authService } from '../services/authService';

export const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('smartcart_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('smartcart_token'));
  const [loading, setLoading] = useState(Boolean(localStorage.getItem('smartcart_token')));

  const persistSession = useCallback((authResponse) => {
    localStorage.setItem('smartcart_token', authResponse.token);
    localStorage.setItem('smartcart_user', JSON.stringify(authResponse.user));
    setToken(authResponse.token);
    setUser(authResponse.user);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('smartcart_token');
    localStorage.removeItem('smartcart_user');
    setToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    let active = true;
    async function verifySession() {
      if (!token) {
        setLoading(false);
        return;
      }
      try {
        const currentUser = await authService.getCurrentUser();
        if (active) {
          setUser(currentUser);
          localStorage.setItem('smartcart_user', JSON.stringify(currentUser));
        }
      } catch {
        if (active) logout();
      } finally {
        if (active) setLoading(false);
      }
    }
    verifySession();

    const onUnauthorized = () => logout();
    window.addEventListener('smartcart:unauthorized', onUnauthorized);
    return () => {
      active = false;
      window.removeEventListener('smartcart:unauthorized', onUnauthorized);
    };
  }, [token, logout]);

  const login = async (email, password) => {
    const data = await authService.login({ email, password });
    persistSession(data);
    return data.user;
  };

  const register = async (payload) => {
    const data = await authService.register(payload);
    persistSession(data);
    return data.user;
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        loading,
        isAuthenticated: Boolean(token && user),
        isAdmin: user?.role === 'ADMIN',
        login,
        register,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
