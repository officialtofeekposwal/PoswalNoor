#!/usr/bin/env bash
# Fails if content data files, secrets or signing keys are tracked in git.
set -euo pipefail
fail=0

bad=$(git ls-files | grep -E '(\.(db|sqlite|jks|keystore)$)|(^|/)(\.env|local\.properties)$|(^|/)starter-data/|src/main/assets/(database|starter)/|(quranenc|hadeethenc|islamhouse)[^/]*\.(json|csv|xml|zip)$' || true)
if [ -n "$bad" ]; then
  echo "Forbidden files are tracked:"
  echo "$bad"
  fail=1
fi

# A filled-in key in any tracked file.
if git grep -nIE '(API_KEY|_TOKEN|_SECRET)[[:space:]]*=[[:space:]]*["'\'']?[A-Za-z0-9_-]{12,}' -- . ':!scripts/check_repo.sh'; then
  echo "A secret-looking value is committed (see lines above)."
  fail=1
fi
if git grep -nIE 'api3\.islamhouse\.com/v3/[A-Za-z0-9_-]{12,}' -- .; then
  echo "An IslamHouse key is committed inside a URL."
  fail=1
fi

[ "$fail" -eq 0 ] && echo "Repository check passed."
exit "$fail"
