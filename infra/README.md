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
