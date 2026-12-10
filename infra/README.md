# Infrastructure

Two Terraform stacks, one per cloud. Both keep their state in the same Azure Storage container
(`azure.tfstate`, `aws.tfstate`), created once by `bootstrap/state-storage.sh`.

```bash
az login                                   # Azure (also used for the state)
aws login --profile cloud-shop             # AWS (short-lived credentials)
export ARM_SUBSCRIPTION_ID=$(az account show --query id -o tsv)
export AWS_PROFILE=cloud-shop

terraform -chdir=infra/azure init -backend-config=backend.hcl
terraform -chdir=infra/azure plan

terraform -chdir=infra/aws init -backend-config=backend.hcl
terraform -chdir=infra/aws plan
```

Regions: Azure `polandcentral` (student subscription policy + MySQL availability),
AWS `eu-central-1`.

## Saving money between work sessions

MySQL is the only resource that costs money while idle (if the free offer does not apply).
Stop it when not working; Azure starts it again automatically after 30 days.

```bash
az mysql flexible-server stop  -g rg-cloudshop -n mysql-cloudshop-sekri
az mysql flexible-server start -g rg-cloudshop -n mysql-cloudshop-sekri
```

The API scales to zero by itself. After the demo: `terraform destroy` in both stacks.

## Checks worth showing in the demo

```bash
# environment mode chosen through azapi (default would be "Express")
az containerapp env show -g rg-cloudshop -n cae-cloudshop --query properties.environmentMode
# the app holds only a Key Vault reference, no secret value
az containerapp show -g rg-cloudshop -n ca-cloudshop-api --query "properties.configuration.secrets"
# the MySQL password is write-only: nothing in the state
terraform -chdir=infra/azure state show azurerm_mysql_flexible_server.main | grep -i password
```
