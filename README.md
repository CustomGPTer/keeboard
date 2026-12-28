<p align="center"><img src="screens/keeboard-icon.svg" width="96" height="96" alt="KeeBoard icon"></p>

<h1 align="center">KeeBoard</h1>

<p align="center"><b>A private keyboard that stays offline.</b><br>A free Android app. No adverts, no tracking, no internet access.</p>

<p align="center"><a href="https://torusapps.com/keeboard/"><b>Download KeeBoard APK</b></a> &nbsp;·&nbsp; <a href="https://torusapps.com/apps/">All Torus apps</a> &nbsp;·&nbsp; <a href="https://torusapps.com/keeboard/privacy/">Privacy policy</a></p>

<p align="center"><img src="screens/keeboard-1.webp" width="220" alt="KeeBoard screen 1"> <img src="screens/keeboard-2.webp" width="220" alt="KeeBoard screen 2"> <img src="screens/keeboard-3.webp" width="220" alt="KeeBoard screen 3"></p>

## Open source

KeeBoard is free and open source under the [GNU GPL version 3](LICENSE), with the additional terms in [NOTICE](NOTICE). Anyone can read the code, check what it does and build it themselves.

- **Source code:** the [`KeeBoard/`](KeeBoard/) folder.
- **How it is secured:** [SECURITY.md](SECURITY.md) explains what it protects against and how.
- **Every release is checked:** the [Verify release](../../actions/workflows/verify.yml) workflow builds KeeBoard from this code and confirms the published APK matches it file for file (apart from its signature).
- **Forks are welcome,** but they must keep the credit "Based on KeeBoard by Jonathan Jackson – torusapps.com" in their About screen, use their own name and icon, and stay under GPL-3.0.
- **Questions and ideas:** [Torus Apps community](https://github.com/CustomGPTer/torus-community/discussions).

### Build it yourself

Linux or WSL, Python 3, JDK 21, Android SDK Platform 37.2 and Build Tools 37.0.0. Link them into a `toolchain` folder, then build:

```
cd KeeBoard
mkdir -p toolchain/sdk/build-tools toolchain/sdk/platforms
ln -s $ANDROID_HOME/build-tools/37.0.0 toolchain/sdk/build-tools/37.0.0
ln -s $ANDROID_HOME/platforms/android-37.2 toolchain/sdk/platforms/android-37.2
ln -s /usr/lib/jvm/java-21-openjdk-amd64 toolchain/jdk
python3 build.py
python3 ../.github/verify_apk.py KeeBoard.apk KeeBoard_*.apk
```

Without the original key, build.py signs your copy with a new key of its own, so it installs as a separate copy. The last line compares your build with an APK downloaded from torusapps.com or the Releases page.

## About KeeBoard

KeeBoard is a keyboard with no internet permission. One-handed, split and floating layouts, UK and US dictionaries, voice typing worked out on the phone, and your own colours and themes.

### Typing

- **UK and US English:** Over 120,000 word forms each, with predictive text ranked by how common each word is and the word before, next-word suggestions, and strict auto-correction that fixes only obvious slips and missing apostrophes.
- **Learns your aim:** the edges between letters move to where your thumbs land. It keeps averages for each key on the phone, never what you type, and has a switch.
- **Tidy spaces:** a space typed before a full stop or comma is taken out, and so is a second space after one.
- **Glide typing:** Slide from letter to letter. It is off at first, so turn it on if you like it.
- **Gestures:** Slide on the space bar to move the cursor, swipe back to delete a word, and hold a key for accents and symbols.
- **Voice typing on the phone:** English dictation worked out on the phone itself. Nothing is saved as a recording.

### Extras

- **3,963 emojis:** With search, skin tones, favourites and recent ones.
- **GIFs and stickers:** An offline collection of greetings, and room for your own pictures and GIFs.
- **Clipboard history:** Optional, and it clears itself after an hour. Pin what you want to keep.
- **Shortcuts and an editing panel:** Text shortcuts, select, cut, copy, paste, undo, and the date and time.

### Your way

- **One-handed, split and floating:** Move the keyboard to one side, split it for two thumbs, or float a smaller one.
- **Height and size:** Separate heights for upright and sideways, and sizes for keys, letters and emojis.
- **Colours and a background:** Your own colours or a picture, with themes you can save and share.
- **An encrypted backup:** Your settings, words and shortcuts in one file with its own passphrase.

## Download the KeeBoard APK

- **Official download:** [torusapps.com/keeboard](https://torusapps.com/keeboard/), with the app's screens, release notes and privacy X-ray.
- **From GitHub:** the APK is attached to each release on the [Releases page](https://github.com/CustomGPTer/keeboard/releases).
- **Needs:** Android 10 or later. **Works on:** phones, tablets, foldables.
- **Updates:** the free [Torus Apps](https://torusapps.com/torusapps/) app installs every Torus app and keeps them up to date.

## Privacy

| Adverts | Trackers | Internet access |
| :---: | :---: | :---: |
| None | None | No |

Full details: [privacy policy](https://torusapps.com/keeboard/privacy/) and [terms of use](https://torusapps.com/keeboard/terms/).

---

KeeBoard is developed by Jonathan Jackson, is open source under GPL-3.0, and is one of the free Android apps at [Torus Apps](https://torusapps.com/), all with no adverts and no tracking. Questions: [hello@torusapps.com](mailto:hello@torusapps.com).

If it's useful to you, you can [buy me a coffee](https://torusapps.com/coffee?from=github). Even one helps, and nothing is ever locked.
