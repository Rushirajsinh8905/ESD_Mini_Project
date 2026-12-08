import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Layout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const student = user?.role === 'USER';

  const onLogout = async () => {
    await logout();
    navigate('/login');
  };

  return <>
    <header className="topbar">
      <a href="/" className="brand"><span className="brand-mark">P</span><span>Pathway<small>PLACEMENT SELECTION</small></span></a>
      <nav className="main-nav">
        {student
          ? <NavLink to="/student/offers">My opportunities</NavLink>
          : <NavLink to="/admin/offers">Organisation offers</NavLink>}
      </nav>
      <div className="account-area">
        <span className={`role-pill ${student ? 'student' : 'admin'}`}>{student ? 'Student' : 'Outreach Admin'}</span>
        <span className="account-email">{user?.email}</span>
        <button className="button quiet small" onClick={onLogout}>Sign out</button>
      </div>
    </header>
    <main className="page-shell">{children}</main>
  </>;
}
