import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import { AuthProvider, homePathFor, useAuth } from './context/AuthContext';
import { ToastProvider } from './components/Toast';
import ProtectedRoute from './components/ProtectedRoute';
import Layout from './components/Layout';
import Loading from './components/Loading';
import LoginPage from './pages/LoginPage';
import AdminOffersPage from './pages/AdminOffersPage';
import OfferCandidatesPage from './pages/OfferCandidatesPage';
import StudentOffersPage from './pages/StudentOffersPage';
import AccessDeniedPage from './pages/AccessDeniedPage';
import NotFoundPage from './pages/NotFoundPage';

function HomeRedirect() {
  const { user, loading } = useAuth();
  if (loading) return <Loading label="Checking your session..." />;
  return <Navigate to={homePathFor(user)} replace />;
}

function AdminLayout({ children }) {
  return <ProtectedRoute role="ADMIN"><Layout>{children}</Layout></ProtectedRoute>;
}

function StudentLayout({ children }) {
  return <ProtectedRoute role="USER"><Layout>{children}</Layout></ProtectedRoute>;
}

export default function App() {
  return <BrowserRouter><AuthProvider><ToastProvider><Routes>
    <Route path="/" element={<HomeRedirect />} />
    <Route path="/login" element={<LoginPage />} />
    <Route path="/admin/offers" element={<AdminLayout><AdminOffersPage /></AdminLayout>} />
    <Route path="/admin/offers/:offerId" element={<AdminLayout><OfferCandidatesPage /></AdminLayout>} />
    <Route path="/student/offers" element={<StudentLayout><StudentOffersPage /></StudentLayout>} />
    <Route path="/access-denied" element={<AccessDeniedPage />} />
    <Route path="*" element={<NotFoundPage />} />
  </Routes></ToastProvider></AuthProvider></BrowserRouter>;
}
