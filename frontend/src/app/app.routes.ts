import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'wniosek' },
  {
    path: 'wniosek',
    title: 'Nowy wniosek o przyznanie Karty',
    loadComponent: () => import('./wniosek-form/wniosek-form').then((m) => m.WniosekForm),
  },
  {
    path: 'wnioski',
    title: 'Złożone wnioski',
    loadComponent: () => import('./wnioski-lista/wnioski-lista').then((m) => m.WnioskiLista),
  },
  {
    path: 'wnioski/:id',
    title: 'Szczegóły wniosku',
    loadComponent: () => import('./wniosek-szczegoly/wniosek-szczegoly').then((m) => m.WniosekSzczegoly),
  },
  { path: '**', redirectTo: 'wniosek' },
];
