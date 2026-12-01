<p align="center">
  <img src="https://reseam.app/logo.svg" alt="Reseam logo" width="96">
</p>

<h1 align="center">Your Patch Bundle Name</h1>

Patches for [Reseam](https://reseam.app) built and signed with `app.reseam.workspace`.

See the [Reseam docs](https://reseam.app/docs/authoring/start/) for patch authoring and bundle details.

## Patches

<!-- patches:start -->

### `com.cricbuzz.android`

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock Cricbuzz Premium | Unlocks ad-free access, exclusive articles, and premium features. | None |

### `com.riffsy.FBMGIFApp`

| Name | Description | Version pins |
| --- | --- | --- |
| Download GIF Patch | Adds a Download button to the GIF share sheet to save GIFs directly to your device. | None |

### `com.sparkine.muvizedge`

| Name | Description | Version pins |
| --- | --- | --- |
| Unlock Muviz Edge Pro | Unlocks all Pro themes, visualizers, and customizations. | None |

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