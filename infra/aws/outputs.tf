output "aws_account_check" {
  description = "Last 4 digits of the account id (enough to confirm the right account)."
  value       = substr(data.aws_caller_identity.current.account_id, 8, 4)
}

output "region" {
  value = var.region
}

output "images_bucket" {
  value = aws_s3_bucket.images.bucket
}

output "api_role_arn" {
  value = aws_iam_role.api.arn
}

output "thumbnail_function" {
  value = aws_lambda_function.thumbnail.function_name
}
