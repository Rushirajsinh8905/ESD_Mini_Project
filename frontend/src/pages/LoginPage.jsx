import { Navigate, useSearchParams } from 'react-router-dom';
import { googleLoginUrl } from '../api/authApi';
import { useAuth, homePathFor } from '../context/AuthContext';
import Loading from '../components/Loading';

const messages = {
  account_not_registered: 'This Google account is not registered in placement records.',
  not_authorized: 'Only Outreach employees and registered students may sign in.',
  email_not_verified: 'Google did not provide a verified email address for this account.',
  session_expired: 'Your session expired. Sign in again to continue.',
  login_failed: 'Sign-in did not complete. Please try again.',
};

export default function LoginPage() {
  const { user, loading } = useAuth();
  const [params] = useSearchParams();
  const code = params.get('error');
  if (loading) return <Loading label="Checking your session..." />;
  if (user) return <Navigate to={homePathFor(user)} replace />;

  return <div className="login-screen">
    <div className="login-aside">
      <div className="login-art"><span className="orbit orbit-a"/><span className="orbit orbit-b"/><span className="art-core">P</span></div>
      <p className="eyebrow light">ACADEMIC ERP · USE CASE 8.6</p>
      <h1>Connect talent<br />with opportunity.</h1>
      <p className="aside-copy">A clear path from eligible students to the right placement offer.</p>
    </div>
    <div className="login-panel">
      <div className="login-card">
        <div className="brand login-brand"><span className="brand-mark">P</span><span>Pathway<small>PLACEMENT SELECTION</small></span></div>
        <p className="eyebrow">WELCOME</p>
        <h2>Sign in to continue</h2>
        <p className="muted">Use your registered Google account. Outreach employees manage offers; students view eligible opportunities and applications.</p>
        {code && <div className="inline-error" role="alert">{messages[code] || messages.login_failed}</div>}
        <a className="button primary google-button" href={googleLoginUrl}><span className="google-g">G</span> Continue with Google</a>
        <p className="login-footnote">Access is limited to registered Outreach staff and students.</p>
      </div>
    </div>
  </div>;
}
