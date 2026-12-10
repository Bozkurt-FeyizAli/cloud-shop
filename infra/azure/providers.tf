# Subscription comes from ARM_SUBSCRIPTION_ID (locally: az CLI login; in CI: OIDC).
provider "azurerm" {
  features {}

  # We register only the providers we need (below) instead of the large default set.
  resource_provider_registrations = "none"

  # Storage data-plane calls use Entra ID, because shared keys are disabled on our accounts.
  storage_use_azuread = true
}

provider "azuread" {}

provider "azapi" {}
