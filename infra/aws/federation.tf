# Cross-cloud trust without keys: AWS trusts tokens that Microsoft Entra ID issues to the API's
# Azure managed identity. The API exchanges such a token for short-lived AWS credentials
# (sts:AssumeRoleWithWebIdentity). See docs/decisions.md D6.

resource "aws_iam_openid_connect_provider" "entra" {
  url            = "https://${local.entra_issuer}"
  client_id_list = [var.entra_token_audience]
}

resource "aws_iam_role" "api" {
  name                 = "${var.project}-api-from-azure"
  max_session_duration = 3600
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Federated = aws_iam_openid_connect_provider.entra.arn }
      Action    = "sts:AssumeRoleWithWebIdentity"
      Condition = {
        StringEquals = {
          "${local.entra_issuer}:aud" = var.entra_token_audience
          # only the API's managed identity (its object id) may assume this role
          "${local.entra_issuer}:sub" = local.azure.api_identity_principal_id
        }
      }
    }]
  })
}

# The API only creates presigned URLs: upload originals, read originals and thumbnails.
resource "aws_iam_role_policy" "api" {
  name = "images"
  role = aws_iam_role.api.id
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      { Effect = "Allow", Action = ["s3:PutObject"], Resource = "${aws_s3_bucket.images.arn}/uploads/*" },
      {
        Effect   = "Allow"
        Action   = ["s3:GetObject"]
        Resource = ["${aws_s3_bucket.images.arn}/uploads/*", "${aws_s3_bucket.images.arn}/thumbs/*"]
      },
    ]
  })
}
