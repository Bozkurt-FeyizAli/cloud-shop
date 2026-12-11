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

# Values the front end needs at build time (all public identifiers, not secrets).
output "entra_tenant_id" {
  value = data.azuread_client_config.current.tenant_id
}

output "entra_client_id" {
  value = azuread_application.shop.client_id
}

output "entra_api_scope" {
  value = "api://${azuread_application.shop.client_id}/access_as_user"
}

# Used by the AWS stack to trust this identity (sub claim of its Entra tokens).
output "api_identity_principal_id" {
  value = azurerm_user_assigned_identity.api.principal_id
}

# Audience (aud claim) of the tokens the API presents to AWS STS.
output "aws_federation_audience" {
  value = azuread_application_identifier_uri.aws_federation.identifier_uri
}
