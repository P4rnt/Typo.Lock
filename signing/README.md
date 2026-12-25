# Demo signing key (sideload APKs only)

`demo-debug.p12` is a throwaway self-signed key committed **on purpose** so
that every GitHub-Actions-built APK has the **same signature**. Without it,
each CI runner uses its own random debug key and Android refuses to install
a new build over an old one ("App not installed" / signature conflict).

- Alias: `typolock`
- Store / key password: `typolockdemo`
- Certificate SHA-256: `C4:6E:3B:21:AC:99:94:6F:8D:5B:F7:7C:AF:F3:19:8A:D9:50:9C:CD:BF:C0:7B:BB:96:AB:68:15:17:EE:98:11`

⚠️ This key is public (it's in git) — anyone could sign an update with it.
That is acceptable for a personal demo/test APK. The **Play Store release
key is different**: it lives in repo secrets (`RELEASE_KEYSTORE_BASE64` …)
and is used by `.github/workflows/release.yml`. Never commit that keystore.
