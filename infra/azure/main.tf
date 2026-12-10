locals {
  tags = {
    project    = "cloud-shop"
    managed-by = "terraform"
  }
  # Globally unique names (Key Vault, storage, MySQL) get a short stable suffix.
  suffix = random_string.suffix.result
}

data "azurerm_client_config" "current" {}

resource "random_string" "suffix" {
  length  = 5
  upper   = false
  special = false
}

# Resource providers that were not registered on the student subscription yet.
resource "azurerm_resource_provider_registration" "this" {
  for_each = toset(["Microsoft.App", "Microsoft.DBforMySQL", "Microsoft.KeyVault"])
  name     = each.value
}

resource "azurerm_resource_group" "main" {
  name     = "rg-${var.project}"
  location = var.location
  tags     = local.tags
}
