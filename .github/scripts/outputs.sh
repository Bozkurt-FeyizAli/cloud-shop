#!/usr/bin/env bash
# Prints the Azure stack outputs the app deployment needs, as NAME=value lines for $GITHUB_ENV.
# All are public identifiers/URLs (no secrets).
set -euo pipefail
cd infra/azure
terraform init -input=false -backend-config=backend.hcl >/dev/null
o() { terraform output -raw "$1"; }
echo "RESOURCE_GROUP=$(o resource_group)"
echo "API_APP=$(o api_container_app)"
echo "API_URL=$(o api_url)"
echo "WEB_URL=$(o web_url)"
echo "WEB_STORAGE=$(o web_storage_account)"
echo "ENTRA_TENANT_ID=$(o entra_tenant_id)"
echo "ENTRA_CLIENT_ID=$(o entra_client_id)"
echo "ENTRA_API_SCOPE=$(o entra_api_scope)"
