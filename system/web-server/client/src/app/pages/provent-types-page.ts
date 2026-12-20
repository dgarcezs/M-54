import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ProventTypeService } from '../services/provent-type.service';
import { AuxType } from '../models/models';

@Component({
  selector: 'app-provent-types-page',
  imports: [FormsModule],
  template: `
    <div class="page">
      <div class="header">
        <h1>Tipos de provento</h1>
        <button class="btn primary" (click)="startCreate()">Novo tipo</button>
      </div>

      @if (formOpen()) {
        <form class="card form" (ngSubmit)="save()">
          <h2>{{ editingId() ? 'Editar tipo' : 'Novo tipo' }}</h2>
          <div class="grid">
            <label>Código <input name="code" [(ngModel)]="form.code" required maxlength="50" /></label>
            <label>Descrição <input name="description" [(ngModel)]="form.description" /></label>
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
            <tr><th>ID</th><th>Código</th><th>Descrição</th><th></th></tr>
          </thead>
          <tbody>
            @for (t of types(); track t.id) {
              <tr>
                <td>{{ t.id }}</td>
                <td><code>{{ t.code }}</code></td>
                <td>{{ t.description }}</td>
                <td class="row-actions">
                  <button class="btn small" (click)="startEdit(t)">Editar</button>
                  <button class="btn small danger" (click)="remove(t)">Excluir</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="4" class="empty">Nenhum tipo cadastrado.</td></tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
})
export class ProventTypesPage implements OnInit {
  private readonly typeService = inject(ProventTypeService);

  readonly types = signal<AuxType[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly formOpen = signal(false);
  readonly editingId = signal<number | null>(null);

  form: AuxType = this.emptyForm();

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.typeService.list().subscribe({
      next: (types) => {
        this.types.set(types);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Falha ao carregar tipos de provento.');
        this.loading.set(false);
      },
    });
  }

  startCreate(): void {
    this.editingId.set(null);
    this.form = this.emptyForm();
    this.formOpen.set(true);
  }

  startEdit(t: AuxType): void {
    this.editingId.set(t.id ?? null);
    this.form = { ...t };
    this.formOpen.set(true);
  }

  save(): void {
    this.error.set(null);
    const request = this.editingId()
      ? this.typeService.update(this.editingId()!, this.form)
      : this.typeService.create(this.form);
    request.subscribe({
      next: () => {
        this.formOpen.set(false);
        this.load();
      },
      error: (err) => this.error.set(err?.error?.detail ?? err?.error?.message ?? 'Erro ao salvar tipo.'),
    });
  }

  remove(t: AuxType): void {
    if (!t.id || !confirm(`Excluir o tipo "${t.code}"?`)) return;
    this.typeService.delete(t.id).subscribe({
      next: () => this.load(),
      error: () => this.error.set('Erro ao excluir tipo.'),
    });
  }

  private emptyForm(): AuxType {
    return { code: '', description: '' };
  }
}
