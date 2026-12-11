#!/usr/bin/env bash
# Builds the Angular app, fills the __PLACEHOLDER__ values of environment.prod.ts and uploads
# the result to the storage account's static website ($web container).
# Needs: API_URL WEB_URL WEB_STORAGE ENTRA_TENANT_ID ENTRA_CLIENT_ID ENTRA_API_SCOPE GA4_ID
set -euo pipefail
cd frontend
npm ci
npx ng build --configuration production

dist=dist/cloud-shop
for f in $(grep -l '__API_URL__' "$dist"/*.js); do
  sed -i \
    -e "s|__API_URL__|${API_URL}/api|g" \
    -e "s|__ENTRA_CLIENT_ID__|${ENTRA_CLIENT_ID}|g" \
    -e "s|__ENTRA_TENANT_ID__|${ENTRA_TENANT_ID}|g" \
    -e "s|__API_SCOPE__|${ENTRA_API_SCOPE}|g" \
    -e "s|__REDIRECT_URI__|${WEB_URL}/|g" \
    -e "s|__GA4_ID__|${GA4_ID:-}|g" \
    "$f"
done
if grep -qE '__(API_URL|ENTRA_CLIENT_ID|ENTRA_TENANT_ID|API_SCOPE|REDIRECT_URI|GA4_ID)__' "$dist"/*.js; then
  echo "placeholders left in the build" >&2; exit 1
fi

az storage blob upload-batch --account-name "$WEB_STORAGE" --auth-mode login \
  -d '$web' -s "$dist" --overwrite --only-show-errors -o none
# index.html must always be revalidated, otherwise browsers keep an old build (seen with GA4).
az storage blob update --account-name "$WEB_STORAGE" --auth-mode login -c '$web' -n index.html \
  --content-cache-control "no-cache" --content-type "text/html" --only-show-errors -o none
echo "uploaded $(ls "$dist" | wc -l) files to $WEB_URL"
