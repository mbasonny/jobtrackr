# Déploiement AWS / AWS deployment

Pipeline `.github/workflows/cd.yml` (déclenchement manuel) : images Docker -> **Amazon ECR** -> **EC2** (`docker compose`) avec **Amazon RDS PostgreSQL** et secrets dans **SSM Parameter Store**.

## Pré-requis AWS

1. **RDS PostgreSQL 16** (`db.t3.micro`), groupe de sécurité ouvert sur 5432 uniquement depuis le groupe de sécurité de l'EC2.
2. **EC2** (`t3.micro`, Amazon Linux 2023) avec Docker + Compose et AWS CLI ; ports 80/443 publics, 22 restreint à une IP de confiance ;
   rôle IAM d'instance autorisant `ecr:GetAuthorizationToken`, `ecr:BatchGetImage`, `ssm:GetParametersByPath`, `kms:Decrypt`.
3. Deux dépôts **ECR** : `jobtrackr-backend`, `jobtrackr-frontend`.
4. Paramètres SSM (type `SecureString` pour les secrets) sous `/jobtrackr/prod/` :
   `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ALLOWED_ORIGINS`.

## Configuration GitHub

- Variables : `AWS_REGION`, `ECR_REGISTRY` (`<compte>.dkr.ecr.<region>.amazonaws.com`).
- Secrets : `AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY` (utilisateur IAM limité à ECR push), `EC2_HOST`, `EC2_SSH_KEY`.

Puis *Actions -> CD (AWS) -> Run workflow*.
