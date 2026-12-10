variable "location" {
  description = "Azure region. Azure for Students only allows a few regions (policy)."
  type        = string
  default     = "polandcentral" # MySQL Flexible B1ms is only offered in polandcentral/spaincentral here
}

variable "project" {
  description = "Short name used in resource names and tags."
  type        = string
  default     = "cloudshop"
}
