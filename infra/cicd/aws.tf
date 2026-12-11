# GitHub as an identity provider in AWS IAM. AWS already trusts GitHub's certificate chain,
# so no thumbprints are needed.
resource "aws_iam_openid_connect_provider" "github" {
  url            = "https://token.actions.githubusercontent.com"
  client_id_list = ["sts.amazonaws.com"]
}

data "aws_caller_identity" "current" {}

locals {
  gh = "token.actions.githubusercontent.com"
}

# --- Pull requests: read-only (terraform plan) --------------------------------------------
resource "aws_iam_role" "github_plan" {
  name = "cloudshop-github-plan"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Federated = aws_iam_openid_connect_provider.github.arn }
      Action    = "sts:AssumeRoleWithWebIdentity"
      Condition = {
        StringEquals = {
          "${local.gh}:aud" = "sts.amazonaws.com"
          "${local.gh}:sub" = local.github_subjects["pull-request"]
        }
      }
    }]
  })
}

resource "aws_iam_role_policy_attachment" "github_plan" {
  role       = aws_iam_role.github_plan.name
  policy_arn = "arn:aws:iam::aws:policy/ReadOnlyAccess"
}

# --- main branch / production environment: apply + deploy --------------------------------
resource "aws_iam_role" "github_deploy" {
  name = "cloudshop-github-deploy"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Federated = aws_iam_openid_connect_provider.github.arn }
      Action    = "sts:AssumeRoleWithWebIdentity"
      Condition = {
        StringEquals = {
          "${local.gh}:aud" = "sts.amazonaws.com"
          "${local.gh}:sub" = local.github_subjects["production"]
        }
      }
    }]
  })
}

# Everything except IAM (S3, Lambda, CloudWatch Logs, ...).
resource "aws_iam_role_policy_attachment" "github_deploy_poweruser" {
  role       = aws_iam_role.github_deploy.name
  policy_arn = "arn:aws:iam::aws:policy/PowerUserAccess"
}

# IAM only for the app's own roles and the Entra identity provider, NOT for these GitHub
# roles: the pipeline cannot widen its own permissions.
resource "aws_iam_role_policy" "github_deploy_iam" {
  name = "app-iam-only"
  role = aws_iam_role.github_deploy.id
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      {
        Sid      = "ReadIam"
        Effect   = "Allow"
        Action   = ["iam:Get*", "iam:List*"]
        Resource = "*"
      },
      {
        Sid    = "ManageAppRoles"
        Effect = "Allow"
        Action = [
          "iam:CreateRole", "iam:DeleteRole", "iam:UpdateRole", "iam:UpdateAssumeRolePolicy",
          "iam:TagRole", "iam:UntagRole", "iam:PutRolePolicy", "iam:DeleteRolePolicy",
          "iam:AttachRolePolicy", "iam:DetachRolePolicy", "iam:PassRole",
        ]
        Resource = [
          "arn:aws:iam::${data.aws_caller_identity.current.account_id}:role/cloudshop-thumbnail-role",
          "arn:aws:iam::${data.aws_caller_identity.current.account_id}:role/cloudshop-api-from-azure",
        ]
      },
      {
        Sid    = "ManageEntraProvider"
        Effect = "Allow"
        Action = [
          "iam:CreateOpenIDConnectProvider", "iam:DeleteOpenIDConnectProvider",
          "iam:UpdateOpenIDConnectProviderThumbprint", "iam:AddClientIDToOpenIDConnectProvider",
          "iam:RemoveClientIDFromOpenIDConnectProvider", "iam:TagOpenIDConnectProvider",
          "iam:UntagOpenIDConnectProvider",
        ]
        Resource = "arn:aws:iam::${data.aws_caller_identity.current.account_id}:oidc-provider/sts.windows.net/*"
      },
    ]
  })
}
