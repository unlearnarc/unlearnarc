import React, { createContext, useContext, useState, useEffect } from 'react';
import toast from 'react-hot-toast';
// import { combineLogout, VIA_COMBINE_KEY } from '../auth/combine';

interface AuthContextType {
  token: string | null;
  isAuthenticated: boolean;
  isLoading: boolean;
  logout: () => void;
  /** Accept an admin session obtained by signing in with Combine. */
  acceptSession: (accessToken: string) => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [token, setToken] = useState<string | null>(
    () => localStorage.getItem('ua_token')
  );
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    if (token) localStorage.setItem('ua_token', token);
    else localStorage.removeItem('ua_token');
  }, [token]);

  const acceptSession = (accessToken: string) => {
    setToken(accessToken);
    toast.success('Welcome back, Admin!');
  };

  const logout = () => {
    // const viaCombine = localStorage.getItem(VIA_COMBINE_KEY);
    setToken(null);
    localStorage.clear();
    toast.success('Logged out');
    // // A Combine sign-in also has an IAM session; end it so the next visit asks again.
    // if (viaCombine) void combineLogout().catch(() => {});
  };

  return (
    <AuthContext.Provider
      value={{ token, isAuthenticated: !!token, isLoading, logout, acceptSession }}
    >
      {children}
    </AuthContext.Provider>
  );
};

// eslint-disable-next-line react-refresh/only-export-components
export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
};
