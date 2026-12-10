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
