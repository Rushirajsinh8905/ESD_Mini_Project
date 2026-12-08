import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { getDomains, getOffer, getSpecialisations, listCandidates, rejectApplication, selectApplication } from '../api/placementApi';
import { cleanParams, errorMessage, formatDate, formatDateTime } from '../utils';
import Pagination from '../components/Pagination';
import Loading from '../components/Loading';
import { useToast } from '../components/Toast';

const statusLabel = (value) => value ? value.replace('_', ' ') : 'Not applied';

export default function OfferCandidatesPage() {
  const { offerId } = useParams();
  const toast = useToast();
  const [offer, setOffer] = useState(null);
  const [domains, setDomains] = useState([]);
  const [specialisations, setSpecialisations] = useState([]);
  const [domainId, setDomainId] = useState('');
  const [specialisationId, setSpecialisationId] = useState('');
  const [minimumCgpa, setMinimumCgpa] = useState('');
  const [applicationStatus, setApplicationStatus] = useState('ALL');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [busyId, setBusyId] = useState(null);
  const [refresh, setRefresh] = useState(0);

  useEffect(() => {
    getDomains().then(setDomains).catch((err) => toast.error(errorMessage(err)));
  }, [toast]);

  useEffect(() => {
    getSpecialisations(domainId || undefined).then(setSpecialisations).catch((err) => toast.error(errorMessage(err)));
  }, [domainId, toast]);

  useEffect(() => {
    let canceled = false;
    setLoading(true); setError('');
    const timer = window.setTimeout(() => {
      Promise.all([
        getOffer(offerId),
        listCandidates(offerId, cleanParams({ domainId, specialisationId, minimumCgpa, applicationStatus, search, page, size: 10 })),
      ]).then(([offerResult, candidateResult]) => {
        if (!canceled) { setOffer(offerResult); setData(candidateResult); }
      }).catch((err) => { if (!canceled) setError(errorMessage(err)); })
        .finally(() => { if (!canceled) setLoading(false); });
    }, 170);
    return () => { canceled = true; window.clearTimeout(timer); };
  }, [offerId, domainId, specialisationId, minimumCgpa, applicationStatus, search, page, refresh]);

  const onDomainChange = (value) => { setDomainId(value); setSpecialisationId(''); setPage(0); };
  const clearFilters = () => { setDomainId(''); setSpecialisationId(''); setMinimumCgpa(''); setApplicationStatus('ALL'); setSearch(''); setPage(0); };

  const performAction = async (candidate, action) => {
    const label = action === 'select' ? 'select this student' : 'mark this application as not selected';
    if (!window.confirm(`Are you sure you want to ${label}?`)) return;
    setBusyId(candidate.applicationId);
    try {
      const result = action === 'select'
        ? await selectApplication(offerId, candidate.applicationId)
        : await rejectApplication(offerId, candidate.applicationId);
      toast.success(result.message);
      setRefresh((value) => value + 1);
    } catch (err) {
      toast.error(errorMessage(err));
      setRefresh((value) => value + 1);
    } finally { setBusyId(null); }
  };

  if (loading && !offer) return <Loading label="Loading offer and eligible students..." />;
  if (error && !offer) return <div className="inline-error" role="alert">{error}<Link to="/admin/offers">Back to offers</Link></div>;
  const capacityReached = offer && offer.selectedCount >= offer.intake;

  return <>
    <div className="breadcrumbs"><Link to="/admin/offers">Offers</Link><span>/</span><span>{offer?.organisationName}</span></div>
    <section className="offer-detail-banner">
      <div><p className="eyebrow light">{offer?.organisationName} · OFFER {String(offer?.id).padStart(3, '0')}</p>
        <h1>{offer?.profile}</h1><p>{offer?.description}</p>
        {offer?.organisationAddress && <p className="offer-address">{offer.organisationAddress}</p>}
        <div className="offer-criteria"><strong>Academic criteria</strong>
          <span>Domains: {offer?.allowedDomains?.length ? offer.allowedDomains.join(', ') : 'Any'}</span>
          <span>Specialisations: {offer?.allowedSpecialisations?.length ? offer.allowedSpecialisations.join(', ') : 'Any'}</span>
        </div>
      </div>
      <div className="detail-banner-stats"><div><span>Minimum CGPA</span><strong>{Number(offer?.minimumGrade || 0).toFixed(2)}</strong></div>
        <div><span>Selected / intake</span><strong>{offer?.selectedCount} / {offer?.intake}</strong></div>
        <div><span>Deadline</span><strong>{formatDate(offer?.deadline)}</strong></div></div>
    </section>

    <section className="section-intro"><div><p className="eyebrow">CANDIDATE REVIEW</p><h2>Eligible students and applications</h2>
      <p className="muted">Students remain visible with an eligibility explanation. Only eligible pending applicants can be selected.</p></div>
      {capacityReached && <span className="status-pill closed">Intake filled</span>}</section>

    <section className="panel filters-panel candidate-filters">
      <label className="field search-field"><span>Find a student</span><input value={search} onChange={(e) => { setSearch(e.target.value); setPage(0); }} placeholder="Name, roll number, or email" /></label>
      <label className="field"><span>Domain</span><select value={domainId} onChange={(e) => onDomainChange(e.target.value)}><option value="">All domains</option>{domains.map((x) => <option key={x.id} value={x.id}>{x.name}</option>)}</select></label>
      <label className="field"><span>Specialisation</span><select value={specialisationId} onChange={(e) => { setSpecialisationId(e.target.value); setPage(0); }}><option value="">All specialisations</option>{specialisations.map((x) => <option key={x.id} value={x.id}>{x.name}</option>)}</select></label>
      <label className="field grade-filter"><span>Minimum CGPA</span><input type="number" min="0" max="10" step="0.1" value={minimumCgpa} onChange={(e) => { setMinimumCgpa(e.target.value); setPage(0); }} placeholder="0 - 10" /></label>
      <label className="field"><span>Application status</span><select value={applicationStatus} onChange={(e) => { setApplicationStatus(e.target.value); setPage(0); }}>
        <option value="ALL">All students</option><option value="NOT_APPLIED">Not applied</option><option value="APPLIED">Pending applications</option><option value="SELECTED">Selected</option><option value="REJECTED">Not selected</option><option value="WITHDRAWN">Withdrawn</option>
      </select></label>
      <button className="button quiet" onClick={clearFilters}>Clear</button>
    </section>

    {error && <div className="inline-error" role="alert">{error}<button className="text-button" onClick={() => setRefresh((v) => v + 1)}>Retry</button></div>}
    {loading && !data ? <Loading label="Loading candidates..." /> : data && <>
      <div className="panel table-panel">
        <div className="table-scroll"><table className="data-table candidate-table">
          <thead><tr><th>Student</th><th>CGPA</th><th>Domain / specialisation</th><th>Eligibility</th><th>Application</th><th>Action</th></tr></thead>
          <tbody>{data.content.map((person) => {
            const pending = person.applicationStatus === 'APPLIED';
            const canSelect = person.eligible && pending && !capacityReached && offer.status === 'OPEN';
            const canReject = pending;
            return <tr key={person.studentId}>
              <td><strong>{person.fullName}</strong><small>{person.rollNumber} · {person.email}</small></td>
              <td><strong>{Number(person.cgpa).toFixed(2)}</strong><small>Class of {person.graduationYear}</small></td>
              <td>{person.domain}<small>{person.specialisation}</small></td>
              <td><span className={`eligibility ${person.eligible ? 'yes' : 'no'}`}>{person.eligible ? 'Eligible' : 'Not eligible'}</span>
                {!person.eligible && <small className="reason-text">{person.eligibilityReasons.join('; ')}</small>}</td>
              <td><span className={`status-pill ${person.applicationStatus?.toLowerCase() || 'none'}`}>{statusLabel(person.applicationStatus)}</span>
                {person.appliedAt && <small>Applied {formatDateTime(person.appliedAt)}</small>}
                {person.statement && <small className="application-note">“{person.statement}”</small>}
                {person.resumeUrl && <a className="resume-link" href={person.resumeUrl} target="_blank" rel="noreferrer">Resume ↗</a>}</td>
              <td>{canSelect || canReject ? <div className="action-stack">{canSelect && <button className="button primary small" disabled={busyId === person.applicationId} onClick={() => performAction(person, 'select')}>Select</button>}
                {canReject && <button className="button quiet small" disabled={busyId === person.applicationId} onClick={() => performAction(person, 'reject')}>Decline</button>}</div>
                : <span className="muted">—</span>}</td>
            </tr>;
          })}</tbody>
        </table></div>
        {data.content.length === 0 && <div className="empty-state compact"><h3>No students match these filters</h3><p>Clear one or more filters to broaden the list.</p></div>}
      </div>
      <Pagination page={data.page} totalPages={data.totalPages} totalElements={data.totalElements} onChange={setPage} />
    </>}
  </>;
}
