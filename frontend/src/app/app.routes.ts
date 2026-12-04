import { Routes } from '@angular/router';
import { zalogowanyGuard } from './core/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'wniosek' },
  {
    path: 'wniosek',
    canActivate: [zalogowanyGuard],
    title: 'Nowy wniosek o przyznanie Karty',
    loadComponent: () => import('./wniosek-form/wniosek-form').then((m) => m.WniosekForm),
  },
  {
    path: 'wnioski',
    canActivate: [zalogowanyGuard],
    title: 'Moje wnioski',
    loadComponent: () => import('./wnioski-lista/wnioski-lista').then((m) => m.WnioskiLista),
  },
  {
    path: 'wnioski/:id',
    canActivate: [zalogowanyGuard],
    title: 'Szczegóły wniosku',
    loadComponent: () => import('./wniosek-szczegoly/wniosek-szczegoly').then((m) => m.WniosekSzczegoly),
  },
  {
    path: 'logowanie',
    title: 'Logowanie',
    loadComponent: () => import('./logowanie/logowanie').then((m) => m.Logowanie),
  },
  { path: '**', redirectTo: 'wniosek' },
];
