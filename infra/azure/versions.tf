terraform {
  required_version = ">= 1.11" # write-only arguments (secrets kept out of state)

  required_providers {
    azurerm = {
      source  = "hashicorp/azurerm"
      version = "~> 4.0"
    }
    azuread = {
      source  = "hashicorp/azuread"
      version = "~> 3.0"
    }
    random = {
      source  = "hashicorp/random"
      version = "~> 3.7" # ephemeral random_password
    }
    # Used only where azurerm has no argument yet (Container Apps environment mode).
    azapi = {
      source  = "Azure/azapi"
      version = "~> 2.0"
    }
    time = {
      source  = "hashicorp/time"
      version = "~> 0.12"
    }
  }

  # Values in backend.hcl:  terraform init -backend-config=backend.hcl
  backend "azurerm" {}
}
