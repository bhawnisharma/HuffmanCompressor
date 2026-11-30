const STEPS = [
  { title: 'Count', text: 'Count how many times every character appears in the text.', color: 'primary' },
  { title: 'Build the tree', text: 'A PriorityQueue keeps merging the two rarest nodes until only the root is left.', color: 'teal' },
  { title: 'Read the codes', text: 'Left edge is 0 and right edge is 1. Common letters sit near the top, so their codes are short.', color: 'amber' },
];

function Home({ user }) {
  return (
    <>
      <section className="container hero">
        <div>
          <span className="pill">Chitkara University · CSE Project</span>
          <h1>Compress text. <span className="gradient-text">Lose nothing.</span></h1>
          <p className="lead">
            Huffman coding gives short codes to the letters you use most and long codes to the rare ones.
            Type any text, see its codes, save the result and decode it back whenever you like.
          </p>
          <div className="row">
            <a className="btn big" href={user ? '#/encode' : '#/signup'}>
              {user ? 'Start encoding' : 'Get started'}
            </a>
            {!user && <a className="btn ghost big" href="#/login">I have an account</a>}
          </div>
          <div className="mini-stats">
            <div><b>88 → 23</b><span>bits for ABRACADABRA</span></div>
            <div><b>73.9%</b><span>space saved</span></div>
            <div><b>3.83x</b><span>smaller</span></div>
          </div>
        </div>
        <TreeArt />
      </section>

      <section className="container">
        <h2 className="section-title">How it works</h2>
        <div className="grid three">
          {STEPS.map((step, i) => (
            <div key={step.title} className="card">
              <span className={'step-no ' + step.color}>{i + 1}</span>
              <h3>{step.title}</h3>
              <p className="muted">{step.text}</p>
            </div>
          ))}
        </div>
      </section>

      <section className="container">
        <h2 className="section-title">Meet the team</h2>
        <div className="grid four">
          {TEAM.map((member) => (
            <div key={member.name} className="card team-card">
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
