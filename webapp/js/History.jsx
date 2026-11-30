function HistoryPage() {
  const [records, setRecords] = useState(null);
  const [open, setOpen] = useState(null);
  const [error, setError] = useState('');

  const load = () => api('history').then(setRecords).catch((err) => setError(err.message));

  useEffect(() => { load(); }, []);

  const view = (id) => api('record?id=' + id).then(setOpen);

  const remove = async (id) => {
    if (!confirm('Delete record #' + id + '?')) return;
    await api('delete', { id });
    load();
  };

  return (
    <main className="container">
      <h1 className="page-title">Saved records</h1>
      {error && <p className="error">{error}</p>}

      <section className="card">
        {records && records.length === 0 && (
          <p className="empty">No saved records yet. <a href="#/encode">Encode something</a> and press Save.</p>
        )}

        {records && records.length > 0 && (
          <table>
            <thead>
              <tr>
                <th>ID</th><th>Text</th><th>Original</th><th>Compressed</th>
                <th>Saved</th><th>Date</th><th></th>
              </tr>
            </thead>
            <tbody>
              {records.map((r) => (
                <tr key={r.id}>
                  <td>#{r.id}</td>
                  <td>{r.text.length > 30 ? r.text.slice(0, 30) + '...' : r.text}</td>
                  <td>{r.originalBits}</td>
                  <td>{r.compressedBits}</td>
                  <td><span className="badge">{r.savedPercent}%</span></td>
                  <td>{r.createdAt}</td>
                  <td className="actions">
                    <button className="btn small" onClick={() => view(r.id)}>View</button>
                    <button className="btn small danger" onClick={() => remove(r.id)}>Delete</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>

      {open && (
        <div className="modal-bg" onClick={() => setOpen(null)}>
          <div className="card modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-head">
              <h2>Record #{open.id}</h2>
              <button className="icon-btn" onClick={() => setOpen(null)}>✕</button>
            </div>
            <p className="muted">{open.createdAt}</p>
            <pre className="output">{open.text}</pre>
            <RecordView record={open} />
          </div>
        </div>
      )}
    </main>
  );
}
