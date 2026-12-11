# Front end: Angular build served by Azure Storage "static website" (the $web container).
# Static Web Apps is not allowed in this subscription's regions (decisions D12).
resource "azurerm_storage_account" "web" {
  name                            = "stcloudshopweb${local.suffix}"
  location                        = azurerm_resource_group.main.location
  resource_group_name             = azurerm_resource_group.main.name
  account_tier                    = "Standard"
  account_replication_type        = "LRS"
  min_tls_version                 = "TLS1_2"
  https_traffic_only_enabled      = true
  allow_nested_items_to_be_public = false # the website endpoint is public, blobs are not
  shared_access_key_enabled       = false # uploads use Entra ID (CI identity / my login)
  tags                            = local.tags
}

resource "azurerm_storage_account_static_website" "web" {
  storage_account_id = azurerm_storage_account.web.id
  index_document     = "index.html"
  error_404_document = "index.html" # Angular routes (/products/1) are resolved in the browser
}

# Lets the deployers upload the built site with `az storage blob upload-batch --auth-mode login`.
resource "azurerm_role_assignment" "deployer_web_upload" {
  for_each             = local.deployers
  scope                = azurerm_storage_account.web.id
  role_definition_name = "Storage Blob Data Contributor"
  principal_id         = each.value
}
