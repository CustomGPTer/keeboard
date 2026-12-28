# KeeBoard security

A keyboard sees everything you type, so it has to be trustworthy. This page explains how KeeBoard handles your data, in plain terms.

## What KeeBoard protects against

- **Your typing leaving the phone.** KeeBoard has no internet permission. It cannot send what you type anywhere. Suggestions, corrections and voice typing all run on the phone.
- **Someone reading your saved data.** Your dictionary, shortcuts and clipboard history are encrypted with AES-256-GCM using a key held in Android Keystore, which cannot be exported.
- **Backups leaking data.** Android backup is switched off for the app. KeeBoard's own backups are encrypted with AES-256-GCM using a key derived from your password with PBKDF2-HMAC-SHA256 (210,000 rounds).

It does not protect against a phone that is already compromised, or the app you are typing into: that app still receives what you type, as with any keyboard. For a private clipboard, burn timers and a PIN lock, use KeeBoard Pro.

**Learned aim is numbers only.** Learn my aim is on until you turn it off. For each letter key it keeps a count and two averages of where taps land, in `aim.xml` in the app's private storage. It holds no text, is never exported or backed up, learns nothing in password, private, email or web boxes or in Incognito, and is cleared by its switch, Forget my aim or Reset all private data (`AimLearner.java`).

## Permissions

Microphone (only for voice typing you start) and vibration (key feedback). No internet, no contacts, no storage access, no adverts, no trackers and no analytics.

## Check the APK matches this code

Every release is checked automatically: the **Verify release** workflow builds KeeBoard from this source and compares every file inside the published APK with its own build. The only files allowed to differ are the signature files, which only the original signing key can make. You can run the same check yourself with `.github/verify_apk.py`.

## Reporting a problem

If you find a security problem, please email **hello@torusapps.com** with "KeeBoard security" in the subject, rather than opening a public issue. Reports are read by the developer, and confirmed issues are fixed and credited (with your permission) on torusapps.com.
