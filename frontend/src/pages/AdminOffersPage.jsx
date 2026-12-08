import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { listOffers } from '../api/placementApi';
import { errorMessage, formatDate } from '../utils';
import Pagination from '../components/Pagination';
import Loading from '../components/Loading';

export default function AdminOffersPage() {
  const [status, setStatus] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [refresh, setRefresh] = useState(0);
  const debouncedSearch = useMemo(() => search, [search]);

  useEffect(() => {
    let canceled = false;
    setLoading(true);
    setError('');
    const timer = window.setTimeout(() => {
      listOffers({ status, search: debouncedSearch, page, size: 8 })
        .then((result) => { if (!canceled) setData(result); })
        .catch((err) => { if (!canceled) setError(errorMessage(err)); })
        .finally(() => { if (!canceled) setLoading(false); });
    }, 180);
    return () => { canceled = true; window.clearTimeout(timer); };
  }, [status, debouncedSearch, page, refresh]);

  const reset = () => { setStatus(''); setSearch(''); setPage(0); };

  return <>
    <section className="page-heading split-heading">
      <div><p className="eyebrow">OUTREACH WORKSPACE</p><h1>Organisation offers</h1>
        <p className="muted">Review openings, compare their eligibility criteria, and shortlist applicants.</p></div>
      <div className="heading-stat"><span className="stat-icon">↗</span><span><strong>{data?.totalElements ?? '—'}</strong><small>placement offers</small></span></div>
    </section>

    <section className="panel filters-panel" aria-label="Offer filters">
      <label className="field search-field"><span>Search offers</span><input value={search} onChange={(e) => { setSearch(e.target.value); setPage(0); }} placeholder="Organisation or role title" /></label>
      <label className="field"><span>Offer status</span><select value={status} onChange={(e) => { setStatus(e.target.value); setPage(0); }}>
        <option value="">All statuses</option><option value="OPEN">Open</option><option value="CLOSED">Closed</option>
      </select></label>
      <button className="button quiet" onClick={reset}>Clear filters</button>
    </section>

    {error && <div className="inline-error" role="alert">{error}<button className="text-button" onClick={() => setRefresh((v) => v + 1)}>Retry</button></div>}
    {loading && !data ? <Loading label="Loading placement offers..." /> : data && <>
      {data.content.length === 0 ? <div className="empty-state"><span className="empty-icon">⌕</span><h3>No offers match</h3><p>Try another search or clear the status filter.</p></div> :
        <div className="offer-grid">
          {data.content.map((offer) => <article className="offer-card" key={offer.id}>
            <div className="offer-card-top"><span className={`status-pill ${offer.status.toLowerCase()}`}>{offer.status}</span><span className="offer-id">OFFER {String(offer.id).padStart(3, '0')}</span></div>
            <p className="org-name">{offer.organisationName}</p>
            <h2>{offer.profile}</h2>
            <p className="offer-description">{offer.description}</p>
            <div className="offer-metrics">
              <div><span>Minimum CGPA</span><strong>{Number(offer.minimumGrade).toFixed(2)}</strong></div>
              <div><span>Seats</span><strong>{offer.selectedCount} / {offer.intake}</strong></div>
              <div><span>Deadline</span><strong>{formatDate(offer.deadline)}</strong></div>
            </div>
            <Link className="offer-link" to={`/admin/offers/${offer.id}`}>View eligible students <span aria-hidden="true">→</span></Link>
          </article>)}
        </div>}
      <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onChange={setPage} />
    </>}
  </>;
}
