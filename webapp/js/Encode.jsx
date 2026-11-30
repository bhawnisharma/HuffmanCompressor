function Encode() {
  const [text, setText] = useState('');
  const [result, setResult] = useState(null);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  const encode = async () => {
    setError('');
    setMessage('');
    try {
      setResult(await api('encode', { text }));
    } catch (err) {
      setError(err.message);
      setResult(null);
    }
  };

  const save = async () => {
    try {
      const saved = await api('encode', { text, action: 'save' });
      setMessage('Saved as record #' + saved.id);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <main className="container">
      <h1 className="page-title">Encode text</h1>

      <section className="card">
        <label htmlFor="text">Your text</label>
        <textarea id="text" value={text} onChange={(e) => setText(e.target.value)}
          placeholder="Example: ABRACADABRA" />
        <div className="row">
          <button className="btn" onClick={encode}>Encode</button>
          <button className="btn ghost" onClick={() => setText('ABRACADABRA')}>Try an example</button>
        </div>
        {error && <p className="error">{error}</p>}
      </section>

      {result && (
        <>
          <RecordView record={result} />
          <div className="row save-row">
            <button className="btn" onClick={save}>Save record</button>
            {message && <span className="success">{message}</span>}
          </div>
        </>
      )}
    </main>
  );
}
