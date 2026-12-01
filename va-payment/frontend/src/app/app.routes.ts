import { Routes } from '@angular/router';
import { adminGuard, loggedInGuard } from './core/auth.guard';
import { AdminSearchPage } from './pages/admin-search';
import { BankSimulatorPage } from './pages/bank-simulator';
import { LoginPage } from './pages/login';
import { VaCreatePage } from './pages/va-create';
import { VaDetailPage } from './pages/va-detail';
import { VaListPage } from './pages/va-list';

export const routes: Routes = [
  { path: 'login', component: LoginPage },
  { path: 'va', component: VaListPage, canActivate: [loggedInGuard] },
  { path: 'va/new', component: VaCreatePage, canActivate: [loggedInGuard] },
  { path: 'va/:vaNumber', component: VaDetailPage, canActivate: [loggedInGuard] },
  { path: 'bank', component: BankSimulatorPage },
  { path: 'admin', component: AdminSearchPage, canActivate: [loggedInGuard, adminGuard] },
  { path: '', pathMatch: 'full', redirectTo: 'va' },
  { path: '**', redirectTo: 'va' },
];
