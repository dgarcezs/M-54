import { DecimalPipe, DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { AssetService } from '../services/asset.service';
import { HoldingService } from '../services/holding.service';
import { Asset, Holding } from '../models/models';

@Component({
  selector: 'app-holdings-page',
  imports: [DecimalPipe, DatePipe],
  template: `
    <div class="page">
      <div class="header">
        <h1>Posições (Holdings)</h1>
        <button class="btn primary" (click)="recalculate()" [disabled]="recalculating()">
          {{ recalculating() ? 'Recalculando...' : 'Recalcular saldos' }}
        </button>
      </div>

      @if (error()) {
        <p class="error">{{ error() }}</p>
      }

      @if (loading()) {
        <p>Carregando...</p>
      } @else {
        <table class="table">
          <thead>
            <tr><th>Asset</th><th>Quantidade</th><th>Preço médio</th><th>Custo total</th><th>Atualizado em</th></tr>
          </thead>
          <tbody>
            @for (h of holdings(); track h.assetId) {
              <tr>
                <td>{{ assetLabel(h.assetId) }}</td>
                <td>{{ h.quantity | number:'1.0-8' }}</td>
                <td>{{ h.averagePrice | number:'1.2-8' }}</td>
                <td>{{ h.totalCost | number:'1.2-2' }}</td>
                <td>{{ h.updatedAt | date:'dd/MM/yyyy HH:mm' }}</td>
              </tr>
            } @empty {
              <tr><td colspan="5" class="empty">Nenhuma posição. Registre operações e clique em "Recalcular saldos".</td></tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
  styles: [`
    .page { padding: 1.5rem; max-width: 1000px; margin: 0 auto; }
    .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; }
    .table { width: 100%; border-collapse: collapse; background: #fff; }
    .table th, .table td { text-align: left; padding: .5rem .75rem; border-bottom: 1px solid #eee; }
    .table th { background: #f5f5f5; }
    .btn { padding: .4rem .8rem; border: 1px solid #ccc; border-radius: 4px; background: #fff; cursor: pointer; }
    .btn.primary { background: #1a56db; color: #fff; border-color: #1a56db; }
    .btn.primary:disabled { opacity: .6; cursor: default; }
    .error { color: #b91c1c; }
    .empty { text-align: center; color: #777; padding: 1.5rem; }
  `],
})
export class HoldingsPage implements OnInit {
  private readonly holdingService = inject(HoldingService);
  private readonly assetService = inject(AssetService);

  readonly holdings = signal<Holding[]>([]);
  readonly assets = signal<Asset[]>([]);
  readonly loading = signal(true);
  readonly recalculating = signal(false);
  readonly error = signal<string | null>(null);

  ngOnInit(): void {
    this.assetService.list().subscribe({ next: (a) => this.assets.set(a) });
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.holdingService.list().subscribe({
      next: (holdings) => {
        this.holdings.set(holdings);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Falha ao carregar posições. Verifique se o holding-admin está no ar.');
        this.loading.set(false);
      },
    });
  }

  recalculate(): void {
    this.error.set(null);
    this.recalculating.set(true);
    this.holdingService.recalculate().subscribe({
      next: (holdings) => {
        this.holdings.set(holdings);
        this.recalculating.set(false);
      },
      error: () => {
        this.error.set('Falha ao recalcular saldos.');
        this.recalculating.set(false);
      },
    });
  }

  assetLabel(assetId: number): string {
    const asset = this.assets().find((a) => a.id === assetId);
    return asset ? `${asset.ticker} — ${asset.name}` : `#${assetId}`;
  }
}
