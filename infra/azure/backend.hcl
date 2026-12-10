# Remote state (shared by both stacks, different keys). Not secret: access needs Entra ID
# plus "Storage Blob Data Contributor"; shared keys are disabled on the account.
# Created by ../bootstrap/state-storage.sh
resource_group_name  = "rg-cloudshop-tfstate"
storage_account_name = "stcloudshoptf03737"
container_name       = "tfstate"
key                  = "azure.tfstate"
use_azuread_auth     = true
