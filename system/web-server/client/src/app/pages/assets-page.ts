import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { AssetService } from '../services/asset.service';
import { AssetTypeService } from '../services/asset-type.service';
import { Asset, AuxType } from '../models/models';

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
              <select name="type" [(ngModel)]="form.type" required>
                <option [ngValue]="null" disabled>Selecione...</option>
                @for (t of assetTypes(); track t.id) {
                  <option [value]="t.code">{{ t.description ?? t.code }}</option>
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
})
export class AssetsPage implements OnInit {
  private readonly assetService = inject(AssetService);
  private readonly assetTypeService = inject(AssetTypeService);

  readonly assets = signal<Asset[]>([]);
  readonly assetTypes = signal<AuxType[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly formOpen = signal(false);
  readonly editingId = signal<number | null>(null);

  form: Asset = this.emptyForm();

  ngOnInit(): void {
    this.load();
    this.assetTypeService.list().subscribe({ next: (t) => this.assetTypes.set(t) });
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
