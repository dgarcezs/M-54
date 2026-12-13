import { Routes } from '@angular/router';
import { AssetsPage } from './pages/assets-page';
import { TransactionsPage } from './pages/transactions-page';
import { HoldingsPage } from './pages/holdings-page';

export const routes: Routes = [
  { path: '', redirectTo: 'assets', pathMatch: 'full' },
  { path: 'assets', component: AssetsPage },
  { path: 'transactions', component: TransactionsPage },
  { path: 'holdings', component: HoldingsPage },
  { path: '**', redirectTo: 'assets' },
];
