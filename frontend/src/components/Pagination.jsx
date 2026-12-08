export default function Pagination({ page, totalPages, totalElements, onChange }) {
  if (!totalPages) return <div className="table-foot">No matching records</div>;
  return <div className="pagination">
    <span>{totalElements} record{totalElements === 1 ? '' : 's'} · page {page + 1} of {totalPages}</span>
    <div className="pagination-actions">
      <button className="button quiet small" disabled={page === 0} onClick={() => onChange(page - 1)}>Previous</button>
      <button className="button quiet small" disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>Next</button>
    </div>
  </div>;
}
