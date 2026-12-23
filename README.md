# DERON

DERON is an Android third-person action shooter project. The current base is the open-source After Earth Unity project, adapted as the first playable foundation for DERON.

## Source project

- Original repository: https://github.com/duman-dp/After-Earth
- Original engine: Unity 2020.2.7f1
- Original target: Android
- Original project features: third-person player controller, mobile controls, weapons, ammunition, enemy AI, combat effects, menu, settings, and gameplay scenes.
- Source code license: MIT. The original copyright and license must remain with redistributed source.
- Original team credits from the source project: Programmer Danial Jafari, 3D art and visual assets Abbas Vahedi.

The source is connected as a Git submodule at AfterEarthSource. The build workflow checks out that source, stages it into a temporary Unity project, and applies DERON's Android branding before building.

## DERON changes in this repository

- DERON application name and Android package ID: com.deronstudio.deron
- Landscape mobile build settings.
- Android ARMv7 and ARM64 target architectures.
- Unity build automation for GitHub Actions.
- Source attribution and build documentation.

## Important project status

This source is a third-person shooter with staged gameplay scenes. It is not yet a true seamless open-world game. The open-world map, streaming, vehicles, expanded missions, and DERON-specific art direction still need development and device testing. Do not describe the current build as a finished open-world release.

The original repository is large. GitHub Actions checks out it as a submodule, so use a recursive clone:

    git clone --recurse-submodules https://github.com/mascuudshibane-prog/DERON.git

## Build an APK

The GitHub Actions workflow is manual. Add these repository secrets first:

- UNITY_LICENSE
- UNITY_EMAIL
- UNITY_PASSWORD

Then open Actions, choose DERON Android Build, and select Run workflow. If the Unity license or the old Unity editor image is unavailable, the build will stop and report the failure. No APK should be considered ready until the workflow succeeds and the APK is tested on an Android device.

## Credits and license

The original source project is licensed under MIT. Keep the original MIT license and attribution when using or redistributing its source. Third-party packages and assets may have separate terms. Review those terms before publishing or monetizing DERON.