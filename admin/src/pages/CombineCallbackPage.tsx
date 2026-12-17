import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { Loader2 } from 'lucide-react';
// import { useRef } from 'react';
// import { useAuth } from '../context/AuthContext';
// import { authAPI } from '../api/endpoints';
// import { finishCombineLogin, VIA_COMBINE_KEY } from '../auth/combine';

/** Lands here after the Combine sign-in: paused in favor of direct admin login. */
export const CombineCallbackPage: React.FC = () => {
  const navigate = useNavigate();

  useEffect(() => {
    navigate('/login', { replace: true });
  }, [navigate]);

  /* Combine sign-in paused:
  const { acceptSession } = useAuth();
  const processed = useRef(false);

  useEffect(() => {
    if (processed.current) return;
    processed.current = true;
    (async () => {
      try {
        const iamToken = await finishCombineLogin();
        const res = await authAPI.iam(iamToken);
        localStorage.setItem(VIA_COMBINE_KEY, '1');
        acceptSession(res.data.data.accessToken);
        navigate('/', { replace: true });
      } catch (err: unknown) {
        const message = (err as { response?: { data?: { error?: string } } })?.response?.data?.error
          ?? (err as Error)?.message ?? 'Sign-in failed';
        navigate('/login?error=' + encodeURIComponent(message), { replace: true });
      }
    })();
  }, [acceptSession, navigate]);
  */

  return (
    <div className="min-h-screen bg-bg flex items-center justify-center text-slate-400">
      <Loader2 className="animate-spin mr-2" size={18} /> Redirecting…
    </div>
  );
};
