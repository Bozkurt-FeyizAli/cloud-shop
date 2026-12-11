# Who deploys this stack: the human operators (admin_object_ids) and the GitHub Actions
# identity from infra/cicd. Both must own the app registrations and may write secrets / upload
# the website, no matter who runs Terraform (data.*_client_config would flip between them).
data "terraform_remote_state" "cicd" {
  backend = "azurerm"
  config = {
    resource_group_name  = "rg-cloudshop-tfstate"
    storage_account_name = "stcloudshoptf03737"
    container_name       = "tfstate"
    key                  = "cicd.tfstate"
    use_azuread_auth     = true
  }
  defaults = {
    github_principal_object_id = ""
  }
}

locals {
  ci_principal = data.terraform_remote_state.cicd.outputs.github_principal_object_id
  deployers = merge(
    { for i, id in var.admin_object_ids : "operator-${i}" => id },
    local.ci_principal == "" ? {} : { github = local.ci_principal },
  )
  owners = values(local.deployers)
}

# Role assignments were single resources before the pipeline existed; keep them (no re-create).
moved {
  from = azurerm_role_assignment.deployer_kv_secrets
  to   = azurerm_role_assignment.deployer_kv_secrets["operator-0"]
}

moved {
  from = azurerm_role_assignment.deployer_web_upload
  to   = azurerm_role_assignment.deployer_web_upload["operator-0"]
}
