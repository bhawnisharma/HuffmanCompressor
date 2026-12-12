const LAB_TABS = [
  { id: 'insights', icon: '📊', title: 'Insights', topic: 'Collections · Streams · Lambdas · Generics' },
  { id: 'analyze', icon: '🔬', title: 'Analyzer', topic: 'Interfaces · Polymorphism · Strings' },
  { id: 'batch', icon: '⚡', title: 'Parallel batch', topic: 'Thread pool · Callable · synchronized' },
  { id: 'pipeline', icon: '🔁', title: 'Pipeline', topic: 'wait() · notifyAll() · producer-consumer' },
  { id: 'threads', icon: '🧵', title: 'Thread states', topic: 'NEW → RUNNABLE → BLOCKED → TERMINATED' },
  { id: 'export', icon: '📁', title: 'CSV export', topic: 'File handling · byte streams · try/finally' },
];

function Insights() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => { api('lab?op=insights').then(setData).catch((e) => setError(e.message)); }, []);

  if (error) return <p className="error">{error}</p>;
  if (!data) return <p className="muted">Loading…</p>;
  if (data.count === 0) return <p className="empty">Save a few records first, then come back here.</p>;

  const maxBucket = Math.max(1, ...Object.values(data.buckets));
  return (
    <>
      <div className="grid four">
        <div className="card stat primary"><b><CountUp to={data.count} /></b><span>Saved records</span></div>
        <div className="card stat teal"><b><CountUp to={data.avgSaved} decimals={1} />%</b><span>Average saved</span></div>
        <div className="card stat amber"><b><CountUp to={data.totalOriginal} /></b><span>Total original bits</span></div>
        <div className="card stat pink"><b><CountUp to={data.totalCompressed} /></b><span>Total compressed bits</span></div>
      </div>

      <div className="grid two">
        <div className="card">
          <h3>Best compressions</h3>
          <p className="muted small-text">sorted(Comparator).limit(5)</p>
          {data.top.map((r) => (
            <div className="rank-row" key={r.id}>
              <span className="symbol">#{r.id}</span><span className="grow">{r.text}</span>
              <span className="badge">{r.saved}%</span>
            </div>
          ))}
          {data.next.length > 0 && <p className="muted small-text">skip(5).limit(5) → {data.next.map((r) => '#' + r.id).join(', ')}</p>}
        </div>

        <div className="card">
          <h3>Savings distribution</h3>
          <p className="muted small-text">groupingBy → TreeMap</p>
          {Object.entries(data.buckets).map(([name, n]) => (
            <div className="hbar" key={name}>
              <span>{name}</span>
              <div className="bar slim"><div className="bar-fill" style={{ '--w': (n / maxBucket) * 100 + '%' }} /></div>
              <b>{n}</b>
            </div>
          ))}
        </div>

        <div className="card">
          <h3>Most used words</h3>
          <p className="muted small-text">HashMap → sorted LinkedHashMap</p>
          <div className="chips">
            {data.words.map((w) => <span className="chip" key={w.word}>{w.word} <b>×{w.count}</b></span>)}
          </div>
          <h3 className="mt">Longest texts</h3>
          <p className="muted small-text">PriorityQueue&lt;Pair&gt; min-heap of size 3</p>
          <div className="chips">
            {data.longest.map((l) => <span className="chip" key={l.id}>#{l.id} <b>{l.length} chars</b></span>)}
          </div>
        </div>

        <div className="card">
          <h3>Unique characters</h3>
          <p className="muted small-text">HashSet → TreeSet → Iterator</p>
          <div className="bits-box">{data.chars}</div>
          <h3 className="mt">Generic methods</h3>
          <p className="code">{data.generic}</p>
          <p className="muted small-text">Newest record ids (Deque): {data.recent.join(', ')}</p>
        </div>
      </div>
    </>
  );
}

function Analyzer() {
  const [text, setText] = useState('A man a plan a canal Panama');
  const [out, setOut] = useState(null);
  const [error, setError] = useState('');
  const run = async () => {
    setError('');
    try { setOut(await api('lab', { op: 'analyze', text })); } catch (e) { setError(e.message); setOut(null); }
  };
  return (
    <>
      <div className="card">
        <label htmlFor="an">Text to analyze</label>
        <textarea id="an" value={text} onChange={(e) => setText(e.target.value)} />
        <button className="btn" onClick={run}>Run all analyzers</button>
        {error && <p className="error">{error}</p>}
      </div>
      {out && (
        <div className="card">
          <div className="grid two tight">
            {out.results.map((r) => (
              <div className="mini" key={r.name}>
                <span className="muted small-text">{r.info}</span>
                <b>{r.value}</b>
              </div>
            ))}
          </div>
          <p className="muted small-text mt">StringBuilder.reverse()</p>
          <div className="output">{out.reversed}</div>
          <p className="muted small-text mt">toUpperCase() · length = {out.length}</p>
          <div className="output">{out.upper}</div>
        </div>
      )}
    </>
  );
}

function Batch() {
  const [text, setText] = useState('ABRACADABRA\nhello world\nmississippi\nbanana bandana');
  const [out, setOut] = useState(null);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const run = async () => {
    setError(''); setBusy(true);
    try { setOut(await api('lab', { op: 'batch', text })); } catch (e) { setError(e.message); setOut(null); }
    setBusy(false);
  };
  return (
    <>
      <div className="card">
        <label htmlFor="bt">One text per line (max 12)</label>
        <textarea id="bt" value={text} onChange={(e) => setText(e.target.value)} />
        <button className="btn" disabled={busy} onClick={run}>{busy ? 'Running…' : 'Compress in parallel'}</button>
        {error && <p className="error">{error}</p>}
      </div>
      {out && (
        <div className="card">
          <p><b>{out.jobs.length}</b> jobs on <b>{out.threads}</b> pool threads in <b>{out.elapsedMs} ms</b></p>
          <table>
            <thead><tr><th>Text</th><th>Thread</th><th>Done #</th><th>Bits</th><th>Saved</th><th>Lossless</th></tr></thead>
            <tbody>
              {out.jobs.map((j, i) => (
                <tr key={i}>
                  <td>{j.text}</td><td className="code">{j.thread}</td><td>{j.finishedAs}</td>
                  <td>{j.originalBits} → {j.compressedBits}</td>
                  <td><span className="badge">{j.saved}%</span></td><td>{j.lossless ? '✅' : '❌'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}

function Pipeline() {
  const [text, setText] = useState('ABRACADABRA\nhello world\nmississippi\nbanana');
  const [out, setOut] = useState(null);
  const [error, setError] = useState('');
  const run = async () => {
    setError('');
    try { setOut(await api('lab', { op: 'pipeline', text })); } catch (e) { setError(e.message); setOut(null); }
  };
  return (
    <>
      <div className="card">
        <p className="muted">A producer thread puts texts into a buffer of size 2. A consumer thread takes and encodes them.
          They coordinate with <code>wait()</code> and <code>notifyAll()</code>.</p>
        <label htmlFor="pl">One text per line</label>
        <textarea id="pl" value={text} onChange={(e) => setText(e.target.value)} />
        <button className="btn" onClick={run}>Start pipeline</button>
        {error && <p className="error">{error}</p>}
      </div>
      {out && (
        <div className="card">
          {out.log.map((line, i) => (
            <div key={i} className={'log-line ' + (line.startsWith('Producer') ? 'prod' : 'cons')}>{line}</div>
          ))}
        </div>
      )}
    </>
  );
}

function Threads() {
  const [out, setOut] = useState(null);
  const [busy, setBusy] = useState(false);
  const run = async () => {
    setBusy(true);
    try { setOut(await api('lab?op=threads')); } catch (e) { setOut({ steps: [e.message] }); }
    setBusy(false);
  };
  const colour = (s) => ['NEW', 'RUNNABLE', 'BLOCKED', 'WAITING', 'TIMED_WAITING', 'TERMINATED']
    .find((k) => s.includes('-> ' + k)) || '';
  return (
    <>
      <div className="card">
        <p className="muted">Runs real threads on the server and prints each state from <code>Thread.getState()</code>,
          plus a daemon thread with a low priority.</p>
        <button className="btn" disabled={busy} onClick={run}>{busy ? 'Running…' : 'Run lifecycle demo'}</button>
      </div>
      {out && (
        <div className="card timeline">
          {out.steps.map((s, i) => (
            <div key={i} className={'tl-row st-' + colour(s)}><span className="dot" />{s}</div>
          ))}
        </div>
      )}
    </>
  );
}

function ExportCard() {
  return (
    <div className="card">
      <p className="muted">The server writes your saved history to a temporary CSV with <code>BufferedWriter</code>,
        sends it using a <code>FileInputStream</code> byte stream and deletes the temp file in a <code>finally</code> block.</p>
      <a className="btn" href="lab?op=export">Download history.csv</a>
    </div>
  );
}

function Lab() {
  const [tab, setTab] = useState('insights');
  const views = {
    insights: <Insights />, analyze: <Analyzer />, batch: <Batch />,
    pipeline: <Pipeline />, threads: <Threads />, export: <ExportCard />,
  };
  const current = LAB_TABS.find((t) => t.id === tab);
  return (
    <main className="container">
      <span className="pill">Java Lab</span>
      <h1 className="page-title">Under the hood</h1>
      <p className="lead">Six small tools that run real Java on the server. Each one shows a topic from the course.</p>

      <div className="lab-tabs">
        {LAB_TABS.map((t) => (
          <button key={t.id} className={'lab-tab' + (tab === t.id ? ' active' : '')} onClick={() => setTab(t.id)}>
            <span>{t.icon}</span> {t.title}
          </button>
        ))}
      </div>
      <p className="muted topic-line">{current.topic}</p>
      <div key={tab}>{views[tab]}</div>
    </main>
  );
}