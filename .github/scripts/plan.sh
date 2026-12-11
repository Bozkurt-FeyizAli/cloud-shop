#!/usr/bin/env bash
# terraform init/validate/plan for one stack and a short, ID-free summary for the PR comment.
# Usage: plan.sh azure|aws
set -euo pipefail
cd "infra/$1"
terraform init -input=false -backend-config=backend.hcl
terraform validate -no-color
terraform plan -input=false -lock-timeout=5m -no-color -out=tfplan | tee plan.txt

# Summary: resource addresses and the totals only. GUIDs / account numbers are redacted because
# PR comments are not masked like logs are.
{ grep -E '^\s+# .* (will be|must be|has moved)|^Plan:|^No changes\.' plan.txt || true; } \
  | sed -E 's/[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}/<id>/g; s/[0-9]{12}/<account>/g' \
  > summary.txt
cat summary.txt
