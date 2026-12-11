data "aws_caller_identity" "current" {}

# Outputs of the Azure stack (tenant, the API's managed identity, the website origin).
# Both stacks keep their state in the same Azure Storage container.
data "terraform_remote_state" "azure" {
  backend = "azurerm"
  config = {
    resource_group_name  = "rg-cloudshop-tfstate"
    storage_account_name = "stcloudshoptf03737"
    container_name       = "tfstate"
    key                  = "azure.tfstate"
    use_azuread_auth     = true
  }
}

locals {
  azure = data.terraform_remote_state.azure.outputs
  # v1 Entra token issuer (no scheme; trailing slash is part of the issuer)
  entra_issuer   = "sts.windows.net/${local.azure.entra_tenant_id}/"
  entra_audience = local.azure.aws_federation_audience
  web_origins    = [local.azure.web_url, "http://localhost:4200"]
  bucket_name    = "${var.project}-images-${random_string.suffix.result}"
  lambda_name    = "${var.project}-thumbnail"
  lambda_src_dir = "${path.module}/../../functions/thumbnail/build"
}

resource "random_string" "suffix" {
  length  = 6
  upper   = false
  special = false
}
