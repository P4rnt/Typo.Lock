#!/usr/bin/env bash
# Phase 13: create the TYPO·LOCK release (upload) keystore.
#
# Run ONCE. The .jks + passwords must be backed up OFFLINE (password
# manager + encrypted backup) — losing the upload key means losing the
# ability to update the app on Play under the same listing.
# The keystore is git-ignored and must NEVER be committed.
set -euo pipefail

OUT="${1:-$HOME/typolock-release.keystore}"
ALIAS="${2:-typolock}"

if [ -e "$OUT" ]; then
  echo "Refusing to overwrite existing keystore: $OUT" >&2
  exit 1
fi

# validity: 10000 days (~27 years)
keytool -genkeypair -v \
  -keystore "$OUT" \
  -alias "$ALIAS" \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=TYPO LOCK, OU=TYPO LOCK, O=TYPO LOCK, L=India, ST=Bihar, C=IN"

cat <<EOF

Keystore created: $OUT
Key alias:        $ALIAS

Next steps:
1. Back up $OUT + its passwords OFFLINE (password manager + encrypted copy).
2. Local builds: copy local.properties.example to local.properties and fill
   keystore.path / keystore.password / keystore.alias / keystore.alias.password.
3. CI releases: base64-encode the file and store as the
   RELEASE_KEYSTORE_BASE64 repo secret (see docs/play-store/release.md).
EOF
