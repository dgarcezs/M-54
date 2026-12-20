import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AssetService } from '../services/asset.service';
import { PriceService } from '../services/price.service';
import { Asset, AssetPrice } from '../models/models';

@Component({
  selector: 'app-prices-page',
  imports: [FormsModule, DecimalPipe, DatePipe],
  template: `
    <div class="page">
      <div class="header">
        <h1>Preços (PU diário)</h1>
        <div class="actions">
          <label class="import-date">
            <input type="date" [(ngModel)]="importDate" />
          </label>
          <button class="btn" (click)="importQuotes()" [disabled]="importing()">
            {{ importing() ? 'Importando...' : 'Importar cotações' }}
          </button>
          <button class="btn primary" (click)="startCreate()">Novo preço</button>
        </div>
      </div>

      @if (importMessage()) {
        <p class="hint">{{ importMessage() }}</p>
      }

      @if (formOpen()) {
        <form class="card form" (ngSubmit)="save()">
          <h2>{{ editingId() ? 'Editar preço' : 'Novo preço' }}</h2>
          <div class="grid">
            <label>Asset
              <select name="assetId" [(ngModel)]="form.assetId" required>
                <option [ngValue]="null" disabled>Selecione...</option>
                @for (a of assets(); track a.id) {
                  <option [ngValue]="a.id">{{ a.ticker }} — {{ a.name }}</option>
                }
              </select>
            </label>
            <label>Data <input name="priceDate" type="date" [(ngModel)]="form.priceDate" required /></label>
            <label>PU (R$) <input name="unitPrice" type="number" step="any" min="0" [(ngModel)]="form.unitPrice" required /></label>
          </div>
          @if (error()) {
            <p class="error">{{ error() }}</p>
          }
          <div class="actions">
            <button type="submit" class="btn primary">Salvar</button>
            <button type="button" class="btn" (click)="formOpen.set(false)">Cancelar</button>
          </div>
        </form>
      }

      @if (loading()) {
        <p>Carregando...</p>
      } @else {
        <table class="table">
          <thead>
            <tr><th>ID</th><th>Data</th><th>Asset</th><th>PU</th><th></th></tr>
          </thead>
          <tbody>
            @for (p of prices(); track p.id) {
              <tr>
                <td>{{ p.id }}</td>
                <td>{{ p.priceDate | date:'dd/MM/yyyy' }}</td>
                <td>{{ assetLabel(p.assetId) }}</td>
                <td>{{ p.unitPrice | number:'1.2-8' }}</td>
                <td class="row-actions">
                  <button class="btn small" (click)="startEdit(p)">Editar</button>
                  <button class="btn small danger" (click)="remove(p)">Excluir</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="5" class="empty">Nenhum preço cadastrado.</td></tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
})
export class PricesPage implements OnInit {
  private readonly priceService = inject(PriceService);
  private readonly assetService = inject(AssetService);

  readonly prices = signal<AssetPrice[]>([]);
  readonly assets = signal<Asset[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly formOpen = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly importing = signal(false);
  readonly importMessage = signal<string | null>(null);
  importDate = '';

  form: AssetPrice = this.emptyForm();

  ngOnInit(): void {
    this.assetService.list().subscribe({ next: (a) => this.assets.set(a) });
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.priceService.list().subscribe({
      next: (prices) => {
        this.prices.set(prices);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Falha ao carregar preços.');
        this.loading.set(false);
      },
    });
  }

  startCreate(): void {
    this.editingId.set(null);
    this.form = this.emptyForm();
    this.formOpen.set(true);
  }

  startEdit(p: AssetPrice): void {
    this.editingId.set(p.id ?? null);
    this.form = { ...p };
    this.formOpen.set(true);
  }

  save(): void {
    this.error.set(null);
    const request = this.editingId()
      ? this.priceService.update(this.editingId()!, this.form)
      : this.priceService.create(this.form);
    request.subscribe({
      next: () => {
        this.formOpen.set(false);
        this.load();
      },
      error: (err) => this.error.set(err?.error?.detail ?? err?.error?.message ?? 'Erro ao salvar preço.'),
    });
  }

  remove(p: AssetPrice): void {
    if (!p.id || !confirm(`Excluir o preço de ${this.assetLabel(p.assetId)} em ${p.priceDate}?`)) return;
    this.priceService.delete(p.id).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Erro ao excluir preço.'),
    });
  }

  importQuotes(): void {
    this.importing.set(true);
    this.importMessage.set(null);
    this.priceService.importQuotes(this.importDate || undefined).subscribe({
      next: (result) => {
        this.importing.set(false);
        this.importMessage.set(
          `${result.imported} cotação(ões) importada(s), ${result.skipped} ignorada(s).` +
            (result.errors.length ? ` Erros: ${result.errors.join(' | ')}` : ''),
        );
        this.load();
      },
      error: () => {
        this.importing.set(false);
        this.importMessage.set('Falha ao importar cotações.');
      },
    });
  }

  assetLabel(assetId: number): string {
    const asset = this.assets().find((a) => a.id === assetId);
    return asset ? `${asset.ticker} — ${asset.name}` : `#${assetId}`;
  }

  private emptyForm(): AssetPrice {
    return {
      assetId: null as unknown as number,
      priceDate: new Date().toISOString().slice(0, 10),
      unitPrice: 0,
    };
  }
}
