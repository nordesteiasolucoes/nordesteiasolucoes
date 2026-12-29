export type Severity = 'LOW' | 'MEDIUM' | 'HIGH';
export type RiskStatus = 'OPEN' | 'MITIGATED';
export interface Risk { id: string; title: string; severity: Severity; status: RiskStatus; }
export function metrics(rows: readonly Risk[]) {
  return { total: rows.length, open: rows.filter(r => r.status === 'OPEN').length,
    highOpen: rows.filter(r => r.severity === 'HIGH' && r.status === 'OPEN').length,
    mitigated: rows.filter(r => r.status === 'MITIGATED').length };
}
export function filterRisks(rows: readonly Risk[], query: string, severity: Severity | 'ALL') {
  const text = query.trim().toLocaleLowerCase('en');
  return rows.filter(row => (severity === 'ALL' || row.severity === severity) && row.title.toLocaleLowerCase('en').includes(text));
}
