=== `kelime-oyunu/README.md` ===
# kelime-oyunu

A small libGDX word game project generated with gdx-liftoff. Core game logic lives in the `core` module and the primary desktop launcher uses LWJGL3 in the `lwjgl3` module.

## Project layout
- `core` — shared game logic and assets
- `lwjgl3` — desktop launcher (LWJGL3)

## Prerequisites
- Java 11+ (or the version declared in the Gradle toolchain)
- Gradle wrapper included; use `./gradlew` on Linux

## Common tasks
- Build all modules: `./gradlew build`
- Run desktop app: `./gradlew :lwjgl3:run`
- Create LWJGL3 runnable jar: `./gradlew :lwjgl3:jar` (jar in `lwjgl3/build/libs`)
- Clean build folders: `./gradlew clean`
- Run tests: `./gradlew test`

Useful flags:
- `--offline` to use cached dependencies
- `--refresh-dependencies` to refresh snapshots
- `--daemon` to use the Gradle daemon

## Notes
- Use the Gradle wrapper to ensure consistent Gradle versions.
- Keep `local.properties` out of Git (SDK paths, keystore info).
- Assets and platform-specific launchers are in their respective modules.

## Contributing
File issues or submit PRs. Keep changes scoped to the relevant module and update README or docs when behavior changes.

## License
Add a `LICENSE` file if you intend to open source the project.

=== `/.gitignore` (root) ===
# Gradle
.gradle/
build/
**/build/

# IDEs
.idea/
*.iml
*.ipr
*.iws

# Local config
local.properties

# OS
.DS_Store
Thumbs.db

# Logs
*.log

# Android / builds
*.apk
*.aab
output-metadata.json

# Native build artifacts
.externalNativeBuild/
.cxx/

# Keystores and secrets
*.jks
*.keystore
google-services.json

# Profiling
*.hprof

# Distribution outputs
out/

=== `kelime-oyunu/.gitignore` ===
# Gradle
.gradle/
build/
**/build/

# IntelliJ / IDE
.idea/
*.iml
*.ipr
*.iws

# Eclipse
.classpath
.project
.settings/

# OS
.DS_Store
Thumbs.db

# Logs
*.log

# LibGDX specific
lwjgl3/build/
core/build/

# Native / packaging outputs
*.apk
*.aab
output-metadata.json

# Keystores
*.jks
*.keystore
google-services.json

# Distribution outputs
out/
