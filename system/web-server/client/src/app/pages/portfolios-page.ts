import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { PortfolioService } from '../services/portfolio.service';
import { PortfolioContext } from '../services/portfolio-context.service';
import { Portfolio } from '../models/models';

@Component({
  selector: 'app-portfolios-page',
  imports: [FormsModule, DatePipe],
  template: `
    <div class="page">
      <div class="header">
        <h1>Portfólios</h1>
        <button class="btn primary" (click)="startCreate()">Novo portfólio</button>
      </div>

      @if (formOpen()) {
        <form class="card form" (ngSubmit)="save()">
          <h2>{{ editingId() ? 'Editar portfólio' : 'Novo portfólio' }}</h2>
          <div class="grid">
            <label>Descrição <input name="description" [(ngModel)]="form.description" required /></label>
            <label>Data de início <input name="startDate" type="date" [(ngModel)]="form.startDate" required /></label>
            <label>Data atual (cálculo de saldos)
              <input name="currentDate" type="date" [(ngModel)]="form.currentDate" />
            </label>
          </div>
          <p class="hint">A data atual limita até quando os saldos são calculados. Vazio = sem limite.</p>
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
            <tr><th>ID</th><th>Descrição</th><th>Início</th><th>Data atual</th><th>Criado em</th><th></th></tr>
          </thead>
          <tbody>
            @for (p of portfolios(); track p.id) {
              <tr>
                <td>{{ p.id }}</td>
                <td>{{ p.description }}</td>
                <td>{{ p.startDate | date:'dd/MM/yyyy' }}</td>
                <td>{{ p.currentDate ? (p.currentDate | date:'dd/MM/yyyy') : '—' }}</td>
                <td>{{ p.createdAt | date:'dd/MM/yyyy HH:mm' }}</td>
                <td class="row-actions">
                  <button class="btn small" (click)="startEdit(p)">Editar</button>
                  <button class="btn small danger" (click)="remove(p)">Excluir</button>
                </td>
              </tr>
            } @empty {
              <tr><td colspan="6" class="empty">Nenhum portfólio cadastrado.</td></tr>
            }
          </tbody>
        </table>
      }
    </div>
  `,
})
export class PortfoliosPage implements OnInit {
  private readonly portfolioService = inject(PortfolioService);
  private readonly ctx = inject(PortfolioContext);

  readonly portfolios = signal<Portfolio[]>([]);
  readonly loading = signal(true);
  readonly error = signal<string | null>(null);
  readonly formOpen = signal(false);
  readonly editingId = signal<number | null>(null);

  form: Portfolio = this.emptyForm();

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading.set(true);
    this.portfolioService.list().subscribe({
      next: (portfolios) => {
        this.portfolios.set(portfolios);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Falha ao carregar portfólios.');
        this.loading.set(false);
      },
    });
  }

  startCreate(): void {
    this.editingId.set(null);
    this.form = this.emptyForm();
    this.formOpen.set(true);
  }

  startEdit(p: Portfolio): void {
    this.editingId.set(p.id ?? null);
    this.form = { ...p };
    this.formOpen.set(true);
  }

  save(): void {
    this.error.set(null);
    const request = this.editingId()
      ? this.portfolioService.update(this.editingId()!, this.form)
      : this.portfolioService.create(this.form);
    request.subscribe({
      next: () => {
        this.formOpen.set(false);
        this.load();
        this.ctx.refresh();
      },
      error: (err) => this.error.set(err?.error?.detail ?? err?.error?.message ?? 'Erro ao salvar portfólio.'),
    });
  }

  remove(p: Portfolio): void {
    if (!p.id || !confirm(`Excluir o portfólio "${p.description}"?`)) return;
    this.portfolioService.delete(p.id).subscribe({
      next: () => {
        this.load();
        this.ctx.refresh();
      },
      error: () => this.error.set('Erro ao excluir portfólio.'),
    });
  }

  private emptyForm(): Portfolio {
    const today = new Date().toISOString().slice(0, 10);
    return { description: '', startDate: today, currentDate: null };
  }
}
