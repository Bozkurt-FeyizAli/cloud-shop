#!/usr/bin/env bash
# Creates the Azure Storage container that holds the Terraform state of BOTH stacks
# (infra/azure and infra/aws). This is the only resource made outside Terraform:
# Terraform cannot keep its state in a resource it has not created yet (chicken and egg).
#
# Security: no storage keys are used anywhere. Shared-key access is disabled, so Terraform
# reaches the state with Entra ID (use_azuread_auth) and needs "Storage Blob Data Contributor".
# Versioning + soft delete let us recover an older state if something goes wrong.
#
# Usage:  SA=<globally-unique-name> bash infra/bootstrap/state-storage.sh
set -euo pipefail

LOCATION="${LOCATION:-francecentral}"   # Azure for Students only allows a few EU regions
RG="${RG:-rg-cloudshop-tfstate}"
SA="${SA:?set SA to a globally unique storage account name (3-24 lowercase letters/digits)}"
CONTAINER="tfstate"

echo "Resource group $RG ($LOCATION)"
az group create -n "$RG" -l "$LOCATION" --tags project=cloud-shop purpose=tfstate managed-by=bootstrap-script -o none

echo "Storage account $SA"
az storage account create -n "$SA" -g "$RG" -l "$LOCATION" \
  --sku Standard_LRS --kind StorageV2 --https-only true --min-tls-version TLS1_2 \
  --allow-blob-public-access false --allow-shared-key-access false \
  --tags project=cloud-shop purpose=tfstate -o none

az storage account blob-service-properties update --account-name "$SA" -g "$RG" \
  --enable-versioning true --enable-delete-retention true --delete-retention-days 14 -o none

echo "Giving the signed-in user data access to the state"
ME="$(az ad signed-in-user show --query id -o tsv)"
SCOPE="$(az storage account show -n "$SA" -g "$RG" --query id -o tsv)"
az role assignment create --assignee-object-id "$ME" --assignee-principal-type User \
  --role "Storage Blob Data Contributor" --scope "$SCOPE" -o none 2>/dev/null || true

echo "Container $CONTAINER (waits for the role assignment to propagate)"
for i in $(seq 1 20); do
  if az storage container create --account-name "$SA" -n "$CONTAINER" --auth-mode login -o none 2>/dev/null; then
    echo "Done. Put these into infra/*/backend.hcl:"
    echo "  resource_group_name  = \"$RG\""
    echo "  storage_account_name = \"$SA\""
    exit 0
  fi
  sleep 15
done
echo "Container creation still failing after 5 minutes (role propagation?). Re-run the script." >&2
exit 1
