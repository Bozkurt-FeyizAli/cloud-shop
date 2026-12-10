# Resources are added in step 5 (S3 bucket, Lambda, IAM). For now the stack only
# proves that state, credentials and region work.
data "aws_caller_identity" "current" {}
