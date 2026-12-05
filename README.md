# Zenova One (Fabric, Minecraft 1.21.1, Java 21)

Client-side mod. **Status: source written, NOT yet compiled or run in-game** (see STATUS below).

Build: install Gradle 8.8+ and run `gradle wrapper --gradle-version 8.8` once, then `./gradlew build`.
Jar: `build/libs/zenova-one-0.1.0.jar`. Requires Fabric Loader 0.16+, Fabric API.

## Keys (rebindable under Controls > Zenova One)
Right Shift: menu | C (hold): zoom | F8: photo mode | Numpad 0: expand/collapse island | Numpad 5/6/4: play-pause/next/previous

## STATUS
Implemented (written, unverified): config persistence, glass GUI (5 tabs), Full Bright, No Fog, Smooth Zoom,
render distance + particle controls, Performance HUD, Photo Mode (hide HUD/hand/crosshair),
Zenova Island (title, artist, progress, play/pause/next/prev, expand/collapse) via Windows Media Session.

Not implemented: Clear Water, Dynamic Lighting, custom skybox / sky profiles / atmosphere / presets,
entity & block entity culling, LOD cache management, Distant Horizons integration, camera controls & screenshot
presets, album art, island volume, live lyrics, real background blur.
