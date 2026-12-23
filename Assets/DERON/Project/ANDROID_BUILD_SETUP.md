# Android build setup

The repository includes a GitHub Actions workflow at .github/workflows/android-build.yml.

Before an Android build can succeed, configure these repository Actions secrets in Settings > Secrets and variables > Actions:
- UNITY_LICENSE: the license file contents for an eligible Unity license.
- UNITY_EMAIL: the Unity account email.
- UNITY_PASSWORD: the Unity account password.

Do not place credentials in source files or commit them.

The current GitHub Actions run was checked. It reached the Unity build step and failed because no Unity license file or serial was supplied. No APK has been produced yet.

The project is an early playable prototype foundation. It still needs a complete art/animation package, production scene assets, Android Player Settings, device testing, and a licensed Unity build before it can be called a finished game.
