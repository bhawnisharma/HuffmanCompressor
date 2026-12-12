const STEPS = [
  { title: 'Count', text: 'Count how many times every character appears in the text.', color: 'primary' },
  { title: 'Build the tree', text: 'A PriorityQueue keeps merging the two rarest nodes until only the root is left.', color: 'teal' },
  { title: 'Read the codes', text: 'Left edge is 0 and right edge is 1. Common letters sit near the top, so their codes are short.', color: 'amber' },
];

const FEATURES = [
  { icon: '🌳', title: 'Visual code tables', text: 'See every symbol, its frequency and its Huffman code, colour coded bit by bit.' },
  { icon: '🔐', title: 'Secure accounts', text: 'Sign up, log in and keep your own private history of saved compressions.' },
  { icon: '🗄️', title: 'MySQL history', text: 'Every record is stored with JDBC transactions and can be viewed or deleted later.' },
  { icon: '♻️', title: 'Lossless decode', text: 'Paste the bits and the code table to get your exact original text back.' },
  { icon: '🧪', title: 'Java Lab', text: 'Collections, streams, threads, generics and file handling running live on the server.' },
  { icon: '🌗', title: 'Light and dark', text: 'A clean interface that follows your theme and works on phones too.' },
];

const STACK = ['Java 21', 'Servlets', 'JDBC', 'MySQL', 'React', 'Tomcat 10', 'Collections', 'Streams', 'Threads', 'Generics'];

// Small Huffman in the browser, only for the live preview on this page.
function quickHuffman(text) {
  if (!text) return null;
  const freq = {};
  for (const ch of text) freq[ch] = (freq[ch] || 0) + 1;
  let nodes = Object.entries(freq).map(([ch, f]) => ({ ch, f, id: ch }));
  if (nodes.length === 1) nodes[0].code = '0';
  while (nodes.length > 1) {
    nodes.sort((a, b) => a.f - b.f || (a.id < b.id ? -1 : 1));
    const [a, b] = nodes.splice(0, 2);
    nodes.push({ f: a.f + b.f, left: a, right: b, id: a.id + b.id });
  }
  const codes = {};
  const walk = (n, c) => {
    if (n.left) { walk(n.left, c + '0'); walk(n.right, c + '1'); } else codes[n.ch] = c || '0';
  };
  walk(nodes[0], '');
  const bits = [...text].map((ch) => codes[ch]).join('');
  const original = [...text].length * 8;
  const rows = Object.keys(freq).sort((x, y) => freq[y] - freq[x]).map((ch) => ({ ch, f: freq[ch], code: codes[ch] }));
  return { bits, original, compressed: bits.length, saved: (1 - bits.length / original) * 100, rows };
}

function LiveDemo() {
  const [text, setText] = useState('ABRACADABRA');
  const r = quickHuffman(text.slice(0, 120));
  return (
    <div className="card demo glass">
      <div className="demo-head">
        <span className="dots"><i /><i /><i /></span>
        <b>Try it live</b>
        <span className="muted small-text">runs in your browser</span>
      </div>
      <input value={text} maxLength={120} onChange={(e) => setText(e.target.value)} placeholder="Type anything…" />
      {r ? (
        <>
          <div className="demo-stats">
            <div><b>{r.original}</b><span>original bits</span></div>
            <div><b>{r.compressed}</b><span>compressed bits</span></div>
            <div><b>{r.saved.toFixed(1)}%</b><span>saved</span></div>
          </div>
          <div className="bar"><div className="bar-fill" style={{ '--w': Math.max(0, r.saved) + '%' }} /></div>
          <div className="chips">
            {r.rows.slice(0, 8).map((row) => (
              <span className="chip" key={row.ch}>
                <span className="symbol">{row.ch === ' ' ? '␣' : row.ch}</span> <Bits value={row.code} />
              </span>
            ))}
          </div>
        </>
      ) : <p className="empty">Type something to see its codes.</p>}
    </div>
  );
}

function Home({ user }) {
  return (
    <>
      <section className="hero-wrap">
        <div className="blob b1" /><div className="blob b2" />
        <div className="container hero">
          <div>
            <span className="pill"><i className="live-dot" /> Chitkara University · CSE Project</span>
            <h1>Compress text. <span className="gradient-text">Lose nothing.</span></h1>
            <p className="lead">
              Huffman coding gives short codes to the letters you use most and long codes to the rare ones.
              Type any text, see its codes, save the result and decode it back whenever you like.
            </p>
            <div className="row">
              <a className="btn big" href={user ? '#/encode' : '#/signup'}>
                {user ? 'Start encoding' : 'Get started free'} →
              </a>
              {user
                ? <a className="btn ghost big" href="#/lab">Open Java Lab</a>
                : <a className="btn ghost big" href="#/login">I have an account</a>}
            </div>
            <div className="mini-stats">
              <div><b>88 → 23</b><span>bits for ABRACADABRA</span></div>
              <div><b>73.9%</b><span>space saved</span></div>
              <div><b>3.83x</b><span>smaller</span></div>
            </div>
          </div>
          <div className="hero-art">
            <TreeArt />
          </div>
        </div>
      </section>

      <section className="marquee" aria-hidden="true">
        <div className="marquee-track">
          {[...STACK, ...STACK].map((s, i) => <span key={i}>{s}</span>)}
        </div>
      </section>

      <section className="container split">
        <div>
          <span className="eyebrow">Playground</span>
          <h2 className="left-title">See the magic before you sign up</h2>
          <p className="lead">Every letter gets its own code. Type a word and watch the bit count drop as repeated letters get shorter codes.</p>
        </div>
        <LiveDemo />
      </section>

      <section className="container">
        <span className="eyebrow center">Process</span>
        <h2 className="section-title">How it works</h2>
        <div className="grid three">
          {STEPS.map((step, i) => (
            <div key={step.title} className="card feature lift">
              <span className={'step-no ' + step.color}>{i + 1}</span>
              <h3>{step.title}</h3>
              <p className="muted">{step.text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="container">
        <span className="eyebrow center">Features</span>
        <h2 className="section-title">Everything in one place</h2>
        <div className="grid three">
          {FEATURES.map((f) => (
            <div key={f.title} className="card feature lift">
              <span className="f-icon">{f.icon}</span>
              <h3>{f.title}</h3>
              <p className="muted">{f.text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="container">
        <div className="cta">
          <div>
            <h2>Ready to shrink some text?</h2>
            <p>Create a free account and keep every compression in your own history.</p>
          </div>
          <a className="btn light big" href={user ? '#/encode' : '#/signup'}>{user ? 'Open encoder' : 'Create account'}</a>
        </div>
      </section>

      <section className="container">
        <span className="eyebrow center">Group 16</span>
        <h2 className="section-title">Meet the team</h2>
        <div className="grid four">
          {TEAM.map((member) => (
            <div key={member.name} className="card team-card lift">
              <div className={'avatar ' + member.color}>{member.name[0]}</div>
              <h3>{member.name}</h3>
              <p className="muted">{member.role}</p>
            </div>
          ))}
        </div>
        <p className="guide">Guided by <b>Himanshu Sharma</b></p>
      </section>
    </>
  );
}
