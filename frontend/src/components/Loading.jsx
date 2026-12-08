export default function Loading({ label = 'Loading...' }) {
  return <div className="center-state"><span className="spinner" /> {label}</div>;
}
