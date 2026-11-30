const { useState, useEffect } = React;

const TEAM = [
  { name: 'Harshpreet', role: 'Core Algorithm', color: 'primary' },
  { name: 'Bhawni', role: 'Database and JDBC', color: 'teal' },
  { name: 'Manya', role: 'Servlets and Integration', color: 'amber' },
  { name: 'Priyanshi', role: 'Frontend and Testing', color: 'pink' },
];

async function api(url, data) {
  const options = data
    ? {
        method: 'POST',
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
        body: new URLSearchParams(data),
      }
    : {};
  const res = await fetch(url, options);
  const json = await res.json();
  if (!res.ok) throw new Error(json.error);
  return json;
}

function useTheme() {
  const [theme, setTheme] = useState(document.documentElement.dataset.theme);
  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    localStorage.setItem('theme', theme);
  }, [theme]);
  return [theme, setTheme];
}

function useRoute() {
  const read = () => location.hash.slice(2) || 'home';
  const [route, setRoute] = useState(read());
  useEffect(() => {
    const onChange = () => setRoute(read());
    addEventListener('hashchange', onChange);
    return () => removeEventListener('hashchange', onChange);
  }, []);
  return route;
}

function CountUp({ to, decimals = 0 }) {
  const [value, setValue] = useState(0);
  useEffect(() => {
    let frame;
    let start;
    const tick = (time) => {
      start = start || time;
      const progress = Math.min((time - start) / 800, 1);
      setValue(to * progress);
      if (progress < 1) frame = requestAnimationFrame(tick);
    };
    frame = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(frame);
  }, [to]);
  return value.toFixed(decimals);
}

function Bits({ value }) {
  return value.split('').map((bit, i) => (
    <span key={i} className={'bit' + bit}>{bit}</span>
  ));
}

function Logo() {
  return (
    <svg width="30" height="30" viewBox="0 0 30 30">
      <path d="M15 8 L8 21 M15 8 L22 21" className="logo-line" />
      <circle cx="15" cy="8" r="5" className="fill-primary" />
      <circle cx="8" cy="21" r="4.5" className="fill-teal" />
      <circle cx="22" cy="21" r="4.5" className="fill-amber" />
    </svg>
  );
}

function Navbar({ route, user, theme, setTheme, onLogout }) {
  const links = [
    ['home', 'Home'],
    ['encode', 'Encode'],
    ['decode', 'Decode'],
    ['history', 'History'],
  ];

  return (
    <header className="navbar">
      <a href="#/home" className="brand"><Logo /> Huffman Compressor</a>
      <nav>
        {links.map(([id, label]) => (
          <a key={id} href={'#/' + id} className={route === id ? 'active' : ''}>{label}</a>
        ))}
      </nav>
      <div className="nav-right">
        <button className="icon-btn" title="Switch theme"
          onClick={() => setTheme(theme === 'dark' ? 'light' : 'dark')}>
          {theme === 'dark' ? '☀️' : '🌙'}
        </button>
        {user ? (
          <>
            <span className="user-chip">{user.name}</span>
            <button className="btn ghost small" onClick={onLogout}>Logout</button>
          </>
        ) : (
          <>
            <a className="btn ghost small" href="#/login">Login</a>
            <a className="btn small" href="#/signup">Sign up</a>
          </>
        )}
      </div>
    </header>
  );
}

function Footer() {
  return (
    <footer className="footer">
      <p>Group 16 · {TEAM.map((member) => member.name).join(', ')}</p>
      <p>Guided by Himanshu Sharma · Department of Computer Science and Engineering, Chitkara University, Punjab</p>
    </footer>
  );
}
