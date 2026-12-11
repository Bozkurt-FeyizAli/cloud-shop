data "azurerm_subscription" "current" {}

locals {
  # Subjects GitHub puts into its OIDC token. Only these two may sign in:
  #   pull requests of this repo  -> terraform plan
  #   jobs in the "production" environment (main branch only) -> apply + deploy
  github_subjects = {
    pull-request = "repo:${var.github_subject_repo}:pull_request"
    production   = "repo:${var.github_subject_repo}:environment:production"
  }
}

resource "azuread_application" "github" {
  display_name     = "Cloud Shop - GitHub Actions"
  sign_in_audience = "AzureADMyOrg"
  owners           = var.admin_object_ids
}

resource "azuread_service_principal" "github" {
  client_id = azuread_application.github.client_id
  owners    = var.admin_object_ids
}

# Workload identity federation: Entra accepts GitHub's OIDC token instead of a client secret.
resource "azuread_application_federated_identity_credential" "github" {
  for_each       = local.github_subjects
  application_id = azuread_application.github.id
  display_name   = "github-${each.key}"
  issuer         = "https://token.actions.githubusercontent.com"
  subject        = each.value
  audiences      = ["api://AzureADTokenExchange"]
}

# ---- Azure RBAC -------------------------------------------------------------------------
# Contributor on the subscription: create/update everything in infra/azure and register
# resource providers. Trade-off for a one-person student subscription (docs/decisions.md D19).
resource "azurerm_role_assignment" "github_contributor" {
  scope                = data.azurerm_subscription.current.id
  role_definition_name = "Contributor"
  principal_id         = azuread_service_principal.github.object_id
}

# infra/azure creates role assignments (Key Vault, storage) inside the app's resource group.
resource "azurerm_role_assignment" "github_rbac_admin" {
  scope                = "${data.azurerm_subscription.current.id}/resourceGroups/rg-cloudshop"
  role_definition_name = "Role Based Access Control Administrator"
  principal_id         = azuread_service_principal.github.object_id
}

# Read/write the Terraform state (blob lease = lock). Shared keys are disabled on that account.
data "azurerm_storage_account" "tfstate" {
  name                = "stcloudshoptf03737"
  resource_group_name = "rg-cloudshop-tfstate"
}

resource "azurerm_role_assignment" "github_state" {
  scope                = data.azurerm_storage_account.tfstate.id
  role_definition_name = "Storage Blob Data Contributor"
  principal_id         = azuread_service_principal.github.object_id
}

# ---- Microsoft Graph application permissions -------------------------------------------
# infra/azure manages the app registrations (it is an owner of them), the Admin role
# assignment and the tenant-wide consent grant.
data "azuread_application_published_app_ids" "well_known" {}

data "azuread_service_principal" "msgraph" {
  client_id = data.azuread_application_published_app_ids.well_known.result["MicrosoftGraph"]
}

resource "azuread_app_role_assignment" "github_graph" {
  for_each = toset([
    "Application.ReadWrite.OwnedBy",          # update the app registrations it owns
    "Application.Read.All",                   # look up service principals (e.g. Graph itself)
    "AppRoleAssignment.ReadWrite.All",        # Admin app role assignment
    "DelegatedPermissionGrant.ReadWrite.All", # tenant-wide consent for the SPA
  ])
  app_role_id         = data.azuread_service_principal.msgraph.app_role_ids[each.value]
  principal_object_id = azuread_service_principal.github.object_id
  resource_object_id  = data.azuread_service_principal.msgraph.object_id
}
