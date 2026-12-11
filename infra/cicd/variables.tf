variable "github_repository" {
  description = "owner/name of the GitHub repository allowed to sign in."
  type        = string
  default     = "Bozkurt-FeyizAli/cloud-shop"
}

variable "admin_object_ids" {
  description = "Entra object ids of the human operators (owners of the app registrations)."
  type        = list(string)
}

variable "aws_region" {
  type    = string
  default = "eu-central-1"
}
