# Values for the GitHub repository secrets (README "Deploy" section). None of them is a
# credential; they are stored as secrets only so GitHub masks them in public logs.
output "AZURE_CLIENT_ID" {
  value = azuread_application.github.client_id
}

output "AZURE_TENANT_ID" {
  value = data.azurerm_subscription.current.tenant_id
}

output "AZURE_SUBSCRIPTION_ID" {
  value = data.azurerm_subscription.current.subscription_id
}

output "AWS_PLAN_ROLE_ARN" {
  value = aws_iam_role.github_plan.arn
}

output "AWS_DEPLOY_ROLE_ARN" {
  value = aws_iam_role.github_deploy.arn
}

output "AWS_ACCOUNT_ID" {
  value = data.aws_caller_identity.current.account_id
}

# Used by infra/azure: the pipeline must be an owner/deployer like the human operators.
output "github_principal_object_id" {
  value = azuread_service_principal.github.object_id
}
