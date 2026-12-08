import { Link } from 'react-router-dom';

export default function AccessDeniedPage() {
  return <div className="center-page"><div className="empty-state"><span className="empty-icon">↗</span><p className="eyebrow">ACCESS RESTRICTED</p><h1>This view is not available for your role.</h1><p>Sign in with the account registered for this placement workflow.</p><Link className="button primary" to="/">Go to my workspace</Link></div></div>;
}
