output "aws_account_check" {
  description = "Last 4 digits of the account id (enough to confirm the right account)."
  value       = substr(data.aws_caller_identity.current.account_id, 8, 4)
}
