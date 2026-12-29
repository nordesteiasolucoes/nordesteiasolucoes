import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { filterRisks, metrics, Risk, Severity } from './risk-metrics';

interface Scope { tenant: string; canWrite: boolean; }
@Component({selector:'app-root',standalone:true,imports:[FormsModule],templateUrl:'./workbench.component.html'})
export class WorkbenchComponent {
  private readonly http = inject(HttpClient);
  private headers: HttpHeaders | null = null;
  private epoch = 0;
  username = 'alpha-viewer';
  password = '';
  title = '';
  newSeverity: Severity = 'MEDIUM';
  readonly rows = signal<Risk[]>([]);
  readonly scope = signal<Scope | null>(null);
  readonly query = signal('');
  readonly severity = signal<Severity | 'ALL'>('ALL');
  readonly busy = signal(false);
  readonly error = signal('');
  readonly stats = computed(() => metrics(this.rows()));
  readonly visible = computed(() => filterRisks(this.rows(), this.query(), this.severity()));

  async connect() {
    if (this.busy()) return;
    const credentials = this.username + ':' + this.password;
    this.disconnect();
    const generation = this.epoch;
    this.busy.set(true);
    try {
      const headers = new HttpHeaders({Authorization: 'Basic ' + btoa(credentials)});
      const scope = await firstValueFrom(this.http.get<Scope>('/api/session', {headers}));
      const rows = await firstValueFrom(this.http.get<Risk[]>('/api/risks', {headers}));
      if (generation !== this.epoch) return;
      this.headers = headers;
      this.scope.set(scope); this.rows.set(rows);
    } catch { if (generation === this.epoch) this.error.set('Unable to connect. Verify the local API and lab credentials.'); }
    finally { if (generation === this.epoch) { this.password = ''; this.busy.set(false); } }
  }
  disconnect() {
    this.epoch++; this.headers = null; this.password = ''; this.scope.set(null); this.rows.set([]);
    this.title = ''; this.query.set(''); this.severity.set('ALL'); this.error.set(''); this.busy.set(false);
  }
  async create() {
    if (!this.headers || !this.scope()?.canWrite || !this.title.trim() || this.busy()) return;
    const generation = this.epoch, headers = this.headers;
    this.busy.set(true); this.error.set('');
    try {
      const row = await firstValueFrom(this.http.post<Risk>('/api/risks', {title:this.title.trim(),severity:this.newSeverity}, {headers}));
      if (generation === this.epoch) { this.rows.update(rows => [...rows, row]); this.title = ''; }
    } catch { if (generation === this.epoch) this.error.set('Record was not saved. Check permissions, input and API availability.'); }
    finally { if (generation === this.epoch) this.busy.set(false); }
  }
}
