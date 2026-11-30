function Decode() {
  const [records, setRecords] = useState([]);
  const [recordId, setRecordId] = useState('');
  const [bits, setBits] = useState('');
  const [codeTable, setCodeTable] = useState('');
  const [text, setText] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    api('history').then(setRecords).catch(() => {});
  }, []);

  const decode = async () => {
    setError('');
    try {
      const data = recordId ? { recordId } : { bits, codeTable };
      const result = await api('decode', data);
      setText(result.text);
    } catch (err) {
      setError(err.message);
      setText(null);
    }
  };

  return (
    <main className="container">
      <h1 className="page-title">Decode bits</h1>

      <section className="card">
        <label htmlFor="record">Saved record</label>
        <select id="record" value={recordId} onChange={(e) => setRecordId(e.target.value)}>
          <option value="">I will type the bits and code table myself</option>
          {records.map((r) => (
            <option key={r.id} value={r.id}>#{r.id} · {r.text.slice(0, 30)}</option>
          ))}
        </select>

        {!recordId && (
          <>
            <label htmlFor="bits">Encoded bits (only 0 and 1)</label>
            <textarea id="bits" value={bits} onChange={(e) => setBits(e.target.value)}
              placeholder="Example: 01001010110011101001010" />
            <label htmlFor="codes">Code table (one per line, like A=0)</label>
            <textarea id="codes" value={codeTable} onChange={(e) => setCodeTable(e.target.value)}
              placeholder={'A=0\nB=100\nR=101\nC=110\nD=111'} />
          </>
        )}

        <button className="btn" onClick={decode}>Decode</button>
        {error && <p className="error">{error}</p>}
      </section>

      {text !== null && (
        <section className="card">
          <h2>Original text</h2>
          <pre className="output">{text}</pre>
        </section>
      )}
    </main>
  );
}
