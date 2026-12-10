# Credentials: locally the "cloud-shop" profile (AWS_PROFILE, from `aws login`);
# in CI a role assumed through GitHub OIDC. Nothing is hard-coded here.
provider "aws" {
  region = var.region

  default_tags {
    tags = {
      project    = "cloud-shop"
      managed-by = "terraform"
    }
  }
}
