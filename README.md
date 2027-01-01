<div align="center">
  <img src="./.github/assets/pumpkin-logo.svg" alt="Pumpkin Patches logo" width="200" />
  <h2>Pumpkin Patches</h2>
</div>

<p align="center">Patches for <a href="https://reseam.app">Reseam</a> built and signed with `app.reseam.workspace`</p>

<p align="center">
  <a href="https://reseam.app/add/?url=https%3A%2F%2Fgithub.com%2Fhunnybunnypumpkin%2Fpumpkin-patches"><img src="./.github/assets/add-to-reseam.svg" alt="Add to Reseam" height="48"></a>
</p>

## Patches

<!-- patches:start -->

<details>
<summary><code>com.a0soft.gphone.uninstaller</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock App Usage PRO | Unlocks PRO feature. | None |

</details>

<details>
<summary><code>com.botaotrick.nickshock</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock Trick Button PRO | Unlocks the PRO features. | None |

</details>

<details>
<summary><code>com.bytedz.fileorganizer</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock File Organizer Premium | Removes PairIP checks and unlocks File Organizer Premium | None |

</details>

<details>
<summary><code>com.cricbuzz.android</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock Cricbuzz Premium | Unlocks ad-free access, exclusive articles, and premium features. | None |

</details>

<details>
<summary><code>com.digilocker.android</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Bypass security checks | Disables DigiLocker root, Frida, emulator, USB debugging, developer mode, and Talsec threat dialogs. | None |

</details>

<details>
<summary><code>com.eclipsim.gpsstatus2</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock Pro | Removes PairIP checks and unlocks GPS Status Pro features | None |

</details>

<details>
<summary><code>com.mventus.selfcare.activity</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Bypass root detection | Circumvents RootBeer, JusPay, and FontsOptimiser security alert checks. | None |

</details>

<details>
<summary><code>com.riffsy.FBMGIFApp</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Download GIF Patch | Adds a Download button to the GIF share sheet to save GIFs directly to your device. | None |

</details>

<details>
<summary><code>com.sparkine.muvizedge</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock Muviz Edge Pro | Unlocks all Pro themes, visualizers, and customizations. | None |

</details>

<details>
<summary><code>im.wekiki.aikeyboard</code> (2 patches)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Disable telemetry | Disables AppsFlyer, Google App Measurement, Firebase Crashlytics, and Facebook SDK telemetry. | None |
| Unlock Kiki Keyboard Premium | Unlock VIP (Server sided features won't work) | None |

</details>

<details>
<summary><code>mega.privacy.android.app</code> (3 patches)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Disable ads and trackers | Disables Google AdMob/Mobile Ads, UMP consent, Firebase Analytics/Crashlytics, and MEGA event tracking. | None |
| Disable video volume and brightness gestures | Disables swipe gestures that change volume and brightness while playing videos in MEGA. | None |
| Exit on link back | Exits MEGA instead of showing the Sign up / Log in screen when pressing Back after opening a link while signed out. | None |

</details>

<!-- patches:end -->

## Setup

- JDK 17.
- Android SDK, with `ANDROID_HOME` pointing at it.
- The `reseam` CLI, on `PATH` or at the path in `RESEAM_BIN` (matching the plugin version in `settings.gradle.kts`). See [CLI install docs](https://reseam.app/docs/cli/install/).
- A signing key: `reseam bundle keygen --out ~/.reseam/bundle-signing.key`. Keep the private key out of the repository and share the public key where users can verify it.

## Build and test

```shell
./gradlew bundle
reseam bundle list build/reseam/<your-bundle>.reseam
reseam patch app.apk \
  --bundle build/reseam/<your-bundle>.reseam \
  --trust 05a4bf83c437d723605ca86413797fd4392a77c2f5717dff585f33f0f6c4bb4a \
  --enable "<Your Name Patch>" \
  --output patched.apk
```

## License

Project-owned code is licensed under [AGPL-3.0-or-later](LICENSE).