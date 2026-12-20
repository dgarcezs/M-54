import { Injectable, inject, signal } from '@angular/core';
import { PortfolioService } from './portfolio.service';
import { Portfolio } from '../models/models';

const STORAGE_KEY = 'selectedPortfolioId';

@Injectable({ providedIn: 'root' })
export class PortfolioContext {
  private readonly portfolioService = inject(PortfolioService);

  readonly portfolios = signal<Portfolio[]>([]);
  readonly selectedId = signal<number | null>(this.readStored());
  readonly loaded = signal(false);

  constructor() {
    this.portfolioService.list().subscribe({
      next: (portfolios) => {
        this.portfolios.set(portfolios);
        const stored = this.selectedId();
        const valid = portfolios.some((p) => p.id === stored);
        if (!valid) {
          this.select(portfolios[0]?.id ?? null);
        }
        this.loaded.set(true);
      },
      error: () => this.loaded.set(true),
    });
  }

  select(id: number | null): void {
    this.selectedId.set(id);
    if (id == null) localStorage.removeItem(STORAGE_KEY);
    else localStorage.setItem(STORAGE_KEY, String(id));
  }

  refresh(): void {
    this.portfolioService.list().subscribe({
      next: (portfolios) => {
        this.portfolios.set(portfolios);
        const stored = this.selectedId();
        if (!portfolios.some((p) => p.id === stored)) {
          this.select(portfolios[0]?.id ?? null);
        }
      },
    });
  }

  private readStored(): number | null {
    const raw = localStorage.getItem(STORAGE_KEY);
    const id = raw ? Number(raw) : NaN;
    return Number.isFinite(id) ? id : null;
  }
}
