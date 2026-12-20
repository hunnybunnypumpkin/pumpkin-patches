<p align="center">
  <img src="https://reseam.app/logo.svg" alt="Reseam logo" width="96">
</p>

<h1 align="center">Pumpkin patches</h1>

Patches for [Reseam](https://reseam.app) built and signed with `app.reseam.workspace`.

See the [Reseam docs](https://reseam.app/docs/authoring/start/) for patch authoring and bundle details.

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
<summary><code>com.cricbuzz.android</code> (1 patch)</summary>

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock Cricbuzz Premium | Unlocks ad-free access, exclusive articles, and premium features. | None |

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
  --trust <public key> \
  --enable "<Your Name Patch>" \
  --output patched.apk
