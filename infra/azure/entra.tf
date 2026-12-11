# Microsoft Entra ID: one app registration acts as both the SPA (sign-in) and the API
# (audience of the access token). See docs/decisions.md D3.

data "azuread_client_config" "current" {}

resource "random_uuid" "scope_access_as_user" {}
resource "random_uuid" "role_admin" {}

resource "azuread_application" "shop" {
  display_name     = "Cloud Shop"
  sign_in_audience = "AzureADMyOrg" # only accounts of this directory
  owners           = [data.azuread_client_config.current.object_id]

  api {
    # v2 tokens: issuer https://login.microsoftonline.com/<tenant>/v2.0, audience = client id
    requested_access_token_version = 2

    oauth2_permission_scope {
      id                         = random_uuid.scope_access_as_user.result
      value                      = "access_as_user"
      type                       = "User"
      enabled                    = true
      admin_consent_display_name = "Use Cloud Shop as the signed-in user"
      admin_consent_description  = "Lets the Cloud Shop web app call the Cloud Shop API for the signed-in user."
      user_consent_display_name  = "Use Cloud Shop as you"
      user_consent_description   = "Lets Cloud Shop call its API on your behalf (cart, orders)."
    }
  }

  # Shows up as "roles": ["Admin"] in the token; the API maps it to ROLE_Admin.
  app_role {
    id                   = random_uuid.role_admin.result
    value                = "Admin"
    display_name         = "Admin"
    description          = "Can manage products, categories and see all orders."
    allowed_member_types = ["User"]
    enabled              = true
  }

  single_page_application {
    redirect_uris = [
      "${trimsuffix(azurerm_storage_account.web.primary_web_endpoint, "/")}/",
      "http://localhost:4200/",
    ]
  }

  # Make sure name and username are in the access token (used for the users table).
  optional_claims {
    access_token {
      name = "preferred_username"
    }
  }

  lifecycle {
    # identifier_uris is managed by azuread_application_identifier_uri below
    ignore_changes = [identifier_uris]
  }
}

# api://<client-id> as the API's identifier (needs the client id, so it is a separate resource).
resource "azuread_application_identifier_uri" "shop" {
  application_id = azuread_application.shop.id
  identifier_uri = "api://${azuread_application.shop.client_id}"
}

resource "azuread_service_principal" "shop" {
  client_id = azuread_application.shop.client_id
  owners    = [data.azuread_client_config.current.object_id]
}

# The SPA calls its own API: grant the delegated scope tenant-wide so users are not asked
# to consent on first sign-in.
resource "azuread_service_principal_delegated_permission_grant" "self" {
  service_principal_object_id          = azuread_service_principal.shop.object_id
  resource_service_principal_object_id = azuread_service_principal.shop.object_id
  claim_values                         = ["access_as_user"]
}

# Admin role for the listed users (object ids come from a variable, not from the repo).
resource "azuread_app_role_assignment" "admin" {
  for_each            = toset(var.admin_object_ids)
  app_role_id         = random_uuid.role_admin.result
  principal_object_id = each.value
  resource_object_id  = azuread_service_principal.shop.object_id
}

# --- Keyless Azure -> AWS federation (docs/decisions.md D6, D18) ---------------------------
# The API's managed identity asks Entra for a token whose audience is this app. Tokens are
# version 1 (issuer https://sts.windows.net/<tenant>/), the format AWS IAM validates reliably
# for Entra. No secrets: the app has no credentials, it only names the audience.
resource "azuread_application" "aws_federation" {
  display_name     = "Cloud Shop - AWS federation"
  sign_in_audience = "AzureADMyOrg"
  owners           = [data.azuread_client_config.current.object_id]

  api {
    requested_access_token_version = 1
  }

  lifecycle {
    ignore_changes = [identifier_uris]
  }
}

resource "azuread_application_identifier_uri" "aws_federation" {
  application_id = azuread_application.aws_federation.id
  identifier_uri = "api://${azuread_application.aws_federation.client_id}"
}

# A service principal is needed so Entra can issue tokens for this audience.
resource "azuread_service_principal" "aws_federation" {
  client_id = azuread_application.aws_federation.client_id
  owners    = [data.azuread_client_config.current.object_id]
}
