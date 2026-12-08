# Firefight GRU

2.5D tactics game for Android (Kotlin, OpenGL ES 3.0). Isometric view tilted ~45°, GRU squad against a village garrison. Inspired by Firefight and Men of War.

Target device: Redmi Note 12 Pro (Adreno 618), 30 FPS minimum.

## Work split

- Game code and map: this repository.
- Sprites and order system: APEX Core. Replaceable slots:
  - `app/src/main/assets/sprites/` for soldier, BMP-2M, BTR-82A, T-72 (8 directions each)
  - `app/src/main/kotlin/com/gru/firefight/orders/` for the order interface (move, occupy, fire, suppress, retreat)

## Build

Every push to `main` runs GitHub Actions and publishes the APK in Releases.
