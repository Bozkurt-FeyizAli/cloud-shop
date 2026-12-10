# Secrets live only here. Access is by Azure RBAC (no access policies, no keys in app settings).
resource "azurerm_key_vault" "main" {
  name                       = "kv-${var.project}-${local.suffix}"
  location                   = azurerm_resource_group.main.location
  resource_group_name        = azurerm_resource_group.main.name
  tenant_id                  = data.azurerm_client_config.current.tenant_id
  sku_name                   = "standard"
  rbac_authorization_enabled = true
  soft_delete_retention_days = 7
  purge_protection_enabled   = false # so `terraform destroy` really cleans up after the demo
  tags                       = local.tags

  depends_on = [azurerm_resource_provider_registration.this]
}

# Whoever runs Terraform (me locally, the CI identity in GitHub Actions) may write secrets.
resource "azurerm_role_assignment" "deployer_kv_secrets" {
  scope                = azurerm_key_vault.main.id
  role_definition_name = "Key Vault Secrets Officer"
  principal_id         = data.azurerm_client_config.current.object_id
}

# The API's identity may only read secrets.
resource "azurerm_role_assignment" "api_kv_secrets" {
  scope                = azurerm_key_vault.main.id
  role_definition_name = "Key Vault Secrets User"
  principal_id         = azurerm_user_assigned_identity.api.principal_id
}

# RBAC changes take a little while to reach Key Vault.
resource "time_sleep" "kv_rbac" {
  depends_on      = [azurerm_role_assignment.deployer_kv_secrets, azurerm_role_assignment.api_kv_secrets]
  create_duration = "60s"
}

# Ephemeral: generated during apply, never written to the Terraform state or plan.
ephemeral "random_password" "db" {
  length           = 32
  special          = true
  override_special = "-_.~"
}

resource "azurerm_key_vault_secret" "db_password" {
  name             = "db-password"
  key_vault_id     = azurerm_key_vault.main.id
  value_wo         = ephemeral.random_password.db.result # write-only: not stored in state
  value_wo_version = var.db_password_version
  content_type     = "MySQL admin password"

  depends_on = [time_sleep.kv_rbac]
}
