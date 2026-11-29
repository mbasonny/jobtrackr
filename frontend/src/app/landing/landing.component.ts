import { Component, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { LogoComponent } from '../shared/logo.component';
import { AuthService, DEMO_ACCOUNT } from '../core/auth.service';
import { apiErrorMessage } from '../shared/api-error';

interface Feature { icon: string; title: string; text: string; }

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [RouterLink, LogoComponent],
  templateUrl: './landing.component.html',
  styleUrl: './landing.component.scss'
})
export class LandingComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  readonly demo = DEMO_ACCOUNT;
  readonly loadingDemo = signal(false);
  readonly demoError = signal<string | null>(null);
  readonly year = new Date().getFullYear();

  readonly features: Feature[] = [
    { icon: 'M12 2a5 5 0 0 1 5 5v3h1a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-8a2 2 0 0 1 2-2h1V7a5 5 0 0 1 5-5Zm0 2a3 3 0 0 0-3 3v3h6V7a3 3 0 0 0-3-3Z',
      title: 'Connexion sécurisée', text: 'Comptes protégés par JWT : garde de route et intercepteur HTTP côté Angular, Spring Security côté API.' },
    { icon: 'M4 5h16v2H4V5Zm0 6h16v2H4v-2Zm0 6h10v2H4v-2Z',
      title: 'Toutes vos candidatures', text: 'Créez, modifiez et supprimez vos candidatures : entreprise, poste, lien de l’offre, notes et date d’envoi.' },
    { icon: 'M3 5h18l-7 8v6l-4 2v-8L3 5Z',
      title: 'Filtres instantanés', text: 'Filtrez par statut (postulé, entretien, refusé, offre) et recherchez une entreprise ou un poste en direct.' },
    { icon: 'M4 20V10h3v10H4Zm6.5 0V4h3v16h-3ZM17 20v-7h3v7h-3Z',
      title: 'Tableau de bord par statut', text: 'Visualisez votre pipeline d’un coup d’œil : volumes par étape, taux de réponse et dernières activités.' },
    { icon: 'M9 16.2 4.8 12l-1.4 1.4L9 19 21 7l-1.4-1.4L9 16.2Z',
      title: 'Qualité éprouvée', text: 'Développé en TDD : tests unitaires JUnit 5 / Mockito et tests d’intégration sur un vrai PostgreSQL (Testcontainers).' },
    { icon: 'M3 13h4l3-8 4 16 3-8h4',
      title: 'Observabilité native', text: 'Métriques Actuator / Micrometer exportées vers Prometheus et Grafana, sur un port de gestion séparé.' }
  ];

  readonly pipeline = [
    { company: 'Maple Fintech Labs', role: 'Lead développeur Spring Boot', status: 'OFFRE', label: 'Offre' },
    { company: 'Boréal Logiciels', role: 'Développeur Java senior', status: 'ENTRETIEN', label: 'Entretien' },
    { company: 'Wouri Digital', role: 'Architecte logiciel', status: 'POSTULE', label: 'Postulé' },
    { company: 'Saint-Laurent Analytique', role: 'Développeur full stack', status: 'REFUSE', label: 'Refusé' }
  ];

  tryDemo(): void {
    this.loadingDemo.set(true);
    this.demoError.set(null);
    this.auth.loginAsDemo().subscribe({
      next: () => this.router.navigate(['/app/dashboard']),
      error: err => {
        this.loadingDemo.set(false);
        this.demoError.set(apiErrorMessage(err, 'Connexion au compte de démonstration impossible.'));
      }
    });
  }
}
