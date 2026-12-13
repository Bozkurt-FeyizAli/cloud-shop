# Package built by functions/thumbnail/build.sh (Pillow needs the Linux wheel).
data "archive_file" "thumbnail" {
  type        = "zip"
  source_dir  = local.lambda_src_dir
  output_path = "${path.module}/.build/thumbnail.zip"
}

resource "aws_iam_role" "thumbnail" {
  name = "${local.lambda_name}-role"
  assume_role_policy = jsonencode({
    Version = "2012-10-17"
    Statement = [{
      Effect    = "Allow"
      Principal = { Service = "lambda.amazonaws.com" }
      Action    = "sts:AssumeRole"
    }]
  })
}

# Least privilege: read originals, write thumbnails, write its own logs.
resource "aws_iam_role_policy" "thumbnail" {
  name = "s3-and-logs"
  role = aws_iam_role.thumbnail.id
  policy = jsonencode({
    Version = "2012-10-17"
    Statement = [
      { Effect = "Allow", Action = ["s3:GetObject"], Resource = "${aws_s3_bucket.images.arn}/uploads/*" },
      { Effect = "Allow", Action = ["s3:PutObject"], Resource = "${aws_s3_bucket.images.arn}/thumbs/*" },
      {
        Effect   = "Allow"
        Action   = ["logs:CreateLogStream", "logs:PutLogEvents"]
        Resource = "${aws_cloudwatch_log_group.thumbnail.arn}:*"
      },
    ]
  })
}

resource "aws_cloudwatch_log_group" "thumbnail" {
  name              = "/aws/lambda/${local.lambda_name}"
  retention_in_days = 14
}

resource "aws_lambda_function" "thumbnail" {
  function_name    = local.lambda_name
  role             = aws_iam_role.thumbnail.arn
  runtime          = "python3.13"
  architectures    = ["x86_64"]
  handler          = "handler.handler"
  filename         = data.archive_file.thumbnail.output_path
  source_code_hash = data.archive_file.thumbnail.output_base64sha256
  memory_size      = 512
  timeout          = 30

  environment {
    variables = { THUMB_SIZE = "320" }
  }

  depends_on = [aws_cloudwatch_log_group.thumbnail]
}

resource "aws_lambda_permission" "s3_invoke" {
  statement_id   = "AllowS3Invoke"
  action         = "lambda:InvokeFunction"
  function_name  = aws_lambda_function.thumbnail.function_name
  principal      = "s3.amazonaws.com"
  source_arn     = aws_s3_bucket.images.arn
  source_account = data.aws_caller_identity.current.account_id
}
