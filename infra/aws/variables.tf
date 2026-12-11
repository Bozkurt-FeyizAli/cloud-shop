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


variable "entra_tls_thumbprints" {
  description = <<-EOT
    SHA-1 thumbprints of the CA certificates in the chains served by login.microsoftonline.com
    (checked 2026-12-11). Re-check if token validation starts failing after Microsoft rotates CAs:
    see infra/README.md.
  EOT
  type        = list(string)
  default = [
    "b5ee89e77326ab2bf1775bd99c19a28947ff8184", # chain A, top intermediate
    "27e6663299d340dfe54571ceccec01be74495dc6", # chain A, issuing CA
    "1b511abead59c6ce207077c0bf0e0043b1382612", # chain B issuing CA (also sts.windows.net, login.windows.net)
    "df3c24f9bfd666761b268073fe06d1cc8d4f82a4", # common root (DigiCert Global Root G2)
  ]
}
