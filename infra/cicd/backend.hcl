# Same state container as the other stacks (see ../bootstrap/state-storage.sh).
resource_group_name  = "rg-cloudshop-tfstate"
storage_account_name = "stcloudshoptf03737"
container_name       = "tfstate"
key                  = "cicd.tfstate"
use_azuread_auth     = true
