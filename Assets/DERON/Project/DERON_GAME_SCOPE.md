# DERON Game Project

DERON is planned as a third-person mobile open-world military action game.

## Current foundation
- Unity 6 project structure.
- Prototype scene generator at DERON > Build Prototype World.
- Third-person character movement and follow camera.
- Basic hitscan weapon and ammunition.
- Basic enemy detection, pursuit, and damage.
- On-screen Android movement and fire controls.
- GitHub Actions Android build workflow.

## Planned production systems
- Large streamed world with city, villages, forest, hills, and military facilities.
- Missions, checkpoints, objectives, and save slots.
- Player health, armor, inventory, weapon switching, reload and recoil.
- Enemy squads, patrol routes, cover behavior, alert states, and combat.
- Drivable vehicles.
- Main menu, pause menu, map, settings, audio, and graphics presets.
- Optimized lighting, terrain, LODs, occlusion, texture compression, and quality tiers.

## Important build requirements
The GitHub Actions workflow requires valid Unity license credentials stored as repository secrets:
- UNITY_LICENSE
- UNITY_EMAIL
- UNITY_PASSWORD

A full commercial-quality open world also requires licensed environment, character, animation, sound, and vehicle assets. Do not assume third-party assets are covered by the source-code license.

## Prototype generation
Open the project in Unity 6, then select DERON > Build Prototype World. This creates a simple test scene. It is a functional greybox starting point, not a finished open-world game.
