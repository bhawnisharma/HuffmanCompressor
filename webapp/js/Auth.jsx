function AuthPage({ mode, onAuth }) {
  const isSignup = mode === 'signup';
  const [form, setForm] = useState({ name: '', email: '', password: '' });
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const change = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError('');
    try {
      onAuth(await api(isSignup ? 'signup' : 'login', form));
    } catch (err) {
      setError(err.message);
    }
    setBusy(false);
  };

  return (
    <main className="auth">
      <form className="auth-form" onSubmit={submit}>
        <h1>{isSignup ? 'Create your account' : 'Welcome back'}</h1>
        <p className="muted">
          {isSignup ? 'Sign up to encode, save and decode your text.' : 'Login to see your saved records.'}
        </p>

        {isSignup && (
          <label>Name
            <input name="name" value={form.name} onChange={change} placeholder="Your name" />
          </label>
        )}
        <label>Email
          <input name="email" type="email" value={form.email} onChange={change} placeholder="you@example.com" />
        </label>
        <label>Password
          <input name="password" type={showPassword ? 'text' : 'password'} value={form.password}
            onChange={change} placeholder="At least 6 characters" />
        </label>
        <label className="check">
          <input type="checkbox" checked={showPassword} onChange={() => setShowPassword(!showPassword)} />
          Show password
        </label>

        {error && <p className="error">{error}</p>}
        <button className="btn big" disabled={busy}>
          {busy ? 'Please wait...' : isSignup ? 'Sign up' : 'Login'}
        </button>

        <p className="switch">
          {isSignup
            ? <>Already have an account? <a href="#/login">Login</a></>
            : <>New here? <a href="#/signup">Create an account</a></>}
        </p>
      </form>

      <aside className="auth-side">
        <CompressArt />
        <h2>Smaller text, same meaning</h2>
        <p>
          Huffman Coding Text Compressor shrinks your text with a binary tree and a PriorityQueue,
          and decodes it back without losing a single character.
        </p>
        <p className="made-by">Made by {TEAM.map((member) => member.name).join(', ')}</p>
      </aside>
    </main>
  );
}
