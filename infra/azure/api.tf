# Identity of the API container: used to read Key Vault secrets (no passwords in settings).
resource "azurerm_user_assigned_identity" "api" {
  name                = "id-${var.project}-api"
  location            = azurerm_resource_group.main.location
  resource_group_name = azurerm_resource_group.main.name
  tags                = local.tags
}

# New environments in this region default to "Express" mode, which rejects Key Vault secret
# references. azurerm cannot set the mode yet, so the environment is created through azapi
# with environmentMode = WorkloadProfiles and the free-tier "Consumption" profile (still scales
# to zero). See docs/decisions.md D15.
resource "azapi_resource" "cae" {
  type      = "Microsoft.App/managedEnvironments@2026-07-01"
  name      = "cae-${var.project}"
  parent_id = azurerm_resource_group.main.id
  location  = azurerm_resource_group.main.location
  tags      = local.tags

  schema_validation_enabled = false # API version newer than azapi's bundled schemas

  body = {
    properties = {
      environmentMode = "WorkloadProfiles"
      workloadProfiles = [{
        name                = "Consumption"
        workloadProfileType = "Consumption"
      }]
      # Logs go through Azure Monitor diagnostic settings (no workspace key in config/state).
      appLogsConfiguration = {
        destination = "azure-monitor"
      }
    }
  }

  depends_on = [azurerm_resource_provider_registration.this]
}

resource "azurerm_monitor_diagnostic_setting" "cae_logs" {
  name                       = "to-log-analytics"
  target_resource_id         = azapi_resource.cae.id
  log_analytics_workspace_id = azurerm_log_analytics_workspace.main.id

  enabled_log {
    category_group = "allLogs"
  }
}

resource "azurerm_container_app" "api" {
  name                         = "ca-${var.project}-api"
  container_app_environment_id = azapi_resource.cae.id
  resource_group_name          = azurerm_resource_group.main.name
  revision_mode                = "Single"
  workload_profile_name        = "Consumption"
  tags                         = local.tags

  identity {
    type         = "UserAssigned"
    identity_ids = [azurerm_user_assigned_identity.api.id]
  }

  # The value is NOT copied here: Container Apps fetches it from Key Vault with the identity.
  secret {
    name                = "db-password"
    identity            = azurerm_user_assigned_identity.api.id
    key_vault_secret_id = azurerm_key_vault_secret.db_password.versionless_id
  }

  ingress {
    external_enabled = true
    target_port      = 8080
    transport        = "auto"
    traffic_weight {
      latest_revision = true
      percentage      = 100
    }
  }

  template {
    min_replicas = 0 # scale to zero when nobody uses the shop
    max_replicas = 1

    container {
      name   = "api"
      image  = var.api_image
      cpu    = 0.5
      memory = "1Gi"

      env {
        name  = "DB_URL"
        value = "jdbc:mysql://${azurerm_mysql_flexible_server.main.fqdn}:3306/${azurerm_mysql_flexible_database.shop.name}?sslMode=REQUIRED&serverTimezone=UTC"
      }
      env {
        name  = "DB_USERNAME"
        value = azurerm_mysql_flexible_server.main.administrator_login
      }
      env {
        name        = "DB_PASSWORD"
        secret_name = "db-password"
      }
      env {
        name  = "ENTRA_TENANT_ID"
        value = data.azuread_client_config.current.tenant_id
      }
      env {
        name  = "ENTRA_API_CLIENT_ID"
        value = azuread_application.shop.client_id
      }
      # Product images on AWS S3, reached with keyless cross-cloud federation (D6):
      # the managed identity (AZURE_CLIENT_ID) gets an Entra token for AWS_FEDERATION_AUDIENCE,
      # AWS STS exchanges it for
      # short-lived credentials of AWS_ROLE_ARN.
      env {
        name  = "AZURE_CLIENT_ID"
        value = azurerm_user_assigned_identity.api.client_id
      }
      env {
        name  = "AWS_FEDERATION_AUDIENCE"
        value = azuread_application_identifier_uri.aws_federation.identifier_uri
      }
      env {
        name  = "AWS_REGION"
        value = local.aws.region
      }
      env {
        name  = "IMAGES_BUCKET"
        value = local.aws.images_bucket
      }
      env {
        name  = "AWS_ROLE_ARN"
        value = local.aws.api_role_arn
      }
      env {
        name  = "CORS_ALLOWED_ORIGINS"
        value = trimsuffix(azurerm_storage_account.web.primary_web_endpoint, "/")
      }
    }
  }

  lifecycle {
    # CI owns the running image (deploys new versions); Terraform owns everything else.
    ignore_changes = [template[0].container[0].image]
  }

  depends_on = [time_sleep.kv_rbac]
}
