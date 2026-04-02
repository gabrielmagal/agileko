import { createContext, useContext, useState, useCallback, type ReactNode } from 'react';
import { login as apiLogin, decodeTokenPayload } from '../services/api';

interface AuthState {
  token: string | null;
  userEmail: string | null;
  isAuthenticated: boolean;
  login: (email: string, senha: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthState | null>(null);

const TOKEN_KEY = 'auth_token';

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => sessionStorage.getItem(TOKEN_KEY));

  const userEmail = token
    ? (decodeTokenPayload<{ sub?: string }>(token)?.sub ?? null)
    : null;

  const login = useCallback(async (email: string, senha: string) => {
    const { token: newToken } = await apiLogin({ email, senha });
    sessionStorage.setItem(TOKEN_KEY, newToken);
    setToken(newToken);
  }, []);

  const logout = useCallback(() => {
    sessionStorage.removeItem(TOKEN_KEY);
    setToken(null);
  }, []);

  return (
    <AuthContext.Provider value={{ token, userEmail, isAuthenticated: !!token, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth(): AuthState {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
