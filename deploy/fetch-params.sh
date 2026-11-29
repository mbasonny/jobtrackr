#!/usr/bin/env sh
# Lit la configuration applicative depuis AWS SSM Parameter Store (chemin /jobtrackr/prod/*)
# et l'écrit au format .env sur la sortie standard. Requiert un rôle IAM d'instance avec ssm:GetParametersByPath.
set -eu
PREFIX="${SSM_PREFIX:-/jobtrackr/prod/}"
aws ssm get-parameters-by-path --path "$PREFIX" --with-decryption \
  --query 'Parameters[].[Name,Value]' --output text \
| while IFS="$(printf '\t')" read -r name value; do
    printf '%s=%s\n' "${name#"$PREFIX"}" "$value"
  done
