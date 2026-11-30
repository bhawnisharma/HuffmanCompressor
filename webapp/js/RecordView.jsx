function RecordView({ record }) {
  const stats = [
    { label: 'Original bits', value: record.originalBits, color: 'primary' },
    { label: 'Compressed bits', value: record.compressedBits, color: 'teal' },
    { label: 'Space saved', value: record.savedPercent, decimals: 2, suffix: '%', color: 'amber' },
    { label: 'Ratio', value: record.originalBits / record.compressedBits, decimals: 2, color: 'pink' },
  ];

  return (
    <>
      <div className="grid four">
        {stats.map((stat) => (
          <div key={stat.label} className={'card stat ' + stat.color}>
            <b><CountUp to={stat.value} decimals={stat.decimals} />{stat.suffix}</b>
            <span>{stat.label}</span>
          </div>
        ))}
      </div>

      <div className="bar">
        <div className="bar-fill" style={{ '--w': record.savedPercent + '%' }} />
      </div>

      <h3>Code table</h3>
      <table>
        <thead>
          <tr><th>Symbol</th><th>Frequency</th><th>Huffman code</th></tr>
        </thead>
        <tbody>
          {record.codes.map((row) => (
            <tr key={row.symbol}>
              <td><span className="symbol">{row.symbol}</span></td>
              <td>{row.frequency}</td>
              <td className="code"><Bits value={row.code} /></td>
            </tr>
          ))}
        </tbody>
      </table>

      <h3>Encoded bits</h3>
      <div className="bits-box"><Bits value={record.bits} /></div>
    </>
  );
}
