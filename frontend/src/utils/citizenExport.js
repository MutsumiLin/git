// Export only already loaded rows; this never queries other accounts or pages.
export function csvText(rows) {
  return '\uFEFF' + rows.map(row => row.map(value => {
    let text = value == null ? '' : String(value)
    // Spreadsheet formula protection applies to text, while numeric deltas stay numeric.
    if (typeof value === 'string' && /^[\s]*[=+\-@]/.test(text)) text = "'" + text
    return '"' + text.replaceAll('"', '""') + '"'
  }).join(',')).join('\r\n') + '\r\n'
}
export function downloadCsv(name, rows) {
  const url = URL.createObjectURL(new Blob([csvText(rows)], { type: 'text/csv;charset=utf-8' }))
  const a = document.createElement('a'); a.href = url; a.download = name
  document.body.append(a); a.click(); a.remove()
  setTimeout(() => URL.revokeObjectURL(url), 1000)
}
