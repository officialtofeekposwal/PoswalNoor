#!/usr/bin/env bash
# Usage: check_permissions.sh <apk>. Fails if the built APK asks for a permission not on the allow list.
set -euo pipefail
apk="$1"
aapt2=$(ls -d "${ANDROID_HOME:?ANDROID_HOME is not set}"/build-tools/*/ | sort -V | tail -1)aapt2
dump=$("$aapt2" dump permissions "$apk")
found=$(echo "$dump" | sed -n "s/^uses-permission[^:]*: name='\([^']*\)'.*/\1/p" | grep -v '\.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION$' || true)
extra=$(echo "$found" | grep -vxF -f <(grep -vE '^[[:space:]]*(#|$)' "$(dirname "$0")/allowed_permissions.txt" || true) | grep -v '^$' || true)
if [ -n "$extra" ]; then
  echo "Permissions not in the allow list:"
  echo "$extra"
  exit 1
fi
echo "Permission check passed."
