import { Component, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { LogoComponent } from '../shared/logo.component';

@Component({
  selector: 'app-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, LogoComponent],
  template: `
    <header class="topbar">
      <div class="container bar">
        <a routerLink="/app/dashboard" aria-label="Tableau de bord"><jt-logo [size]="30" [inverse]="true" /></a>
        <nav aria-label="Navigation de l'application">
          <a routerLink="/app/dashboard" routerLinkActive="active">Tableau de bord</a>
          <a routerLink="/app/applications" routerLinkActive="active">Candidatures</a>
        </nav>
        <div class="user">
          <span class="avatar" [title]="auth.currentUserEmail() ?? ''">{{ auth.initials() }}</span>
          <span class="name">{{ auth.currentUserName() }}</span>
          <button type="button" class="btn btn-sm logout" (click)="logout()">Déconnexion</button>
        </div>
      </div>
    </header>
    <main class="container content">
      <router-outlet />
    </main>
  `,
  styles: [`
    .topbar { background: var(--jt-teal-900); color: #fff; position: sticky; top: 0; z-index: 5; }
    .bar { display: flex; align-items: center; gap: 2rem; height: 64px; }
    .bar a { color: inherit; text-decoration: none; }
    nav { display: flex; gap: .25rem; flex: 1; }
    nav a { padding: .45rem .85rem; border-radius: 8px; font-weight: 500; opacity: .8; }
    nav a:hover { opacity: 1; background: rgba(255,255,255,.06); }
    nav a.active { opacity: 1; background: rgba(94, 234, 212, .16); color: var(--jt-mint); }
    .user { display: flex; align-items: center; gap: .6rem; }
    .avatar { width: 34px; height: 34px; border-radius: 50%; display: grid; place-items: center;
      background: var(--jt-amber); color: var(--jt-ink); font-weight: 700; font-size: .85rem; }
    .name { font-size: .9rem; }
    .logout { background: transparent; color: #fff; border-color: rgba(255,255,255,.35); }
    .content { padding-top: 32px; padding-bottom: 64px; }
    @media (max-width: 720px) { .name { display: none; } .bar { gap: .75rem; } nav a { padding: .4rem .5rem; font-size: .85rem; } }
  `]
})
export class ShellComponent {
  readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  logout(): void {
    this.auth.logout();
    this.router.navigate(['/']);
  }
}
