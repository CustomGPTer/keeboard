# KeeBoard 1.1.1

Original offline keyboard application developed by Jonathan Jackson. Translation is completely excluded. Package: com.jonjackson.keeboard; versionCode: 11; Android 10+.

Read docs/KeeBoard_Install_and_Recovery_Guide.md for installation, features, privacy, practical limitations and rebuilding. Exact checks and testing limits are in docs/VALIDATION_SUMMARY.md and the accompanying test reports. Changes in each version are in docs/CHANGELOG.md.

## Build offline

From the extracted PRIVATE recovery folder on Linux x86_64 with Python 3 available, run:

    python3 build.py

The private archive includes the original signing identity, JDK, Android SDK platform android-37.2 (including android.jar), build-tools/37.0.0, data/model/assets and dependency AARs. No Android Studio, Gradle, Maven downloads or pip packages are needed for the included build. Windows requires Linux / WSL2 for these bundled Linux binaries. Optional upstream refresh/artwork scripts require networking or Pillow only when regenerating assets that are already bundled.

The SOURCE-only ZIP excludes signing secrets and toolchain. For original-key updates use the PRIVATE archive, or restore the original signing folder and toolchain before building. Do not generate a new key for an existing installed release. Increment versionCode for the next delivered update.

## Signing

signing/KeeBoard_Release.p12, signing/password.txt, alias keeboard-release. Keep the private archive private. No QVR or Onionz signing keys are included. Public certificate and verification evidence are under docs/.

## Privacy and authorship

No INTERNET permission. No accounts, ads, tracking, telemetry, automatic message learning, cloud backup or translation. Microphone is used only for deliberate offline dictation; vibration enables haptics. The receiving app still receives what you type. Original application code was written independently; bundled dictionary, Unicode/font and voice components retain required notices in About → Licences. See COPYRIGHT.md and docs/THIRD_PARTY_COMPONENTS.md.
