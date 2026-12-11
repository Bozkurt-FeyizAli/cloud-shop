variable "region" {
  description = "AWS region (Frankfurt, close to the Azure resources in Paris)."
  type        = string
  default     = "eu-central-1"
}

variable "project" {
  description = "Short name used in resource names."
  type        = string
  default     = "cloudshop"
}

variable "entra_token_audience" {
  description = "aud claim of the managed identity token the API sends to AWS STS."
  type        = string
  default     = "api://AzureADTokenExchange"
}
