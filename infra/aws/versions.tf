terraform {
  required_version = ">= 1.9"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.0"
    }
    archive = {
      source  = "hashicorp/archive"
      version = "~> 2.7"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.7"
    }
  }

  # State lives in the same Azure Storage container as the Azure stack (key aws.tfstate).
  # Values in backend.hcl:  terraform init -backend-config=backend.hcl
  backend "azurerm" {}
}
