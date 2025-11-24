import { Component, inject, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormsModule, Validators } from '@angular/forms';
import { ChamadosService, DashboardResponse } from '../../services/chamados.service';
import { NgApexchartsModule } from 'ng-apexcharts';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule, NgApexchartsModule, RouterModule],
  template: `
    <div class="container">
      <div class="header">
        <div class="title">Dashboard de Chamados</div>
        <form class="filters" [formGroup]="form" (ngSubmit)="load()">
          <select formControlName="month">
            <option *ngFor="let m of months" [value]="m.value">{{ m.label }}</option>
          </select>
          <input type="number" formControlName="year" />
          <button type="submit">Carregar</button>
          <button type="button" class="btn-accent" (click)="openCreate()">Novo Ticket</button>
        </form>
      </div>
      <div *ngIf="errorMsg" class="alert alert-danger">{{ errorMsg }}</div>

      <div class="kpi-grid">
        <div class="kpi-card kpi-total">
          <div class="kpi-title">Total de Tickets</div>
          <div class="kpi-value">{{ totalTickets }}</div>
          <div class="kpi-sub">Clientes: {{ clientesCount }} • Módulos: {{ modulosCount }}</div>
        </div>
        <div class="kpi-card kpi-open">
          <div class="kpi-title">Abertos</div>
          <div class="kpi-value">{{ openTickets }}</div>
          <div class="kpi-sub">Em andamento</div>
        </div>
        <div class="kpi-card kpi-closed">
          <div class="kpi-title">Resolvidos</div>
          <div class="kpi-value">{{ closedTickets }}</div>
          <div class="kpi-sub">Fechados no período</div>
        </div>
        <div class="kpi-card kpi-avg">
          <div class="kpi-title">Tempo médio</div>
          <div class="kpi-value">{{ avgResolutionDays }}d</div>
          <div class="kpi-sub">Entre abertura e encerramento</div>
        </div>
      </div>

      <div class="grid">
        <div class="card">
          <h3>Chamados por Cliente</h3>
          <apx-chart [series]="clientSeries" [chart]="{ type: 'donut' }" [labels]="clientLabels" [colors]="clientColors" [legend]="{ position: 'right' }"></apx-chart>
        </div>
        <div class="card">
          <h3>Chamados por Módulo</h3>
          <apx-chart [series]="moduleSeries" [chart]="{ type: 'donut' }" [labels]="moduleLabels" [colors]="moduleColors" [legend]="{ position: 'right' }"></apx-chart>
        </div>
      </div>

      <div class="table card">
        <div class="table-actions">
          <h3>Lista de Tickets</h3>
          <input class="search" type="text" placeholder="Buscar por título ou cliente" [(ngModel)]="query" />
        </div>
        <table>
          <thead>
            <tr>
              <th (click)="sortBy('codigo')">Código</th>
              <th (click)="sortBy('titulo')">Título</th>
              <th (click)="sortBy('cliente')">Cliente</th>
              <th (click)="sortBy('dataAbertura')">Abertura</th>
              <th (click)="sortBy('dataEncerramento')">Encerramento</th>
              <th (click)="sortBy('modulo')">Módulo</th>
            </tr>
          </thead>
          <tbody>
            <tr *ngFor="let t of pagedTickets()">
              <td>{{ t.codigo }}</td>
              <td>{{ t.titulo }}</td>
              <td><span [ngClass]="'badge badge-client-' + clientColorIndex(t.cliente)">{{ t.cliente }}</span></td>
              <td>{{ t.dataAbertura | date:'dd/MM/yyyy' }}</td>
              <td>{{ t.dataEncerramento ? (t.dataEncerramento | date:'dd/MM/yyyy') : '-' }}</td>
              <td><span [ngClass]="'badge badge-module-' + moduleColorIndex(t.modulo)">{{ t.modulo }}</span></td>
            </tr>
          </tbody>
        </table>
        <div class="table-actions">
          <div style="display:flex; align-items:center; gap:12px">
            <a routerLink="/" style="padding:8px 12px; border-radius:6px; background:#e5e7eb; color:#111; text-decoration:none">Voltar</a>
            <div>
              Página {{ page + 1 }} de {{ totalPages() }}
            </div>
          </div>
          <div>
            <button class="btn-outline" (click)="prevPage()" [disabled]="page===0">Anterior</button>
            <button class="btn-outline" (click)="nextPage()" [disabled]="page+1>=totalPages()">Próxima</button>
          </div>
        </div>
      </div>

      <div *ngIf="showCreate" class="modal-backdrop">
        <div class="modal">
          <div class="modal-header">
            <div class="title">Novo Ticket</div>
            <button class="btn-outline" (click)="closeCreate()">Fechar</button>
          </div>
          <div class="modal-body">
            <div *ngIf="errorMsg" class="alert alert-danger">{{ errorMsg }}</div>
            <form class="form-grid" [formGroup]="createForm" (ngSubmit)="submitCreate()">
              <div class="full field">
                <label for="codigo">Código</label>
                <input id="codigo" name="codigo" type="text" formControlName="codigo" />
              </div>
              <div class="full field">
                <label for="titulo">Título</label>
                <input id="titulo" name="titulo" type="text" formControlName="titulo" />
                <div class="field-error" *ngIf="createForm.get('titulo')?.invalid && createForm.get('titulo')?.touched">Obrigatório</div>
              </div>
              <div class="field">
                <label for="cliente">Cliente (ID)</label>
                <input id="cliente" name="cliente" type="number" formControlName="cliente" />
                <div class="field-error" *ngIf="createForm.get('cliente')?.invalid && createForm.get('cliente')?.touched">Obrigatório</div>
              </div>
              <div class="field">
                <label for="modulo">Módulo (ID)</label>
                <input id="modulo" name="modulo" type="number" formControlName="modulo" />
                <div class="field-error" *ngIf="createForm.get('modulo')?.invalid && createForm.get('modulo')?.touched">Obrigatório</div>
              </div>
              <div class="field">
                <label for="dataAbertura">Data de Abertura</label>
                <input id="dataAbertura" name="dataAbertura" type="date" formControlName="dataAbertura" />
                <div class="field-error" *ngIf="createForm.get('dataAbertura')?.invalid && createForm.get('dataAbertura')?.touched">Obrigatório</div>
              </div>
              <div class="field">
                <label for="dataEncerramento">Data de Encerramento</label>
                <input id="dataEncerramento" name="dataEncerramento" type="date" formControlName="dataEncerramento" />
              </div>
              <div class="full" style="display:flex; justify-content:flex-end; gap:10px; margin-top:8px">
                <button type="button" class="btn-outline" (click)="closeCreate()">Cancelar</button>
                <button type="submit" [disabled]="createForm.invalid">Salvar</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [
    ``
  ]
})
export class HomeComponent implements OnInit {
  private fb = inject(FormBuilder);
  private svc = inject(ChamadosService);

  months = [
    { value: 1, label: 'Janeiro' }, { value: 2, label: 'Fevereiro' }, { value: 3, label: 'Março' },
    { value: 4, label: 'Abril' }, { value: 5, label: 'Maio' }, { value: 6, label: 'Junho' },
    { value: 7, label: 'Julho' }, { value: 8, label: 'Agosto' }, { value: 9, label: 'Setembro' },
    { value: 10, label: 'Outubro' }, { value: 11, label: 'Novembro' }, { value: 12, label: 'Dezembro' }
  ];

  form = this.fb.group({
    month: new Date().getMonth() + 1,
    year: new Date().getFullYear()
  });

  data?: DashboardResponse;
  clientLabels: string[] = [];
  clientSeries: number[] = [];
  moduleLabels: string[] = [];
  moduleSeries: number[] = [];
  clientColors: string[] = ['#10B981', '#F59E0B', '#7C3AED', '#EF4444', '#14B8A6', '#A3E635'];
  moduleColors: string[] = ['#F59E0B', '#10B981', '#7C3AED', '#A3E635', '#EF4444', '#14B8A6'];

  totalTickets = 0;
  openTickets = 0;
  closedTickets = 0;
  clientesCount = 0;
  modulosCount = 0;
  avgResolutionDays = 0;

  query = '';
  page = 0;
  pageSize = 8;
  sortField: keyof any = 'dataAbertura';
  sortDir: 'asc' | 'desc' = 'desc';

  showCreate = false;
  errorMsg = '';
  createForm = this.fb.group({
    codigo: [''],
    titulo: ['', Validators.required],
    cliente: ['', Validators.required],
    modulo: ['', Validators.required],
    dataAbertura: ['', Validators.required],
    dataEncerramento: ['']
  });

  load() {
    const v = this.form.value as { month: number; year: number };
    this.svc.getDashboard(v.month, v.year).subscribe({
      next: (res) => {
        this.data = res;
        this.clientLabels = [];
        this.clientSeries = [];
        for (let i = 0; i < res.byClient.length; i++) {
          const x = res.byClient[i];
          this.clientLabels.push(x.cliente);
          this.clientSeries.push(x.total);
        }
        this.moduleLabels = [];
        this.moduleSeries = [];
        for (let i = 0; i < res.byModule.length; i++) {
          const x = res.byModule[i];
          this.moduleLabels.push(x.modulo);
          this.moduleSeries.push(x.total);
        }
        this.totalTickets = res.tickets.length;
        let closed = 0;
        let sumDays = 0;
        let countDays = 0;
        for (let i = 0; i < res.tickets.length; i++) {
          const t = res.tickets[i];
          if (t.dataEncerramento) {
            closed++;
            const a = new Date(t.dataAbertura).getTime();
            const b = new Date(t.dataEncerramento as string).getTime();
            const days = Math.max(0, Math.round((b - a) / (1000 * 60 * 60 * 24)));
            sumDays += days;
            countDays++;
          }
        }
        this.closedTickets = closed;
        this.openTickets = this.totalTickets - this.closedTickets;
        this.clientesCount = res.byClient.length;
        this.modulosCount = res.byModule.length;
        this.avgResolutionDays = countDays ? Math.round(sumDays / countDays) : 0;
        this.page = 0;
        this.errorMsg = this.totalTickets ? '' : `Nenhum dado para ${String(v.month).padStart(2,'0')}/${v.year}.`;
      },
      error: (err) => {
        const msg = err?.status === 0
          ? 'Servidor indisponível. Verifique se a API está rodando em http://localhost:8080.'
          : (err?.error?.message || err?.message || 'Falha ao carregar o dashboard');
        this.errorMsg = msg;
      }
    });
  }

  filteredTickets() {
    const list = this.data?.tickets || [];
    const q = this.query.toLowerCase().trim();
    const filtered = q ? list.filter(t => (
      (t.titulo || '').toLowerCase().includes(q) || (t.cliente || '').toLowerCase().includes(q)
    )) : list;
    const sorted = [...filtered].sort((a: any, b: any) => {
      const av = a[this.sortField];
      const bv = b[this.sortField];
      if (av == null && bv != null) return this.sortDir === 'asc' ? -1 : 1;
      if (av != null && bv == null) return this.sortDir === 'asc' ? 1 : -1;
      if (av == null && bv == null) return 0;
      const aa = typeof av === 'string' ? av : new Date(av).getTime();
      const bb = typeof bv === 'string' ? bv : new Date(bv).getTime();
      if (aa < bb) return this.sortDir === 'asc' ? -1 : 1;
      if (aa > bb) return this.sortDir === 'asc' ? 1 : -1;
      return 0;
    });
    return sorted;
  }

  pagedTickets() {
    const start = this.page * this.pageSize;
    return this.filteredTickets().slice(start, start + this.pageSize);
  }

  totalPages() {
    const len = this.filteredTickets().length;
    return Math.max(1, Math.ceil(len / this.pageSize));
  }

  prevPage() { if (this.page > 0) this.page--; }
  nextPage() { if (this.page + 1 < this.totalPages()) this.page++; }

  sortBy(field: keyof any) {
    if (this.sortField === field) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortDir = 'asc';
    }
    this.page = 0;
  }

  openCreate() { this.showCreate = true; }
  closeCreate() { this.showCreate = false; this.errorMsg = ''; }
  submitCreate() {
    if (this.createForm.invalid) {
      this.createForm.markAllAsTouched();
      return;
    }
    const f = this.createForm.value as any;
    const payload = {
      codigo: f.codigo,
      titulo: f.titulo,
      codCliente: f.cliente != null ? Number(f.cliente) : null,
      codModulo: f.modulo != null ? Number(f.modulo) : null,
      dataAbertura: f.dataAbertura,
      dataEncerramento: f.dataEncerramento || null
    } as any;
    this.svc.createTicket(payload).subscribe({
      next: () => {
        this.closeCreate();
        this.load();
      },
      error: (err) => {
        const msg = err?.status === 0
          ? 'Servidor indisponível. Verifique se a API está rodando em http://localhost:8080.'
          : (err?.error?.message || err?.message || 'Falha ao salvar o ticket');
        this.errorMsg = msg;
      }
    });
  }

  ngOnInit() {
    const now = new Date();
    this.form.patchValue({ month: now.getMonth() + 1, year: now.getFullYear() });
    this.load();
  }
  clientColorIndex(name: string): number {
    const i = this.clientLabels.indexOf(name);
    return i >= 0 ? (i % this.clientColors.length) : 0;
  }
  moduleColorIndex(name: string): number {
    const i = this.moduleLabels.indexOf(name);
    return i >= 0 ? (i % this.moduleColors.length) : 0;
  }
}