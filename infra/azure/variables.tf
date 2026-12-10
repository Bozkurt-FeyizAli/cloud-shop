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

variable "api_image" {
  description = <<-EOT
    Container image of the API. Terraform only sets the first image (a placeholder that
    listens on 8080); the CI pipeline deploys the real image from GHCR afterwards.
  EOT
  type        = string
  default     = "docker.io/nginxinc/nginx-unprivileged:alpine"
}

variable "db_password_version" {
  description = "Bump this number to rotate the MySQL admin password (write-only, never in state)."
  type        = number
  default     = 1
}

variable "admin_object_ids" {
  description = "Entra object ids of users who get the Admin app role (set via TF_VAR_admin_object_ids)."
  type        = list(string)
  default     = []
}
