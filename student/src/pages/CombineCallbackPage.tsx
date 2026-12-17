import React, { useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
// import { useRef } from 'react';
// import { useAuth } from '../context/AuthContext';
import { PageLoader } from '../components/ui/Spinner';
// import { requestRegistrationTour } from '../components/onboarding/tourStorage';
// import { userAuthAPI } from '../api/endpoints';
// import { finishCombineLogin, VIA_COMBINE_KEY } from '../auth/combine';

/** Landing page after the Combine sign-in: paused in favor of Google OAuth2. */
export const CombineCallbackPage: React.FC = () => {
  const navigate = useNavigate();

  useEffect(() => {
    navigate('/login', { replace: true });
  }, [navigate]);

  /* Combine sign-in paused:
  const { setTokenFromCallback } = useAuth();
  const processed = useRef(false);

  useEffect(() => {
    if (processed.current) return;
    processed.current = true;

    (async () => {
      try {
        const iamToken = await finishCombineLogin();
        const res = await userAuthAPI.iamSignIn(iamToken);
        const session = res.data?.data ?? res.data;
        if (session.newUser && session.userId) requestRegistrationTour(session.userId);
        localStorage.setItem(VIA_COMBINE_KEY, '1');
        setTokenFromCallback(session.accessToken, session.refreshToken ?? '', {
          id: session.userId,
          name: session.name,
          email: session.email,
          profilePicture: session.profilePicture ?? undefined,
        });
        navigate('/dashboard', { replace: true });
      } catch (err: any) {
        const message = err?.response?.data?.error ?? err?.response?.data?.message ?? err?.message ?? 'Sign-in failed';
        navigate('/login?error=' + encodeURIComponent(String(message)), { replace: true });
      }
    })();
  }, [setTokenFromCallback, navigate]);
  */

  return <PageLoader />;
};
