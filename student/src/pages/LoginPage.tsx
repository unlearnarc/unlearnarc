import React from 'react';
import { Navigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { useTheme } from '../context/ThemeContext';
import { Logo } from '../components/ui/Logo';
import { Zap, Shield, Target, Sun, Moon } from 'lucide-react';
// import { combineEnabled } from '../auth/combine';

const BULLETS = [
  { icon: Zap,    text: 'Domain-level adaptive tests'        },
  { icon: Target, text: 'Course & topic-level quizzes'       },
  { icon: Shield, text: 'Fast, secure sign-in with your Google account' },
];

export const LoginPage: React.FC = () => {
  const { isAuthenticated, loginWithGoogle } = useAuth();
  // const { isAuthenticated, loginWithCombine } = useAuth();
  // const [combineError, setCombineError] = useState('');
  // const [combineBusy, setCombineBusy] = useState(false);
  const { theme, toggleTheme } = useTheme();
  const [params] = useSearchParams();
  const error    = params.get('error');

  if (isAuthenticated) return <Navigate to="/dashboard" replace />;

  // const signInWithCombine = async () => {
  //   setCombineError('');
  //   setCombineBusy(true);
  //   try {
  //     await loginWithCombine();
  //   } catch (e: any) {
  //     setCombineError(e?.message ?? 'Could not start sign-in with Combine.');
  //     setCombineBusy(false);
  //   }
  // };

  return (
    <div className="min-h-screen bg-background flex">
      {/* Left panel — brand */}
      <div className="hidden lg:flex flex-col justify-between w-[52%] bg-gradient-hero p-12">
        <Logo size="lg" />

        <div>
          <h1 className="text-4xl font-bold text-text-primary leading-tight mb-4">
            Master new skills.<br />
            <span className="text-primary-500">One domain at a time.</span>
          </h1>
          <p className="text-text-secondary text-base leading-relaxed mb-8 max-w-sm">
            Structured courses, smart adaptive tests, and real progress tracking —
            all in one polished platform.
          </p>
          <div className="space-y-3">
            {BULLETS.map(({ icon: Icon, text }) => (
              <div key={text} className="flex items-center gap-3">
                <div className="w-8 h-8 rounded-lg bg-primary-50 flex items-center justify-center shrink-0">
                  <Icon size={15} className="text-primary-500" />
                </div>
                <span className="text-text-secondary text-sm">{text}</span>
              </div>
            ))}
          </div>
        </div>

        <p className="text-text-secondary text-xs">© 2025 UnlearnArc. All rights reserved.</p>
      </div>

      {/* Right panel — sign in */}
      <div className="relative flex-1 flex items-center justify-center px-6 py-24">
        <button
          type="button"
          onClick={toggleTheme}
          aria-label={`Switch to ${theme === 'light' ? 'dark' : 'light'} theme`}
          className="absolute top-6 right-6 flex items-center gap-2 rounded-[10px] border border-border bg-surface px-3 py-2 text-sm font-medium text-text-primary hover:bg-surface-soft transition focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-primary-500"
        >
          {theme === 'light' ? <Moon size={16} aria-hidden="true" /> : <Sun size={16} aria-hidden="true" />}
          {theme === 'light' ? 'Dark mode' : 'Light mode'}
        </button>
        <div className="w-full max-w-sm animate-slide-up">
          {/* Logo mobile */}
          <div className="mb-10 lg:hidden">
            <Logo />
          </div>

          <h2 className="text-2xl font-bold text-text-primary mb-1.5">Welcome back</h2>
          <p className="text-sm text-text-secondary mb-8">
            Sign in to continue your learning journey.
          </p>

          {/* Error from OAuth */}
          {error && (
            <div className="bg-danger-soft border border-danger/20 rounded-[10px] px-4 py-3 mb-6">
              <p className="text-sm text-danger">{decodeURIComponent(error)}</p>
            </div>
          )}

          <button
            type="button"
            onClick={loginWithGoogle}
            className="w-full flex items-center justify-center gap-3 px-5 py-3.5 bg-surface border border-border text-text-primary rounded-[10px] text-sm font-semibold hover:bg-surface-soft transition shadow-sm"
          >
            <svg width="18" height="18" viewBox="0 0 24 24" aria-hidden="true">
              <path fill="#4285F4" d="M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.82-2.4 3.68v3.05h3.88c2.27-2.09 3.665-5.17 3.665-9.17Z" />
              <path fill="#34A853" d="M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.88-3.05c-1.08.72-2.45 1.16-4.05 1.16-3.12 0-5.77-2.11-6.72-4.96H1.29v3.14C3.26 21.3 7.31 24 12 24Z" />
              <path fill="#FBBC05" d="M5.28 14.24c-.24-.72-.38-1.49-.38-2.24s.14-1.52.38-2.24V6.62H1.29C.47 8.24 0 10.06 0 12s.47 3.76 1.29 5.38l3.99-3.14Z" />
              <path fill="#EA4335" d="M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.31 0 3.26 2.7 1.29 6.62l3.99 3.14c.95-2.85 3.6-4.96 6.72-4.96Z" />
            </svg>
            Continue with Google
          </button>

          {/* {combineEnabled ? (
            <>
              <button
                onClick={signInWithCombine}
                disabled={combineBusy}
                className="w-full flex items-center justify-center gap-3 px-5 py-3.5 bg-primary-500 text-white rounded-[10px] text-sm font-semibold hover:opacity-90 disabled:opacity-60 transition"
              >
                <Shield size={18} aria-hidden="true" />
                {combineBusy ? 'Opening Combine…' : 'Continue with Combine'}
              </button>
              {combineError && <p role="alert" className="text-sm text-danger mt-3">{combineError}</p>}
              <button
                type="button"
                onClick={() => { void loginWithCombine(true).catch((e: Error) => setCombineError(e.message)); }}
                className="w-full mt-3 text-sm text-primary-500 hover:underline"
              >
                New here? Create a Combine account
              </button>
            </>
          ) : (
            <p role="alert" className="text-sm text-danger">Sign-in is not set up on this site yet.</p>
          )} */}

          <p className="text-xs text-text-muted text-center mt-6 leading-relaxed">
            By signing in, you agree to our{' '}
            <span className="text-primary-500 cursor-pointer hover:underline">Terms</span> and{' '}
            <span className="text-primary-500 cursor-pointer hover:underline">Privacy Policy</span>.
          </p>

          <div className="mt-8 flex items-start gap-2.5 p-3.5 bg-primary-50 rounded-[10px]">
            <Shield size={16} className="text-primary-500 shrink-0 mt-0.5" />
            <p className="text-xs text-text-secondary leading-relaxed">
              We never store your password. Authentication is handled securely by Google.
            </p>
          </div>
        </div>
      </div>
    </div>
  );
};
