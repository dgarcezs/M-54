import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { AssetService } from '../services/asset.service';
import { TransactionService } from '../services/transaction.service';
import { Asset, AssetTransaction, TransactionType } from '../models/models';

@Component({
  selector: 'app-transactions-page',
  imports: [FormsModule, DecimalPipe],
  template: `
    <div class="page">
      <div class="header">
        <h1>Operações</h1>
        <button class="btn primary" (click)="startCreate()">Nova operação</button>
      </div>

      @if (formOpen()) {
        <form class="card form" (ngSubmit)="save()">
          <h2>{{ editingId() ? 'Editar operação' : 'Nova operação' }}</h2>
          <div class="grid">
            <label>Asset
              <select name="assetId" [(ngModel)]="form.assetId" required>
                <option [ngValue]="null" disabled>Selecione...</option>
                @for (a of assets(); track a.id) {
                  <option [ngValue]="a.id">{{ a.ticker }} — {{ a.name }}</option>
                }
              </select>
            </label>
            <label>Tipo
              <select name="type" [(ngModel)]="form.type">
                <option value="BUY">Compra</option>
                <option value="SELL">Venda</option>
              </select>
            </label>
            <label>Quantidade <input name="quantity" type="number" step="any" min="0" [(ngModel)]="form.quantity" required /></label>
            <label>Preço unitário <input name="unitPrice" type="number" step="any" min="0" [(ngModel)]="form.unitPrice" required /></label>
            <label>Taxas <input name="fees" type="number" step="any" min="0" [(ngModel)]="form.fees" /></label>
            <label>Data <input name="tradeDate" type="date" [(ngModel)]="form.tradeDate" required /></label>
          </div>
          <label>Observações <input name="notes" [(ngModel)]="form.notes" /></label>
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
            <tr><th>ID</th><th>Data</th><th>Asset</th><th>Tipo</th><th>Qtd</th><th>Preço unit.</th><th>Taxas</th><th>Total</th><th></th></tr>
          </thead>
          <tbody>
            @for (t of transactions(); track t.id) {
              <tr>
                <td>{{ t.id }}</td>
                <td>{{ t.tradeDate }}</td>
                <td>{{ assetLabel(t.assetId) }}</td>
                <td><span [class]="'badge ' + (t.type === 'BUY' ? 'buy' : 'sell')">{{ t.type }}</span></td>
                <td>{{ t.quantity }}</td>
                <td>{{ t.unitPrice | number:'1.2-2' }}</td>
                <td>{{ t.fees | number:'1.2-2' }}</td>
                <td>{{ total(t) | number:'1.2-2' }}</td>
                <td class="row-actions">
                  <button class="btn small" (click)="startEdit(t)">Editar</button>
                  <button class="btn small danger" (click)="remove(t)">Excluir</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="9" class="empty">Nenhuma operação registrada.</td></tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
  styles: [`
    .page { padding: 1.5rem; max-width: 1200px; margin: 0 auto; }
    .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; }
    .card { background: #fff; border: 1px solid #ddd; border-radius: 8px; padding: 1rem; margin-bottom: 1rem; }
    .form .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: .75rem; }
    label { display: flex; flex-direction: column; font-size: .85rem; gap: .25rem; }
    input, select { padding: .4rem .5rem; border: 1px solid #ccc; border-radius: 4px; }
    .actions { display: flex; gap: .5rem; margin-top: .75rem; }
    .table { width: 100%; border-collapse: collapse; background: #fff; }
    .table th, .table td { text-align: left; padding: .5rem .75rem; border-bottom: 1px solid #eee; }
    .table th { background: #f5f5f5; }
    .row-actions { display: flex; gap: .4rem; }
    .btn { padding: .4rem .8rem; border: 1px solid #ccc; border-radius: 4px; background: #fff; cursor: pointer; text-decoration: none; }
    .btn.primary { background: #1a56db; color: #fff; border-color: #1a56db; }
    .btn.danger { color: #b91c1c; border-color: #fca5a5; }
    .btn.small { padding: .2rem .55rem; font-size: .8rem; }
    .badge { padding: .15rem .5rem; border-radius: 999px; font-size: .75rem; font-weight: 600; }
    .badge.buy { background: #dcfce7; color: #166534; }
    .badge.sell { background: #fee2e2; color: #991b1b; }
    .error { color: #b91c1c; }
    .empty { text-align: center; color: #777; padding: 1.5rem; }
  `],
})
export class TransactionsPage implements OnInit {
  private readonly transactionService = inject(TransactionService);
  private readonly assetService = inject(AssetService);
  private readonly route = inject(ActivatedRoute);

  readonly transactions = signal<AssetTransaction[]>([]);
  readonly assets = signal<Asset[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly formOpen = signal(false);
  readonly editingId = signal<number | null>(null);

  form: AssetTransaction = this.emptyForm();

  ngOnInit(): void {
    this.assetService.list().subscribe({ next: (a) => this.assets.set(a) });
    const assetId = Number(this.route.snapshot.queryParamMap.get('assetId'));
    this.load(Number.isFinite(assetId) && assetId > 0 ? assetId : undefined);
  }

  load(assetId?: number): void {
    this.loading.set(true);
    this.transactionService.list(assetId).subscribe({
      next: (transactions) => {
        this.transactions.set(transactions);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Falha ao carregar operações.');
        this.loading.set(false);
      },
    });
  }

  startCreate(): void {
    this.editingId.set(null);
    this.form = this.emptyForm();
    this.formOpen.set(true);
  }

  startEdit(t: AssetTransaction): void {
    this.editingId.set(t.id ?? null);
    this.form = { ...t };
    this.formOpen.set(true);
  }

  save(): void {
    this.error.set(null);
    const request = this.editingId()
      ? this.transactionService.update(this.editingId()!, this.form)
      : this.transactionService.create(this.form);
    request.subscribe({
      next: () => {
        this.formOpen.set(false);
        this.load();
      },
      error: (err) => this.error.set(err?.error?.detail ?? err?.error?.message ?? 'Erro ao salvar operação.'),
    });
  }

  remove(t: AssetTransaction): void {
    if (!t.id || !confirm(`Excluir a operação #${t.id}?`)) return;
    this.transactionService.delete(t.id).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Erro ao excluir operação.'),
    });
  }

  assetLabel(assetId: number): string {
    const asset = this.assets().find((a) => a.id === assetId);
    return asset ? `${asset.ticker} — ${asset.name}` : `#${assetId}`;
  }

  total(t: AssetTransaction): number {
    return t.quantity * t.unitPrice;
  }

  private emptyForm(): AssetTransaction {
    return {
      assetId: null as unknown as number,
      type: 'BUY' as TransactionType,
      quantity: 0,
      unitPrice: 0,
      fees: 0,
      tradeDate: new Date().toISOString().slice(0, 10),
      notes: null,
    };
  }
}
