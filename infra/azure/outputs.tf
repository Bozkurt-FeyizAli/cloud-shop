output "resource_group" {
  value = azurerm_resource_group.main.name
}

output "api_url" {
  value = "https://${azurerm_container_app.api.ingress[0].fqdn}"
}

output "api_container_app" {
  value = azurerm_container_app.api.name
}

output "web_url" {
  value = trimsuffix(azurerm_storage_account.web.primary_web_endpoint, "/")
}

output "web_storage_account" {
  value = azurerm_storage_account.web.name
}

output "key_vault" {
  value = azurerm_key_vault.main.name
}

output "mysql_server" {
  value = azurerm_mysql_flexible_server.main.fqdn
}
