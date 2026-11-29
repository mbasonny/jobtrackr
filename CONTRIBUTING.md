# Contribuer à JobTrackr / Contributing to JobTrackr

Merci de votre intérêt ! / Thanks for your interest!

## FR

1. **Forkez** le dépôt puis clonez votre fork.
2. Créez une branche à partir de `main` en respectant la convention :
   - `feat/<sujet>` : nouvelle fonctionnalité
   - `fix/<sujet>` : correction de bogue
   - `docs/<sujet>`, `test/<sujet>`, `chore/<sujet>`, `refactor/<sujet>`
3. Travaillez en **TDD** quand c'est possible : un commit `test:` (rouge) puis un commit `feat:` / `fix:` (vert).
4. Rédigez vos messages selon les [Conventional Commits](https://www.conventionalcommits.org/fr/) :
   `feat(frontend): ajoute le tri par date`, `fix(backend): corrige le filtre par statut`.
5. **Lancez tous les tests avant d'ouvrir une Pull Request** :
   ```bash
   (cd backend && ./mvnw verify)                     # unitaires + web + intégration (Docker requis pour Testcontainers)
   (cd frontend && npm run test:ci && npm run build)
   ```
6. Ouvrez une Pull Request vers `main` en décrivant le *pourquoi* du changement, avec captures d'écran pour l'interface.
   La CI GitHub Actions doit être verte.

Règles du code : injection par constructeur uniquement, découpage par fonctionnalité, DTO séparés des entités (MapStruct),
aucun secret dans le dépôt (variables d'environnement), données de démonstration fictives uniquement.

## EN

1. **Fork** the repository and clone your fork.
2. Branch off `main` using `feat/<topic>`, `fix/<topic>`, `docs/<topic>`, `test/<topic>`, `chore/<topic>` or `refactor/<topic>`.
3. Prefer **TDD**: a red `test:` commit followed by a green `feat:` / `fix:` commit.
4. Write [Conventional Commits](https://www.conventionalcommits.org/) messages.
5. **Run every test suite before opening a Pull Request** (`./mvnw verify` in `backend`, `npm run test:ci && npm run build` in `frontend`).
6. Open a Pull Request against `main` explaining the *why*; CI must be green.
