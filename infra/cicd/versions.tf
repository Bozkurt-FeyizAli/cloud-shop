# Identities that GitHub Actions uses to reach Azure and AWS (OIDC, no stored keys).
# Applied ONLY locally by the project owner, never by the pipeline itself, so the pipeline
# cannot change its own permissions. State: cicd.tfstate in the shared container.
terraform {
  required_version = ">= 1.11"

  required_providers {
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "~> 4.0"
    }
    azuread = {
      source  = "hashicorp/azuread"
      version = "~> 3.0"
    }
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
  }

  backend "azurerm" {}
}

provider "azurerm" {
  features {}
  resource_provider_registrations = "none"
}

provider "azuread" {}

provider "aws" {
  region = var.aws_region
  default_tags {
    tags = { project = "cloud-shop", managed-by = "terraform", stack = "cicd" }
  }
}
