<p align="center">
  <img src="docs/logo.svg" alt="JobTrackr" width="180">
</p>

<h1 align="center">JobTrackr</h1>

<p align="center">
  <strong>Suivi de candidatures full stack · Full stack job-application tracker</strong><br>
  Java 21 · Spring Boot 4 · Angular 18 · PostgreSQL · Testcontainers · Prometheus / Grafana · Docker · AWS
</p>

<p align="center">
  <a href="#fr">Français</a> · <a href="#en">English</a>
</p>

![Page d'accueil JobTrackr](docs/screenshot.png)

---

<a id="fr"></a>
## FR

**JobTrackr** est une application web full stack pour suivre sa recherche d'emploi : on s'inscrit, on enregistre chaque candidature (entreprise, poste, lien de l'offre, notes, date d'envoi), on la fait évoluer de *Postulé* à *Entretien*, *Refusé* ou *Offre*, et un tableau de bord montre en temps réel où en est le pipeline. Le projet sert aussi de vitrine de pratiques d'ingénierie : TDD, découpage par fonctionnalité, DTO + MapStruct, tests d'intégration sur un vrai PostgreSQL (Testcontainers), observabilité Prometheus/Grafana, CI GitHub Actions et déploiement AWS.

![Tableau de bord](docs/screenshot-app.png)

### Fonctionnalités

| Fonctionnalité | Détail |
|---|---|
| Authentification JWT | Inscription / connexion, mots de passe BCrypt, jeton signé HMAC ; côté Angular : garde de route, intercepteur HTTP (ajout du `Bearer`, déconnexion automatique sur 401) |
| CRUD des candidatures | Création, détail, modification partielle, suppression ; chaque utilisateur ne voit que ses données |
| Filtres | Par statut (Postulé, Entretien, Refusé, Offre) et recherche plein texte (entreprise / poste) avec debounce RxJS |
| Tableau de bord | Compteurs par statut, taux de réponse, barre de pipeline, dernières candidatures |
| Validation & erreurs | Bean Validation, réponses d'erreur JSON homogènes (`status`, `message`, `fieldErrors`) |
| Documentation API | OpenAPI 3 / Swagger UI (springdoc) avec schéma d'authentification Bearer |
| Observabilité | Actuator + Micrometer sur un **port de gestion séparé**, métriques métier (`jobtrackr_applications_new_total`, changements de statut), Prometheus + tableau de bord Grafana provisionné |
| Démo prête à l'emploi | Compte de démonstration et 12 candidatures **fictives** créés au démarrage (désactivable) |
| Livraison | Images Docker multi-étapes, CI GitHub Actions, pipeline CD manuel vers AWS (ECR, EC2, RDS, Parameter Store) |

### Architecture

```mermaid
flowchart LR
    U[Navigateur] -->|HTTP :4301| N[nginx<br/>SPA Angular 18]
    N -->|/api/* reverse proxy| B[API Spring Boot 4<br/>:8101]
    B -->|JPA / Hibernate<br/>Flyway| P[(PostgreSQL 16)]
    B -. Actuator :8102 .-> PR[Prometheus]
    PR --> G[Grafana]
```

```
backend/src/main/java/com/jobtrackr
├── auth/          inscription, connexion, JWT, Spring Security (controller, service, security, dto)
├── application/   candidatures : entité, repository, service, contrôleur REST, DTO, mapper MapStruct
├── common/        ApiError, exceptions métier, GlobalExceptionHandler (@RestControllerAdvice)
├── config/        OpenAPI
└── demo/          DemoDataSeeder (données fictives, activé par propriété)
```

- **Backend** organisé par fonctionnalité, injection par constructeur uniquement, entités JPA jamais exposées (DTO `record` + MapStruct), schéma versionné par Flyway (`ddl-auto: validate`).
- **Frontend** Angular 18 en composants *standalone*, *signals*, nouveau control flow (`@if`, `@for`), formulaires réactifs, routes chargées à la demande.
- **Production** : nginx sert la SPA et relaie `/api` vers le backend (même origine, pas de CORS) ; Actuator n'est pas publié hors du réseau Docker.

### Stack technique

| Couche | Technologies | Versions |
|---|---|---|
| Langage / runtime | Java (Eclipse Temurin) | 21 |
| Framework backend | Spring Boot (Web MVC, Data JPA, Validation, Security, Actuator) | 4.1.1 |
| Sécurité | Spring Security + JWT (jjwt) | 7.x / 0.12.6 |
| Persistance | Hibernate, PostgreSQL, Flyway | 7.x / 16 / 12.x |
| Mapping | MapStruct (+ Lombok) | 1.6.3 |
| Documentation API | springdoc-openapi (Swagger UI) | 3.1.1 |
| Frontend | Angular (standalone, signals), RxJS, TypeScript | 18.2 / 7.8 / 5.5 |
| Tests backend | JUnit 5, Mockito, AssertJ, MockMvc, Testcontainers, JaCoCo | 2.0.5 (Testcontainers) |
| Tests frontend | Jasmine, Karma (Chrome headless) | 5.x / 6.4 |
| Observabilité | Micrometer, Prometheus, Grafana | 3.0 / 11.4 |
| Infra | Docker, Docker Compose, nginx, GitHub Actions, AWS (ECR, EC2, RDS, SSM) | — |

### Structure du dépôt

```
jobtrackr/
├── backend/                 API Spring Boot (Maven wrapper, Dockerfile multi-étapes)
├── frontend/                SPA Angular (Dockerfile Node -> nginx, nginx.conf, proxy de dev)
├── monitoring/              configuration Prometheus, provisioning Grafana, tableau de bord JSON
├── deploy/                  compose de production (EC2 + RDS) et lecture des paramètres SSM
├── docs/                    logo et captures d'écran
├── .github/workflows/       ci.yml (build + tests) et cd.yml (déploiement AWS, manuel)
├── docker-compose.yml       pile locale complète
└── .env.example             variables configurables
```

### Prérequis

- **Docker** 24+ et **Docker Compose** v2 (seuls prérequis pour lancer la démo)
- Pour le mode développement : **JDK 21**, **Node.js 20 ou 22** (npm 10+), Google Chrome / Chromium pour les tests frontend

### Lancer en local

#### Option 1 — Docker Compose (pile complète)

```bash
git clone https://github.com/mbasonny/jobtrackr.git
cd jobtrackr
docker compose up --build
```

| Service | URL |
|---|---|
| Application (landing page + SPA) | http://localhost:4301 |
| API REST | http://localhost:8101/api |
| Swagger UI | http://localhost:8101/swagger-ui.html (ou via http://localhost:4301/swagger-ui.html) |
| PostgreSQL | `localhost:55101` (base/utilisateur/mot de passe : `jobtrackr`) |

**Compte de démonstration** : `demo@jobtrackr.dev` / `Demo1234!` — ou bouton « Essayer la démo en un clic » sur la page d'accueil.

Avec l'observabilité (Prometheus http://localhost:9101, Grafana http://localhost:3101, `admin` / `admin` en local) :

```bash
docker compose --profile monitoring up --build
```

Le tableau de bord Grafana « JobTrackr — Vue d'ensemble » est provisionné automatiquement (requêtes/s, latence p95, erreurs 5xx, candidatures créées, changements de statut, heap JVM).

Arrêt et nettoyage : `docker compose down -v`.

> Si votre version de Docker Compose plante pendant le build (bug « bake » de certaines versions 2.40), relancez avec `COMPOSE_BAKE=false docker compose up --build`.

#### Option 2 — Mode développement (rechargement à chaud)

```bash
# 1. Base de données seule (port 55101)
docker compose up -d postgres

# 2. Backend sur http://localhost:8101 — profil dev : clé JWT factice et données de démo
#    (terminal 1, depuis la racine du dépôt)
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 3. Frontend sur http://localhost:4301 — /api relayé vers :8101 (proxy.conf.json)
#    (terminal 2, depuis la racine du dépôt)
cd frontend
npm ci
npm start
```

### Tests

```bash
# Backend : 28 tests unitaires et web (surefire) + 8 tests d'intégration Testcontainers (failsafe)
# Docker doit être démarré (PostgreSQL éphémère). Rapport JaCoCo : backend/target/site/jacoco
(cd backend && ./mvnw verify)

# Frontend : 24 tests Jasmine/Karma en Chrome headless (définir CHROME_BIN si besoin)
(cd frontend && npm ci && npm run test:ci)
```

| Niveau | Classes |
|---|---|
| Unitaires (JUnit 5 + Mockito + AssertJ) | `ApplicationServiceTest`, `AuthServiceTest`, `JwtServiceTest` |
| Couche web (`@WebMvcTest` + MockMvc + Spring Security) | `ApplicationControllerTest`, `AuthControllerTest` |
| Persistance (`@DataJpaTest` + Testcontainers PostgreSQL + Flyway) | `ApplicationRepositoryIT` |
| Bout en bout API (`@SpringBootTest` + Testcontainers) | `JobtrackrApiIT` |
| Frontend | services (`AuthService`, `ApplicationService`), gardes, intercepteur, composants (landing, connexion, tableau de bord, liste) |

### Configuration

| Variable | Défaut | Description |
|---|---|---|
| `SERVER_PORT` | `8101` | Port HTTP de l'API |
| `MANAGEMENT_PORT` | *(même port)* / `8102` en Docker | Port Actuator (santé, métriques Prometheus) |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | `localhost` / `55101` / `jobtrackr` | Connexion PostgreSQL |
| `DB_USER` / `DB_PASSWORD` | `jobtrackr` / `jobtrackr` | Identifiants PostgreSQL (valeurs locales) |
| `JWT_SECRET` | *(aucun ; clé factice en profil dev et en compose local)* | Clé HMAC Base64, 256 bits minimum (`openssl rand -base64 48`) |
| `JWT_EXPIRATION_MS` | `7200000` | Durée de validité du jeton (2 h) |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4301` | Origines autorisées (appel direct de l'API) |
| `DEMO_SEED` | `false` (`true` en dev et compose) | Crée le compte et les données de démonstration |
| `DEMO_EMAIL` / `DEMO_PASSWORD` | `demo@jobtrackr.dev` / `Demo1234!` | Compte de démonstration |
| `FRONTEND_PORT` / `BACKEND_PORT` / `DB_HOST_PORT` | `4301` / `8101` / `55101` | Ports publiés par Docker Compose |
| `PROMETHEUS_PORT` / `GRAFANA_PORT` | `9101` / `3101` | Ports du profil `monitoring` |

Copiez `.env.example` en `.env` pour surcharger ces valeurs. Aucun secret réel n'est versionné.

### Aperçu de l'API

Documentation interactive : **Swagger UI** `http://localhost:8101/swagger-ui.html` · spécification OpenAPI `http://localhost:8101/v3/api-docs`.

| Méthode | Route | Description | Auth |
|---|---|---|---|
| `POST` | `/api/auth/register` | Créer un compte, renvoie un JWT | — |
| `POST` | `/api/auth/login` | Se connecter, renvoie un JWT | — |
| `GET` | `/api/auth/me` | Profil de l'utilisateur connecté | Bearer |
| `GET` | `/api/applications?status=&q=` | Lister (filtre statut, recherche) | Bearer |
| `POST` | `/api/applications` | Créer (statut `POSTULE`) | Bearer |
| `GET` | `/api/applications/{id}` | Détail | Bearer |
| `PUT` | `/api/applications/{id}` | Mise à jour partielle (champs non nuls) | Bearer |
| `DELETE` | `/api/applications/{id}` | Supprimer | Bearer |
| `GET` | `/api/applications/stats` | Compteurs par statut | Bearer |
| `GET` | `/actuator/health`, `/actuator/prometheus` | Santé, métriques (port de gestion) | — |

```bash
TOKEN=$(curl -s -X POST localhost:8101/api/auth/login -H 'Content-Type: application/json' \
  -d '{"email":"demo@jobtrackr.dev","password":"Demo1234!"}' | jq -r .token)
curl -s localhost:8101/api/applications/stats -H "Authorization: Bearer $TOKEN"
# {"postule":5,"entretien":3,"refuse":3,"offre":1,"total":12}
```

### Déploiement AWS

Le workflow manuel `.github/workflows/cd.yml` construit les images, les pousse vers **Amazon ECR**, puis redémarre la pile sur une instance **EC2** reliée à **Amazon RDS PostgreSQL**, les secrets étant lus dans **SSM Parameter Store**. Procédure et prérequis : [`deploy/README.md`](deploy/README.md).

### Contribuer

Les contributions sont les bienvenues : forkez, créez une branche `feat/…` ou `fix/…`, utilisez les Conventional Commits et lancez tous les tests avant la Pull Request. Détails : [CONTRIBUTING.md](CONTRIBUTING.md).

### Licence

[MIT](LICENSE) © 2026 Sonny MBA. Toutes les entreprises et personnes des données de démonstration sont fictives.

---

<a id="en"></a>
## EN

**JobTrackr** is a full stack web application for running a job search: sign up, record every application (company, position, job-posting link, notes, date sent), move it from *Applied* to *Interview*, *Rejected* or *Offer*, and watch a live dashboard of your pipeline. It doubles as an engineering showcase: test-driven development, feature-based packaging, DTOs + MapStruct, integration tests against a real PostgreSQL (Testcontainers), Prometheus/Grafana observability, GitHub Actions CI and AWS deployment.

### Features

- **JWT authentication** — sign-up/login, BCrypt passwords, HMAC-signed tokens; Angular route guards and an HTTP interceptor (adds the `Bearer` header, logs out on 401).
- **Application CRUD** — create, read, partial update, delete; strict per-user data isolation.
- **Filters** — by status (Applied, Interview, Rejected, Offer) and debounced full-text search (company / position).
- **Dashboard** — per-status counters, response rate, pipeline bar, latest applications.
- **Validation & errors** — Bean Validation and consistent JSON error bodies (`status`, `message`, `fieldErrors`).
- **API docs** — OpenAPI 3 / Swagger UI with a Bearer security scheme.
- **Observability** — Actuator + Micrometer on a **separate management port**, business metrics, Prometheus and a provisioned Grafana dashboard.
- **Ready-to-run demo** — a demo account and 12 **fictional** applications seeded at startup (can be turned off).
- **Delivery** — multi-stage Docker images, GitHub Actions CI, manual CD pipeline to AWS (ECR, EC2, RDS, Parameter Store).

### Architecture

A feature-packaged Spring Boot 4 API on PostgreSQL (Flyway migrations, `ddl-auto: validate`) and a standalone Angular 18 SPA served by nginx, which reverse-proxies `/api` to the backend (same origin, no CORS in production). Actuator metrics are exposed on an internal management port scraped by Prometheus. See the Mermaid diagram and package layout in the French section above.

### Tech stack

Java 21 · Spring Boot 4.1.1 (Web MVC, Data JPA, Validation, Security, Actuator) · jjwt 0.12.6 · Hibernate · PostgreSQL 16 · Flyway · MapStruct 1.6.3 · springdoc-openapi 3.1.1 · Angular 18.2 (standalone, signals) · RxJS 7.8 · JUnit 5 · Mockito · AssertJ · Testcontainers 2.0.5 · Jasmine/Karma · Micrometer · Prometheus 3.0 · Grafana 11.4 · Docker · nginx · GitHub Actions · AWS (ECR, EC2, RDS, SSM). Full table with versions in the French section.

### Prerequisites

- **Docker** 24+ and **Docker Compose** v2 (all you need to run the demo)
- For dev mode: **JDK 21**, **Node.js 20 or 22** (npm 10+), Chrome/Chromium for frontend tests

### Run locally

**Full stack with Docker Compose**

```bash
git clone https://github.com/mbasonny/jobtrackr.git
cd jobtrackr
docker compose up --build
```

- App (landing page + SPA): http://localhost:4301
- REST API: http://localhost:8101/api — Swagger UI: http://localhost:8101/swagger-ui.html
- PostgreSQL: `localhost:55101` (db/user/password `jobtrackr`)
- **Demo account:** `demo@jobtrackr.dev` / `Demo1234!` (or click “Essayer la démo en un clic” on the landing page)
- Monitoring: `docker compose --profile monitoring up --build` → Prometheus http://localhost:9101, Grafana http://localhost:3101 (`admin` / `admin`, local only)
- Stop and clean up: `docker compose down -v`

> If your Docker Compose crashes while building (a “bake” bug in some 2.40 releases), run `COMPOSE_BAKE=false docker compose up --build`.

**Dev mode (hot reload)**

```bash
# run each line from the repository root; lines 2 and 3 in separate terminals
docker compose up -d postgres                                     # database on :55101
(cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev)   # API on :8101 (fake dev JWT key + demo data)
(cd frontend && npm ci && npm start)                              # SPA on :4301, /api proxied to :8101
```

### Tests

```bash
(cd backend && ./mvnw verify)                  # 28 unit + web-layer tests, 8 Testcontainers integration tests (Docker required)
(cd frontend && npm ci && npm run test:ci)     # 24 Jasmine/Karma tests in headless Chrome
```

### Configuration

All settings are environment variables with harmless local defaults (see the table in the French section and `.env.example`). `JWT_SECRET` has **no default** outside the `dev` profile and the local compose file: generate one with `openssl rand -base64 48`.

### API overview

Interactive docs at `http://localhost:8101/swagger-ui.html` (OpenAPI JSON at `/v3/api-docs`). Endpoints: `POST /api/auth/register`, `POST /api/auth/login`, `GET /api/auth/me`, `GET|POST /api/applications`, `GET|PUT|DELETE /api/applications/{id}`, `GET /api/applications/stats`.

### AWS deployment

The manual `.github/workflows/cd.yml` workflow builds and pushes images to **Amazon ECR** and restarts the stack on **EC2** backed by **Amazon RDS PostgreSQL**, with secrets read from **SSM Parameter Store**. See [`deploy/README.md`](deploy/README.md).

### Contributing

Fork, branch (`feat/…`, `fix/…`), use Conventional Commits, run every test suite, open a Pull Request against `main`. See [CONTRIBUTING.md](CONTRIBUTING.md).

### License

[MIT](LICENSE) © 2026 Sonny MBA. All companies and people in the demo data are fictional.
