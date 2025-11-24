import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-other-placeholder',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="container" style="text-align:center">
      <div class="header">
        <div class="title">Receitas boas</div>
      </div>
      <div class="card">
        <p>Receba um prato e retorne a lista de receitas encontradas.</p>
        <p class="kpi-sub">Tela em desenvolvimento.</p>
        <div style="margin-top:16px">
          <a routerLink="/" class="btn-outline" style="padding:10px 18px; border-radius:10px; text-decoration:none">Voltar</a>
        </div>
      </div>
    </div>
  `
})
export class OtherPlaceholderComponent {}
