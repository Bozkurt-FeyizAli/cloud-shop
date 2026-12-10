# MySQL Flexible Server, smallest burstable size. Only polandcentral/spaincentral offer B1ms
# on this subscription (see docs/decisions.md D10).
resource "azurerm_mysql_flexible_server" "main" {
  name                = "mysql-${var.project}-${local.suffix}"
  location            = azurerm_resource_group.main.location
  resource_group_name = azurerm_resource_group.main.name
  sku_name            = "B_Standard_B1ms"
  version             = "8.0.21"

  administrator_login = "shopadmin"
  # Same ephemeral value as the Key Vault secret above; write-only, never in state.
  administrator_password_wo         = ephemeral.random_password.db.result
  administrator_password_wo_version = var.db_password_version

  backup_retention_days        = 1
  geo_redundant_backup_enabled = false

  storage {
    size_gb           = 20
    auto_grow_enabled = false
  }

  tags = local.tags

  lifecycle {
    ignore_changes = [zone]
  }

  depends_on = [azurerm_resource_provider_registration.this]
}

resource "azurerm_mysql_flexible_database" "shop" {
  name                = "shop"
  resource_group_name = azurerm_resource_group.main.name
  server_name         = azurerm_mysql_flexible_server.main.name
  charset             = "utf8mb4"
  collation           = "utf8mb4_unicode_ci"
}

# "Allow Azure services": Container Apps (consumption) has no fixed outbound IP. A private
# VNet would be stricter but needs a dedicated environment and costs more (decisions D13).
# TLS is enforced by the server (require_secure_transport = ON by default).
resource "azurerm_mysql_flexible_server_firewall_rule" "azure_services" {
  name                = "allow-azure-services"
  resource_group_name = azurerm_resource_group.main.name
  server_name         = azurerm_mysql_flexible_server.main.name
  start_ip_address    = "0.0.0.0"
  end_ip_address      = "0.0.0.0"
}
