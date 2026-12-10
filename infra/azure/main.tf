locals {
  tags = {
    project    = "cloud-shop"
    managed-by = "terraform"
  }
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
