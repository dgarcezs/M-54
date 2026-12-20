import { Routes } from '@angular/router';
import { AssetsPage } from './pages/assets-page';
import { TransactionsPage } from './pages/transactions-page';
import { HoldingsPage } from './pages/holdings-page';
import { PricesPage } from './pages/prices-page';
import { PortfoliosPage } from './pages/portfolios-page';
import { ProventsPage } from './pages/provents-page';
import { AssetTypesPage } from './pages/asset-types-page';
import { ProventTypesPage } from './pages/provent-types-page';

export const routes: Routes = [
  { path: '', redirectTo: 'assets', pathMatch: 'full' },
  { path: 'assets', component: AssetsPage },
  { path: 'transactions', component: TransactionsPage },
  { path: 'holdings', component: HoldingsPage },
  { path: 'prices', component: PricesPage },
  { path: 'portfolios', component: PortfoliosPage },
  { path: 'provents', component: ProventsPage },
  { path: 'asset-types', component: AssetTypesPage },
  { path: 'provent-types', component: ProventTypesPage },
  { path: '**', redirectTo: 'assets' },
];
