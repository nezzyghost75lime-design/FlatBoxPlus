# Entity Attack Indicator

Fabric client mod for Minecraft 1.21.11. Draws a shape on opponents that shows how close their aim is to YOUR hitbox:

- Red: their aim is not near you
- Orange: getting closer
- Yellow: pretty close
- Green: their aim is on your hitbox (always snaps instantly, even with smooth fade on)

## Build

Requires Java 21 and Gradle 9.x. This folder has no Gradle wrapper yet. Either run
`gradle wrapper --gradle-version 9.2.1` once, or copy `gradlew`, `gradlew.bat` and the `gradle/` folder from
any Fabric 1.21.11 project (for example your other mod), then:

    ./gradlew build

The jar ends up in `build/libs/` (use the one without `-sources`).

## Install

Needs Fabric Loader, Fabric API, Cloth Config and (for the settings button) Mod Menu.
Open Mod Menu, find Entity Attack Indicator, click the config button.
Settings are also stored in `config/entity_attack_indicator.json`.

## Settings

- General: on/off, players/mobs, only when visible, max distance
- Shape & Position: presets, 13 shapes, attach to eyes / above head / torso / feet, height and pixel offsets,
  size, thickness, opacity, shrink with distance
- Colors: smooth fade on/off and all four colors
- Aim Detection: how many blocks off your hitbox counts as yellow / orange / fully red, hitbox margin

## Notes

- Indicators are drawn on the HUD (projected from the opponent's position), only in first person.
- Projection uses the FOV option from settings, so sprint/speed FOV changes shift the marker slightly.
- "Only when I can see them" hides indicators behind walls; turn it off to see them through walls.
