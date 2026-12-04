#!/usr/bin/env bash
set -euo pipefail
umask 077
repo="automationseDev/dotwidget"
dir="$HOME/.local/share/dotwidget-signing"
if [[ -n "${DOTWIDGET_SIGNING_DIR:-}" ]]; then dir="$DOTWIDGET_SIGNING_DIR"; fi
for cmd in gh keytool sha256sum base64 openssl; do command -v "$cmd" >/dev/null || { echo "Required command: $cmd" >&2; exit 1; }; done
gh auth status
mkdir -p "$dir"
chmod 700 "$dir"
ks="$dir/dotwidget.p12"
pw="$dir/password.txt"
remote=$(gh secret list --repo "$repo" --json name --jq '.[].name')
count=0
for name in DOTWIDGET_KEYSTORE_BASE64 DOTWIDGET_STORE_PASSWORD DOTWIDGET_CERT_SHA256; do
  if grep -Fxq "$name" <<< "$remote"; then count=$((count+1)); fi
done
if (( count == 3 )); then
  echo "Signing secrets already exist. Refusing to replace them."
  echo "Run: gh workflow run android.yml --repo $repo --ref main"
  exit 0
fi
if [[ ! -e "$ks" && ! -e "$pw" ]]; then
  if (( count != 0 )); then echo "Partial remote signing secrets exist; recover the original local key before continuing." >&2; exit 1; fi
  openssl rand -hex 32 > "$pw"
  export DOTWIDGET_PASSWORD="$(cat "$pw")"
  keytool -genkeypair -keystore "$ks" -storetype PKCS12 -storepass:env DOTWIDGET_PASSWORD -keypass:env DOTWIDGET_PASSWORD -alias dotwidget -keyalg RSA -keysize 3072 -sigalg SHA256withRSA -validity 10000 -dname "CN=Dot Widget"
elif [[ ! -s "$ks" || ! -s "$pw" ]]; then
  echo "Incomplete local signing backup; restore both files. Never create a replacement key." >&2; exit 1
fi
export DOTWIDGET_PASSWORD="$(cat "$pw")"
cert=$(keytool -exportcert -keystore "$ks" -storetype PKCS12 -storepass:env DOTWIDGET_PASSWORD -alias dotwidget | sha256sum | cut -d ' ' -f1)
base64 < "$ks" | tr -d '\r\n' | gh secret set DOTWIDGET_KEYSTORE_BASE64 --repo "$repo"
printf '%s' "$DOTWIDGET_PASSWORD" | gh secret set DOTWIDGET_STORE_PASSWORD --repo "$repo"
printf '%s' "$cert" | gh secret set DOTWIDGET_CERT_SHA256 --repo "$repo"
unset DOTWIDGET_PASSWORD
echo "Signing certificate SHA-256: $cert"
echo "Keep an encrypted offline backup of both files in $dir. Do not commit them."
gh workflow run android.yml --repo "$repo" --ref main
echo "Build: https://github.com/$repo/actions"
