import { Link } from 'react-router-dom';

export default function NotFoundPage() {
  return <div className="center-page"><div className="empty-state"><p className="eyebrow">404 · PAGE NOT FOUND</p><h1>We couldn't find that page.</h1><p>The link may be old or the address may be mistyped.</p><Link className="button primary" to="/">Return to workspace</Link></div></div>;
}
