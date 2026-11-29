import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { guestGuard } from './core/guest.guard';

export const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    title: 'JobTrackr — Suivi de candidatures',
    loadComponent: () => import('./landing/landing.component').then(m => m.LandingComponent)
  },
  {
    path: 'login',
    title: 'Connexion — JobTrackr',
    canActivate: [guestGuard],
    loadComponent: () => import('./auth/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'register',
    title: 'Créer un compte — JobTrackr',
    canActivate: [guestGuard],
    loadComponent: () => import('./auth/register.component').then(m => m.RegisterComponent)
  },
  {
    path: 'app',
    canActivate: [authGuard],
    loadComponent: () => import('./shell/shell.component').then(m => m.ShellComponent),
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
      {
        path: 'dashboard',
        title: 'Tableau de bord — JobTrackr',
        loadComponent: () => import('./dashboard/dashboard.component').then(m => m.DashboardComponent)
      },
      {
        path: 'applications',
        title: 'Candidatures — JobTrackr',
        loadComponent: () => import('./applications/applications.component').then(m => m.ApplicationsComponent)
      }
    ]
  },
  { path: '**', redirectTo: '' }
];
