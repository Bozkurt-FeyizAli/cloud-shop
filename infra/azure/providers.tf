# Subscription comes from ARM_SUBSCRIPTION_ID (locally: az CLI login; in CI: OIDC).
provider "azurerm" {
  features {}

  # We register only the providers we need (below) instead of the large default set.
  resource_provider_registrations = "none"
}

provider "azuread" {}
