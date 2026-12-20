import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { PortfolioContext } from './services/portfolio-context.service';

interface NavItem {
  label: string;
  route: string;
}

interface NavGroup {
  label: string;
  items: NavItem[];
}

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule],
  template: `
    <div class="shell">
      <aside class="sidebar">
        <div class="brand">Portfolio Manager</div>

        <nav class="side-nav">
          @for (group of groups; track group.label) {
            <div class="nav-group">
              <button class="nav-group-toggle" (click)="toggle(group.label)">
                <span>{{ group.label }}</span>
                <span class="chevron" [class.open]="isOpen(group.label)">▾</span>
              </button>
              @if (isOpen(group.label)) {
                <div class="nav-group-items">
                  @for (item of group.items; track item.route) {
                    <a [routerLink]="item.route" routerLinkActive="active">{{ item.label }}</a>
                  }
                </div>
              }
            </div>
          }
        </nav>

        <div class="sidebar-footer">
          <label class="portfolio-picker">
            <span class="picker-label">Portfólio</span>
            <select [ngModel]="ctx.selectedId()" (ngModelChange)="ctx.select($event)">
              @for (p of ctx.portfolios(); track p.id) {
                <option [ngValue]="p.id">{{ p.description }}</option>
              } @empty {
                <option disabled>Nenhum portfólio</option>
              }
            </select>
          </label>
        </div>
      </aside>

      <main class="content">
        <router-outlet />
      </main>
    </div>
  `,
})
export class App {
  readonly ctx = inject(PortfolioContext);

  readonly groups: NavGroup[] = [
    {
      label: 'Carteira',
      items: [
        { label: 'Operações', route: '/transactions' },
        { label: 'Posições', route: '/holdings' },
        { label: 'Proventos', route: '/provents' },
      ],
    },
    {
      label: 'Mercado',
      items: [
        { label: 'Assets', route: '/assets' },
        { label: 'Preços', route: '/prices' },
      ],
    },
    {
      label: 'Cadastros',
      items: [
        { label: 'Portfólios', route: '/portfolios' },
        { label: 'Tipos de asset', route: '/asset-types' },
        { label: 'Tipos de provento', route: '/provent-types' },
      ],
    },
  ];

  private readonly openGroups = signal<Set<string>>(new Set(['Carteira']));

  isOpen(label: string): boolean {
    return this.openGroups().has(label);
  }

  toggle(label: string): void {
    const next = new Set(this.openGroups());
    if (next.has(label)) next.delete(label);
    else next.add(label);
    this.openGroups.set(next);
  }
}
