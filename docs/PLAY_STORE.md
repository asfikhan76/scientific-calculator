# Play Store Release Checklist

1. Prepare app signing: use Play App Signing and create signing config in `build.gradle` (example signing config added). Use a secure keystore and keep passwords in CI secrets.
2. Add privacy policy URL and include privacy policy file in `assets/` (we included a placeholder at `assets/privacy_policy.html`).
3. Prepare content rating and targeted audience.
4. Ensure `targetSdk` is latest and update libraries.
5. Add release notes and changelog.
6. Test release build and upload the generated AAB from `./gradlew bundleRelease` (ensure signing properties are provided).

Signing example (locally): create a keystore:

```bash
keytool -genkeypair -v -keystore release-keystore.jks -alias myalias -keyalg RSA -keysize 2048 -validity 10000
```

Then build with:

```bash
./gradlew bundleRelease -PkeystoreFile=/path/to/release-keystore.jks -PkeystorePassword=XXX -PkeystoreAlias=myalias -PkeystoreKeyPassword=YYY
```

Notes: Add a privacy policy URL in the Play Console and ensure any AI provider usage is disclosed. For debugging API keys consider using secure provisioning and avoid committing keys to source control.