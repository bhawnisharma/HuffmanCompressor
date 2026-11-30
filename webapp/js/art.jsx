function TreeArt() {
  const edges = [
    [202, 40, 120, 120, '0'], [202, 40, 285, 120, '1'],
    [285, 120, 200, 200, '0'], [285, 120, 370, 200, '1'],
    [200, 200, 150, 285, '0'], [200, 200, 250, 285, '1'],
    [370, 200, 330, 285, '0'], [370, 200, 410, 285, '1'],
  ];
  const nodes = [
    [202, 40, '11', 'fill-primary'],
    [120, 120, 'A', 'fill-teal'], [285, 120, '6', 'fill-primary'],
    [200, 200, '4', 'fill-primary'], [370, 200, '2', 'fill-primary'],
    [150, 285, 'B', 'fill-amber'], [250, 285, 'R', 'fill-pink'],
    [330, 285, 'C', 'fill-amber'], [410, 285, 'D', 'fill-pink'],
  ];

  return (
    <svg className="art float" viewBox="0 0 440 330" role="img" aria-label="Huffman tree for ABRACADABRA">
      {edges.map(([x1, y1, x2, y2, bit], i) => (
        <g key={i}>
          <line className="edge" x1={x1} y1={y1} x2={x2} y2={y2} />
          <text className="edge-bit" x={(x1 + x2) / 2 + (x2 < x1 ? -12 : 12)} y={(y1 + y2) / 2}>{bit}</text>
        </g>
      ))}
      {nodes.map(([x, y, label, color], i) => (
        <g key={i}>
          <circle className={color} cx={x} cy={y} r="22" />
          <text className="node-text" x={x} y={y + 5}>{label}</text>
        </g>
      ))}
    </svg>
  );
}

function CompressArt() {
  return (
    <svg className="art float" viewBox="0 0 360 200" role="img" aria-label="A big file shrinking into a small file">
      <rect className="doc-big" x="20" y="30" width="110" height="140" rx="12" />
      {[60, 80, 100, 120, 140].map((y) => (
        <rect key={y} className="doc-line" x="38" y={y} width="74" height="8" rx="4" />
      ))}
      <path className="arrow" d="M150 100 H208 M196 88 L210 100 L196 112" />
      <rect className="doc-small" x="235" y="65" width="70" height="70" rx="10" />
      {[85, 100, 115].map((y) => (
        <rect key={y} className="doc-line dark" x="248" y={y} width="44" height="7" rx="3.5" />
      ))}
      <text className="art-label" x="75" y="192">88 bits</text>
      <text className="art-label" x="270" y="192">23 bits</text>
    </svg>
  );
}
