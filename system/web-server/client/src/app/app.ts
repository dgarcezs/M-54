import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <nav class="nav">
      <span class="brand">Portfolio Manager</span>
      <a routerLink="/assets" routerLinkActive="active">Assets</a>
      <a routerLink="/transactions" routerLinkActive="active">Operações</a>
      <a routerLink="/holdings" routerLinkActive="active">Posições</a>
    </nav>
    <main>
      <router-outlet />
    </main>
  `,
  styles: [`
    .nav {
      display: flex;
      align-items: center;
      gap: 1.5rem;
      padding: 0.75rem 1.5rem;
      background: #111827;
      color: #fff;
    }
    .brand { font-weight: 700; margin-right: 1rem; }
    .nav a { color: #d1d5db; text-decoration: none; }
    .nav a.active, .nav a:hover { color: #fff; }
    main { min-height: calc(100vh - 49px); }
  `],
})
export class App {}
