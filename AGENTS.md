# Repository Guidelines

## Project Structure & Module Organization

This repository contains a single Minecraft 1.21.1 NeoForge mod built with Java 21.

- `src/main/java/com/xm666/autohudcompat/`: production Java sources.
- `client/`: client-side event handling and HUD integration.
- `config/`: NeoForge client configuration definitions.
- `mixin/client/`: ParCool rendering mixins; register new mixins in `src/main/resources/autohudcompat.mixins.json`.
- `src/main/resources/assets/autohudcompat/lang/`: configuration-screen translations; keep `en_us.json` and `zh_cn.json` in sync.
- `src/main/resources/autohudcompat.mixins.json`: client mixin registration.
- `src/main/templates/META-INF/neoforge.mods.toml`: expanded into generated mod metadata during the build.
- `run/`: local game runtime data; do not commit it.
- `build/`: generated classes, reports, and distributable JARs.

Add tests under `src/test/java` using the same package hierarchy when testable logic is introduced.

## Build, Test, and Development Commands

Use the checked-in Gradle wrapper. On Windows PowerShell:

- `.\gradlew.bat build` — compile, process resources, run checks, and produce the JAR in `build/libs/`.
- `.\gradlew.bat compileJava` — quickly validate Java and dependency API compatibility.
- `.\gradlew.bat test` — run unit tests (none are currently present).
- `.\gradlew.bat runClient` — launch the NeoForge development client for visual HUD testing.
- `.\gradlew.bat clean` — remove generated build output; avoid it while the IDE or game holds build files open.

CI uses JDK 21 and runs `./gradlew build` for pushes and pull requests.

## Coding Style & Naming Conventions

Use four-space indentation, UTF-8, and standard Java conventions: `PascalCase` classes, `camelCase` methods and fields, and `UPPER_SNAKE_CASE` constants. Keep client-only code under client packages or client-only mixin entries. Name mixins after their target, such as `LightStaminaHUDMixin`. Prefer small event handlers and descriptive helper methods. No formatter is configured, so preserve the surrounding style and remove unused imports.

Define client options in `ClientConfig` and expose them through NeoForge's `ConfigurationScreen`. Add translated labels and `.tooltip` entries for every option in both language files. The generated configuration section also requires the `autohudcompat.configuration.section.autohudcompat.client.toml` and `.title` translation keys.

## Testing Guidelines

Always run `build` before submitting changes. HUD changes require in-game verification with AutoHud, ParCool, and Well Seasoned: test full/non-full stamina, hunger and hotbar visibility, both transition directions, and AutoHud's held and toggle HUD reveal controls. Test `enableStaminaCompatibility` both on and off, both values of `stickStaminaToBottom`, several `staminaBottomDistance` values, automatic Well Seasoned detection, and forced hidden-hunger compatibility without Well Seasoned. Check that the light stamina bar does not inherit phantom hunger-row height and that shader color, pose state, and `Gui.rightHeight` behavior do not leak into later HUD layers.

## Commit & Pull Request Guidelines

History currently provides no established convention. Use concise imperative subjects, for example `Fix stamina fade behind hotbar`. Keep commits focused. Pull requests should explain behavior changes, list tested configurations, link relevant issues, and include screenshots or a short recording for visual HUD changes. Confirm `gradlew build` passes and avoid committing `build/`, `run/`, `.gradle/`, or IDE files.
