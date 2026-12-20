import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, OnInit, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { AssetService } from '../services/asset.service';
import { PortfolioContext } from '../services/portfolio-context.service';
import { ProventService } from '../services/provent.service';
import { ProventTypeService } from '../services/provent-type.service';
import { Asset, AuxType, CashProvent } from '../models/models';

@Component({
  selector: 'app-provents-page',
  imports: [FormsModule, DecimalPipe, DatePipe],
  template: `
    <div class="page">
      <div class="header">
        <h1>Proventos</h1>
        <button class="btn primary" (click)="startCreate()">Novo provento</button>
      </div>

      @if (formOpen()) {
        <form class="card form" (ngSubmit)="save()">
          <h2>{{ editingId() ? 'Editar provento' : 'Novo provento' }}</h2>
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
              <select name="type" [(ngModel)]="form.type" required>
                <option [ngValue]="null" disabled>Selecione...</option>
                @for (t of proventTypes(); track t.id) {
                  <option [value]="t.code">{{ t.description ?? t.code }}</option>
                }
              </select>
            </label>
            <label>Data de pagamento <input name="paymentDate" type="date" [(ngModel)]="form.paymentDate" required /></label>
            <label>Quantidade base <input name="baseQuantity" type="number" step="any" min="0" [(ngModel)]="form.baseQuantity" required /></label>
            <label>Valor bruto (R$) <input name="grossValue" type="number" step="0.01" min="0" [(ngModel)]="form.grossValue" required /></label>
            <label>Impostos (R$) <input name="taxAmount" type="number" step="0.01" min="0" [(ngModel)]="form.taxAmount" required /></label>
            <label>Taxa de imposto (%) <input name="taxRate" type="number" step="any" min="0" [(ngModel)]="form.taxRate" /></label>
          </div>
          <p class="hint">Líquido calculado: bruto − impostos = {{ (form.grossValue - form.taxAmount) | number:'1.2-2' }}</p>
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
            <tr><th>Data</th><th>Asset</th><th>Tipo</th><th>Qtd base</th><th>Bruto</th><th>Impostos</th><th>Taxa %</th><th>Líquido</th><th></th></tr>
          </thead>
          <tbody>
            @for (p of provents(); track p.id) {
              <tr>
                <td>{{ p.paymentDate | date:'dd/MM/yyyy' }}</td>
                <td>{{ assetLabel(p.assetId) }}</td>
                <td>{{ typeLabel(p.type) }}</td>
                <td>{{ p.baseQuantity | number:'1.0-8' }}</td>
                <td>{{ p.grossValue | number:'1.2-2' }}</td>
                <td>{{ p.taxAmount | number:'1.2-2' }}</td>
                <td>{{ p.taxRate | number:'1.2-4' }}</td>
                <td><strong>{{ p.netValue | number:'1.2-2' }}</strong></td>
                <td class="row-actions">
                  <button class="btn small" (click)="startEdit(p)">Editar</button>
                  <button class="btn small danger" (click)="remove(p)">Excluir</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="9" class="empty">Nenhum provento neste portfólio.</td></tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
})
export class ProventsPage implements OnInit {
  private readonly proventService = inject(ProventService);
  private readonly proventTypeService = inject(ProventTypeService);
  private readonly assetService = inject(AssetService);
  private readonly ctx = inject(PortfolioContext);

  readonly provents = signal<CashProvent[]>([]);
  readonly assets = signal<Asset[]>([]);
  readonly proventTypes = signal<AuxType[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly formOpen = signal(false);
  readonly editingId = signal<number | null>(null);

  form: CashProvent = this.emptyForm();

  constructor() {
    effect(() => {
      this.ctx.selectedId();
      this.load();
    });
  }

  ngOnInit(): void {
    this.assetService.list().subscribe({ next: (a) => this.assets.set(a) });
    this.proventTypeService.list().subscribe({ next: (t) => this.proventTypes.set(t) });
  }

  load(): void {
    this.loading.set(true);
    this.proventService.list(this.ctx.selectedId() ?? undefined).subscribe({
      next: (provents) => {
        this.provents.set(provents);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Falha ao carregar proventos.');
        this.loading.set(false);
      },
    });
  }

  startCreate(): void {
    this.editingId.set(null);
    this.form = { ...this.emptyForm(), portfolioId: this.ctx.selectedId() ?? 0 };
    this.formOpen.set(true);
  }

  startEdit(p: CashProvent): void {
    this.editingId.set(p.id ?? null);
    this.form = { ...p };
    this.formOpen.set(true);
  }

  save(): void {
    this.error.set(null);
    const request = this.editingId()
      ? this.proventService.update(this.editingId()!, this.form)
      : this.proventService.create(this.form);
    request.subscribe({
      next: () => {
        this.formOpen.set(false);
        this.load();
      },
      error: (err) => this.error.set(err?.error?.detail ?? err?.error?.message ?? 'Erro ao salvar provento.'),
    });
  }

  remove(p: CashProvent): void {
    if (!p.id || !confirm(`Excluir o provento #${p.id}?`)) return;
    this.proventService.delete(p.id).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Erro ao excluir provento.'),
    });
  }

  typeLabel(type: string): string {
    const aux = this.proventTypes().find((t) => t.code === type);
    return aux?.description ?? type;
  }

  assetLabel(assetId: number): string {
    const asset = this.assets().find((a) => a.id === assetId);
    return asset ? `${asset.ticker} — ${asset.name}` : `#${assetId}`;
  }

  private emptyForm(): CashProvent {
    return {
      portfolioId: 0,
      assetId: null as unknown as number,
      paymentDate: new Date().toISOString().slice(0, 10),
      type: 'DIVIDEND',
      baseQuantity: 0,
      grossValue: 0,
      taxAmount: 0,
      taxRate: 0,
      netValue: 0,
    };
  }
}
