# Smart Calculator Vault

A functional Android calculator app that hides a private photo and video vault behind a secret PIN.

## Download APK

Download the latest installable Android APK directly from GitHub Releases:

**[Download Latest APK](https://github.com/jayantadcbo-hash/calculator-vault/releases/latest)**

### How to Install
1. Open the [Releases page](https://github.com/jayantadcbo-hash/calculator-vault/releases/latest).
2. Under **Assets**, download **`SmartCalculatorVault.apk`**.
3. Open the downloaded file on your Android phone (Android 7.0 / API 24 or newer).
4. If prompted, allow **Install unknown apps** for your browser or file manager, then tap **Install**.

## How to Use
- Use the app normally as a calculator.
- Enter your secret PIN and press **`=`** to open the vault.
- **Default PIN:** `1234` (change it after unlocking the vault).

## Automatic Builds (for Repo Owner)
Every push to `main` (or manual run from the **Actions** tab) triggers `.github/workflows/build-apk.yml`, which automatically builds `SmartCalculatorVault.apk` and updates the `latest` GitHub Release so everyone can download it.

> **Important:** Make sure the repository visibility is set to **Public** and **Actions → General → Workflow permissions** allows **Read and write permissions** so the workflow can publish the APK release.
