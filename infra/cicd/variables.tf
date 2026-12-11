variable "github_subject_repo" {
  description = <<-EOT
    Repository part of the "sub" claim in GitHub's OIDC token. GitHub uses the immutable format
    owner@<owner-id>/repo@<repo-id> for this repository (seen in AWS CloudTrail), so a deleted
    and re-created repository with the same name could not reuse this trust. The ids are public.
  EOT
  type        = string
  default     = "Bozkurt-FeyizAli@153587792/cloud-shop@1491302513"
}

variable "admin_object_ids" {
  description = "Entra object ids of the human operators (owners of the app registrations)."
  type        = list(string)
}

variable "aws_region" {
  type    = string
  default = "eu-central-1"
}
