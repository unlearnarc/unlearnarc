import React, { useState } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { Loader2, Lock } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { authAPI } from '../api/endpoints';
// import { combineEnabled, startCombineLogin } from '../auth/combine';

/** Administrators sign in with their admin credentials. */
export const LoginPage: React.FC = () => {
  const [params] = useSearchParams();
  const navigate = useNavigate();
  const { acceptSession } = useAuth();
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState(params.get('error') ?? '');
  const [busy, setBusy] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setError('');
    setBusy(true);
    try {
      const res = await authAPI.login(email.trim(), password);
      const accessToken = res.data?.data?.accessToken ?? res.data?.accessToken;
      if (!accessToken) throw new Error('No access token returned');
      acceptSession(accessToken);
      navigate('/', { replace: true });
    } catch (err: unknown) {
      const message =
        (err as { response?: { data?: { message?: string; error?: string } } })?.response?.data?.message ??
        (err as { response?: { data?: { error?: string } } })?.response?.data?.error ??
        (err as Error)?.message ??
        'Sign-in failed';
      setError(message);
    } finally {
      setBusy(false);
    }
  };

  /* Combine sign-in paused:
  const signIn = async () => {
    setError('');
    setBusy(true);
    try {
      await startCombineLogin();
    } catch (e) {
      setError((e as Error).message);
      setBusy(false);
    }
  };

  // The central admin opens this page with ?combine=1: the Combine session continues straight in.
  useEffect(() => {
    if (!params.get('error') && params.get('combine') && combineEnabled) void signIn();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);
  */

  return (
    <div className="min-h-screen bg-bg flex items-center justify-center p-4">
      <div className="absolute inset-0 overflow-hidden pointer-events-none">
        <div className="absolute top-1/4 left-1/2 -translate-x-1/2 w-[600px] h-[600px] bg-violet-600/10 rounded-full blur-3xl" />
        <div className="absolute bottom-1/4 left-1/4 w-[400px] h-[400px] bg-indigo-600/8 rounded-full blur-3xl" />
      </div>

      <div className="relative z-10 w-full max-w-sm">
        <div className="text-center mb-8">
          <h1 className="text-3xl font-bold bg-gradient-to-r from-violet-400 via-purple-400 to-indigo-400 bg-clip-text text-transparent">
            UnlearnArc
          </h1>
          <p className="text-slate-500 text-sm mt-2">Admin Console · Sign in</p>
        </div>

        <form onSubmit={handleSubmit} className="bg-surface/80 backdrop-blur-xl border border-white/10 rounded-2xl p-8 shadow-2xl space-y-5">
          <div className="space-y-3">
            <div>
              <label htmlFor="admin-email" className="block text-xs font-medium text-slate-400 mb-1.5">
                Email
              </label>
              <input
                id="admin-email"
                type="email"
                required
                autoComplete="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="unlearnarc@gmail.com"
                className="w-full px-3.5 py-2.5 rounded-xl bg-white/5 border border-white/10 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-violet-500"
              />
            </div>
            <div>
              <label htmlFor="admin-password" className="block text-xs font-medium text-slate-400 mb-1.5">
                Password
              </label>
              <input
                id="admin-password"
                type="password"
                required
                autoComplete="current-password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="••••••••"
                className="w-full px-3.5 py-2.5 rounded-xl bg-white/5 border border-white/10 text-sm text-white placeholder-slate-500 focus:outline-none focus:border-violet-500"
              />
            </div>
          </div>

          <button
            type="submit"
            disabled={busy}
            className="w-full py-3 rounded-xl bg-gradient-to-r from-violet-600 to-indigo-600 hover:from-violet-500 hover:to-indigo-500 text-white font-semibold text-sm transition disabled:opacity-50 flex items-center justify-center gap-2 shadow-lg shadow-violet-900/30"
          >
            {busy ? <Loader2 size={16} className="animate-spin" /> : <Lock size={16} />}
            Sign in
          </button>

          {error && (
            <p role="alert" className="text-xs text-rose-400 bg-rose-500/10 border border-rose-500/20 rounded-lg px-3 py-2">
              {error}
            </p>
          )}

          <p className="text-center text-xs text-slate-600">
            Administrator access only
          </p>
        </form>
      </div>
    </div>
  );
};
