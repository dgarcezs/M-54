import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { AssetService } from '../services/asset.service';
import { HoldingService } from '../services/holding.service';
import { PortfolioContext } from '../services/portfolio-context.service';
import { Asset, Holding } from '../models/models';

@Component({
  selector: 'app-holdings-page',
  imports: [DecimalPipe, DatePipe],
  template: `
    <div class="page">
      <div class="header">
        <h1>Posições (Holdings)</h1>
        <span class="hint">Saldo diário por ativo, valorizado com o PU do dia</span>
      </div>

      @if (error()) {
        <p class="error">{{ error() }}</p>
      }

      @if (loading()) {
        <p>Carregando...</p>
      } @else {
        <table class="table">
          <thead>
            <tr><th>Data</th><th>Asset</th><th>Quantidade</th><th>Preço médio</th><th>PU do dia</th><th>Valor de mercado</th><th>Custo</th></tr>
          </thead>
          <tbody>
            @for (h of holdings(); track h.id) {
              <tr>
                <td>{{ h.holdingDate | date:'dd/MM/yyyy' }}</td>
                <td>{{ assetLabel(h.assetId) }}</td>
                <td>{{ h.quantity | number:'1.0-8' }}</td>
                <td>{{ h.averagePrice | number:'1.2-8' }}</td>
                <td>{{ h.unitPrice != null ? (h.unitPrice | number:'1.2-8') : '—' }}</td>
                <td>{{ h.totalValue != null ? (h.totalValue | number:'1.2-2') : '—' }}</td>
                <td>{{ h.totalCost | number:'1.2-2' }}</td>
              </tr>
            } @empty {
              <tr><td colspan="7" class="empty">Nenhuma posição neste portfólio. Registre operações na aba "Operações".</td></tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
})
export class HoldingsPage implements OnInit {
  private readonly holdingService = inject(HoldingService);
  private readonly assetService = inject(AssetService);
  private readonly ctx = inject(PortfolioContext);

  readonly holdings = signal<Holding[]>([]);
  readonly assets = signal<Asset[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);

  constructor() {
    effect(() => {
      this.ctx.selectedId();
      this.load();
    });
  }

  ngOnInit(): void {
    this.assetService.list().subscribe({ next: (a) => this.assets.set(a) });
  }

  load(): void {
    this.loading.set(true);
    this.holdingService.list(this.ctx.selectedId() ?? undefined).subscribe({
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

  assetLabel(assetId: number): string {
    const asset = this.assets().find((a) => a.id === assetId);
    return asset ? `${asset.ticker} — ${asset.name}` : `#${assetId}`;
  }
}
