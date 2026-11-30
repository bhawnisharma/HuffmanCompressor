function App() {
  const [theme, setTheme] = useTheme();
  const route = useRoute();
  const [user, setUser] = useState(undefined);

  useEffect(() => {
    api('login').then(setUser).catch(() => setUser(null));
  }, []);

  useEffect(() => { window.scrollTo(0, 0); }, [route]);

  const onAuth = (loggedIn) => {
    setUser(loggedIn);
    location.hash = '#/encode';
  };

  const logout = async () => {
    await api('logout', {});
    setUser(null);
    location.hash = '#/home';
  };

  if (user === undefined) return null;

  const loginPage = <AuthPage mode="login" onAuth={onAuth} />;
  const privatePages = { encode: <Encode />, decode: <Decode />, history: <HistoryPage /> };

  let page = <Home user={user} />;
  if (route === 'login') page = loginPage;
  if (route === 'signup') page = <AuthPage mode="signup" onAuth={onAuth} />;
  if (privatePages[route]) page = user ? privatePages[route] : loginPage;

  return (
    <>
      <Navbar route={route} user={user} theme={theme} setTheme={setTheme} onLogout={logout} />
      {page}
      <Footer />
    </>
  );
}

ReactDOM.createRoot(document.getElementById('root')).render(<App />);
