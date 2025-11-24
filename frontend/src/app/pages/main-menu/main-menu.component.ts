import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-main-menu',
  standalone: true,
  imports: [CommonModule, RouterModule],
  template: `
    <div class="container">
      <div class="header">
        <div class="title">Tela Principal</div>
      </div>
      <div class="card center">
        <p>Escolha o problema:</p>
        <div class="buttons" style="margin-top:16px">
          <a routerLink="/chamados" class="btn btn-accent">Chamados de Suporte</a>
          <a routerLink="/receitas" class="btn btn-outline">Receitas boas</a>
        </div>
      </div>
      <div class="grid">
        <div class="card">
          <h3>Sobre</h3>
          <p>Support Dashboard — gerenciamento de chamados e consulta de receitas gastronômicas.</p>
          <p>Use os botões acima para acessar os fluxos principais.</p>
        </div>
        <div class="card">
          <h3>Recursos</h3>
          <ul style="margin:8px 0 0 18px; padding:0">
            <li>Chamados: visualizar métricas, listar tickets, criar novo.</li>
            <li>Receitas boas: buscar receitas por prato e abrir fonte.</li>
          </ul>
        </div>
        <div class="card">
          <h3>Ajuda</h3>
          <p>Suporte: <a href="mailto:kauan17neves@gmail.com">kauan17neves@gmail.com</a></p>
          <p>Versão: 1.0</p>
        </div>
        <div class="card">
          <h3>Dicas</h3>
          <ul style="margin:8px 0 0 18px; padding:0">
            <li>API de chamados: http://localhost:8080</li>
            <li>Microserviço de receitas: http://localhost:8081</li>
          </ul>
        </div>
      </div>
    </div>
  `
})
export class MainMenuComponent {}
