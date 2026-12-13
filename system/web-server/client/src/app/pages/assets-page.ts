import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AssetService } from '../services/asset.service';
import { Asset, AssetType } from '../models/models';

@Component({
  selector: 'app-assets-page',
  imports: [FormsModule, RouterLink],
  template: `
    <div class="page">
      <div class="header">
        <h1>Assets</h1>
        <button class="btn primary" (click)="startCreate()">Novo asset</button>
      </div>

      @if (formOpen()) {
        <form class="card form" (ngSubmit)="save()">
          <h2>{{ editingId() ? 'Editar asset' : 'Novo asset' }}</h2>
          <div class="grid">
            <label>Ticker <input name="ticker" [(ngModel)]="form.ticker" required maxlength="20" /></label>
            <label>Nome <input name="name" [(ngModel)]="form.name" required /></label>
            <label>Tipo
              <select name="type" [(ngModel)]="form.type">
                @for (t of assetTypes; track t) {
                  <option [value]="t">{{ t }}</option>
                }
              </select>
            </label>
            <label>Moeda <input name="currency" [(ngModel)]="form.currency" required maxlength="3" /></label>
            <label>Setor <input name="sector" [(ngModel)]="form.sector" /></label>
            <label>Preço médio <input name="averagePrice" type="number" step="any" [(ngModel)]="form.averagePrice" /></label>
          </div>
          <label>Descrição <input name="description" [(ngModel)]="form.description" /></label>
          @if (error()) {
            <p class="error">{{ error() }}</p>
          }
          <div class="actions">
            <button type="submit" class="btn primary">Salvar</button>
            <button type="button" class="btn" (click)="cancel()">Cancelar</button>
          </div>
        </form>
      }

      @if (loading()) {
        <p>Carregando...</p>
      } @else {
        <table class="table">
          <thead>
            <tr><th>ID</th><th>Ticker</th><th>Nome</th><th>Tipo</th><th>Setor</th><th>Moeda</th><th></th></tr>
          </thead>
          <tbody>
            @for (a of assets(); track a.id) {
              <tr>
                <td>{{ a.id }}</td>
                <td>{{ a.ticker }}</td>
                <td>{{ a.name }}</td>
                <td>{{ a.type }}</td>
                <td>{{ a.sector }}</td>
                <td>{{ a.currency }}</td>
                <td class="row-actions">
                  <button class="btn small" (click)="startEdit(a)">Editar</button>
                  <button class="btn small danger" (click)="remove(a)">Excluir</button>
                  <a class="btn small" [routerLink]="['/transactions']" [queryParams]="{ assetId: a.id }">Ops</a>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="7" class="empty">Nenhum asset cadastrado.</td></tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
  styles: [`
    .page { padding: 1.5rem; max-width: 1100px; margin: 0 auto; }
    .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem; }
    .card { background: #fff; border: 1px solid #ddd; border-radius: 8px; padding: 1rem; margin-bottom: 1rem; }
    .form .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: .75rem; }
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
    .error { color: #b91c1c; }
    .empty { text-align: center; color: #777; padding: 1.5rem; }
  `],
})
export class AssetsPage implements OnInit {
  private readonly assetService = inject(AssetService);

  readonly assets = signal<Asset[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly formOpen = signal(false);
  readonly editingId = signal<number | null>(null);
  readonly assetTypes: AssetType[] = ['STOCK', 'BOND', 'ETF', 'CRYPTO', 'FUND', 'OTHER'];

  form: Asset = this.emptyForm();

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.assetService.list().subscribe({
      next: (assets) => {
        this.assets.set(assets);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Falha ao carregar assets. Verifique se os serviços estão no ar.');
        this.loading.set(false);
      },
    });
  }

  startCreate(): void {
    this.editingId.set(null);
    this.form = this.emptyForm();
    this.formOpen.set(true);
  }

  startEdit(asset: Asset): void {
    this.editingId.set(asset.id ?? null);
    this.form = { ...asset };
    this.formOpen.set(true);
  }

  cancel(): void {
    this.formOpen.set(false);
  }

  save(): void {
    this.error.set(null);
    const request = this.editingId()
      ? this.assetService.update(this.editingId()!, this.form)
      : this.assetService.create(this.form);
    request.subscribe({
      next: () => {
        this.formOpen.set(false);
        this.load();
      },
      error: (err) => this.error.set(err?.error?.detail ?? err?.error?.message ?? 'Erro ao salvar asset.'),
    });
  }

  remove(asset: Asset): void {
    if (!asset.id || !confirm(`Excluir o asset ${asset.ticker}?`)) return;
    this.assetService.delete(asset.id).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Erro ao excluir asset.'),
    });
  }

  private emptyForm(): Asset {
    return { ticker: '', name: '', type: 'STOCK', currency: 'BRL', sector: null, description: null, averagePrice: null };
  }
}
