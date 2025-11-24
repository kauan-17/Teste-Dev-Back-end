import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-receitas-search',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="container">
      <div class="header">
        <div class="title">Receitas boas</div>
      </div>
      <div class="card">
        <div class="form-row">
          <input #dish type="text" placeholder="Digite o prato (ex.: pizza)" style="flex:1" />
          <button (click)="search(dish.value)" class="btn btn-accent">Buscar</button>
        </div>
        <div *ngIf="loading" style="margin-top:12px" class="kpi-sub">Carregando...</div>
        <div *ngIf="error" style="margin-top:12px; color:#dc2626">{{ error }}</div>
        <div *ngIf="receitas?.length" style="margin-top:16px">
          <div class="title" style="font-size:18px">Resultados</div>
          <ul style="margin-top:8px">
            <li *ngFor="let r of receitas" style="margin:6px 0">
              <span>{{ r.title }}</span>
              <a [href]="r.source_url" target="_blank" style="margin-left:8px; color:#2563eb">ver receita</a>
            </li>
          </ul>
        </div>
        <div style="margin-top:16px">
          <a routerLink="/" class="btn btn-outline">Voltar</a>
        </div>
      </div>
    </div>
  `
})
export class ReceitasSearchComponent {
  loading = false;
  error: string | null = null;
  receitas: any[] = [];

  constructor(private http: HttpClient) {}

  search(dish: string) {
    this.error = null;
    this.receitas = [];
    const q = (dish || '').trim();
    if (!q) {
      this.error = "Informe um prato";
      return;
    }
    this.loading = true;
    this.http.get<any>(`http://localhost:8081/api/receitas?dish=${encodeURIComponent(q)}`)
      .subscribe({
        next: resp => {
          this.loading = false;
          this.receitas = Array.isArray(resp?.recipes) ? resp.recipes : [];
        },
        error: err => {
          this.loading = false;
          this.error = err?.error?.message || 'Falha ao buscar receitas';
        }
      });
  }
}
