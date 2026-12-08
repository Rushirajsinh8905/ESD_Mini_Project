import { useEffect, useMemo, useState } from 'react';
import { applyToOffer, listStudentOffers, withdrawApplication } from '../api/placementApi';
import { errorMessage, formatDate } from '../utils';
import { useToast } from '../components/Toast';
import Loading from '../components/Loading';

function ApplicationDialog({ offer, onClose, onSubmit, busy }) {
  const [resumeUrl, setResumeUrl] = useState('');
  const [statement, setStatement] = useState('');
  const [error, setError] = useState('');

  const submit = async (event) => {
    event.preventDefault();
    if (!/^https?:\/\/.+/.test(resumeUrl.trim())) {
      setError('Add a resume link that starts with http:// or https://.');
      return;
    }
    if (!statement.trim()) { setError('Write a short note for the organisation.'); return; }
    setError('');
    await onSubmit({ resumeUrl: resumeUrl.trim(), statement: statement.trim() });
  };

  return <div className="modal-backdrop" role="presentation" onMouseDown={(e) => e.target === e.currentTarget && onClose()}>
    <section className="modal-card" role="dialog" aria-modal="true" aria-labelledby="apply-title">
      <button className="modal-close" aria-label="Close" onClick={onClose}>×</button>
      <p className="eyebrow">APPLICATION</p><h2 id="apply-title">{offer.profile}</h2><p className="muted">{offer.organisationName}</p>
      <form onSubmit={submit} className="form-stack">
        <label className="field"><span>Resume link</span><input value={resumeUrl} onChange={(e) => setResumeUrl(e.target.value)} placeholder="https://drive.google.com/..." maxLength={600} required /></label>
        <label className="field"><span>Note to the organisation</span><textarea value={statement} onChange={(e) => setStatement(e.target.value)} rows={4} maxLength={2000} placeholder="Tell them briefly why this role interests you." required /></label>
        {error && <div className="inline-error" role="alert">{error}</div>}
        <div className="modal-actions"><button className="button quiet" type="button" onClick={onClose}>Cancel</button><button className="button primary" disabled={busy} type="submit">{busy ? 'Submitting...' : 'Submit application'}</button></div>
      </form>
    </section>
  </div>;
}

export default function StudentOffersPage() {
  const toast = useToast();
  const [offers, setOffers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [search, setSearch] = useState('');
  const [filter, setFilter] = useState('ALL');
  const [selectedOffer, setSelectedOffer] = useState(null);
  const [busy, setBusy] = useState(false);
  const [refresh, setRefresh] = useState(0);

  useEffect(() => {
    let canceled = false;
    setLoading(true); setError('');
    listStudentOffers().then((result) => { if (!canceled) setOffers(result); })
      .catch((err) => { if (!canceled) setError(errorMessage(err)); })
      .finally(() => { if (!canceled) setLoading(false); });
    return () => { canceled = true; };
  }, [refresh]);

  const visibleOffers = useMemo(() => offers.filter((offer) => {
    const matchesSearch = `${offer.organisationName} ${offer.profile}`.toLowerCase().includes(search.toLowerCase());
    const matchesFilter = filter === 'ALL'
      || (filter === 'ELIGIBLE' && offer.eligible)
      || (filter === 'APPLIED' && Boolean(offer.applicationStatus && offer.applicationStatus !== 'WITHDRAWN'));
    return matchesSearch && matchesFilter;
  }), [offers, search, filter]);

  const isOpen = (offer) => offer.status === 'OPEN' && offer.deadline >= new Date().toISOString().slice(0, 10);

  const submitApplication = async (payload) => {
    setBusy(true);
    try {
      await applyToOffer(selectedOffer.id, payload);
      toast.success('Your application has been submitted.'); setSelectedOffer(null); setRefresh((v) => v + 1);
    } catch (err) { toast.error(errorMessage(err)); }
    finally { setBusy(false); }
  };

  const withdraw = async (offer) => {
    if (!window.confirm(`Withdraw your application for ${offer.profile} at ${offer.organisationName}?`)) return;
    setBusy(true);
    try { await withdrawApplication(offer.id); toast.success('Your application has been withdrawn.'); setRefresh((v) => v + 1); }
    catch (err) { toast.error(errorMessage(err)); }
    finally { setBusy(false); }
  };

  return <>
    <section className="page-heading split-heading">
      <div><p className="eyebrow">STUDENT WORKSPACE</p><h1>My opportunities</h1>
        <p className="muted">Explore placement offers that fit your academic profile and keep track of your applications.</p></div>
      <div className="heading-stat"><span className="stat-icon">✦</span><span><strong>{offers.filter((offer) => offer.eligible).length}</strong><small>eligible offers</small></span></div>
    </section>
    <section className="panel filters-panel student-filters">
      <label className="field search-field"><span>Search offers</span><input value={search} onChange={(e) => setSearch(e.target.value)} placeholder="Organisation or role" /></label>
      <label className="field"><span>Show</span><select value={filter} onChange={(e) => setFilter(e.target.value)}>
        <option value="ALL">All offers</option><option value="ELIGIBLE">Eligible for me</option><option value="APPLIED">My applications</option>
      </select></label>
    </section>
    {error && <div className="inline-error" role="alert">{error}<button className="text-button" onClick={() => setRefresh((v) => v + 1)}>Retry</button></div>}
    {loading ? <Loading label="Loading opportunities..." /> : visibleOffers.length === 0
      ? <div className="empty-state"><span className="empty-icon">✦</span><h3>No matching opportunities</h3><p>Try another filter or check back when new placement offers are posted.</p></div>
      : <div className="student-offer-list">{visibleOffers.map((offer) => {
        const canApply = offer.eligible && isOpen(offer) && (!offer.applicationStatus || offer.applicationStatus === 'WITHDRAWN');
        const canWithdraw = offer.applicationStatus === 'APPLIED';
        return <article className="student-offer-card" key={offer.id}>
          <div className="student-offer-main">
            <div className="offer-card-top"><span className="org-name">{offer.organisationName}</span><span className={`status-pill ${offer.status.toLowerCase()}`}>{offer.status}</span></div>
            <h2>{offer.profile}</h2><p className="offer-description">{offer.description}</p>
            <div className="offer-meta"><span>Minimum CGPA <strong>{Number(offer.minimumGrade).toFixed(2)}</strong></span><span>Apply by <strong>{formatDate(offer.deadline)}</strong></span><span>Intake <strong>{offer.intake}</strong></span></div>
            {!offer.eligible && <p className="eligibility-note no">Not eligible: {offer.eligibilityMessage}</p>}
            {offer.eligible && <p className="eligibility-note yes">{offer.eligibilityMessage}</p>}
          </div>
          <aside className="student-offer-action">
            {offer.applicationStatus && offer.applicationStatus !== 'WITHDRAWN' && <span className={`status-pill ${offer.applicationStatus.toLowerCase()}`}>{offer.applicationStatus.replace('_', ' ')}</span>}
            {canApply && <button className="button primary" onClick={() => setSelectedOffer(offer)}>Apply now <span>→</span></button>}
            {canWithdraw && <button className="button quiet" disabled={busy} onClick={() => withdraw(offer)}>Withdraw</button>}
            {!canApply && !canWithdraw && !offer.applicationStatus && <span className="muted">{offer.status === 'CLOSED' ? 'Applications closed' : 'Not accepting applications'}</span>}
          </aside>
        </article>;
      })}</div>}
    {selectedOffer && <ApplicationDialog offer={selectedOffer} onClose={() => setSelectedOffer(null)} onSubmit={submitApplication} busy={busy} />}
  </>;
}
