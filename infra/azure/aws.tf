# Outputs of the AWS stack (image bucket, IAM role the API assumes). On the very first run the
# AWS stack does not exist yet, so empty defaults keep this stack working; image upload is then
# simply disabled in the API until the AWS stack is applied and this stack is applied again.
data "terraform_remote_state" "aws" {
  backend = "azurerm"
  config = {
    resource_group_name  = "rg-cloudshop-tfstate"
    storage_account_name = "stcloudshoptf03737"
    container_name       = "tfstate"
    key                  = "aws.tfstate"
    use_azuread_auth     = true
  }
  defaults = {
    region        = ""
    images_bucket = ""
    api_role_arn  = ""
  }
}

locals {
  aws = data.terraform_remote_state.aws.outputs
}
