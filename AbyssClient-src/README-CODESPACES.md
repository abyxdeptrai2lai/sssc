# Abyss Client — GitHub Codespaces build

Target: Minecraft 1.21.1 / Fabric / Java 21

## Upload
Upload the **contents** of this folder to the root of a GitHub repository (not the outer ZIP folder).

## Automatic setup
Create a Codespace from the repository. The `.devcontainer/devcontainer.json` installs Java 21 and Gradle 8.10.2. On first creation, `.devcontainer/setup.sh` generates `gradlew` if needed and runs:

```bash
./gradlew --no-daemon clean build
```

## Build manually
In the Codespaces terminal:

```bash
bash scripts/build.sh
```

The resulting JARs are in `build/libs/`.

## GitHub Actions
The included workflow builds on push, pull request, or manual run. Download the JAR from the workflow run's **Artifacts** section.

## Important
This package preserves the supplied source code and adds Codespaces/CI build setup. It updates the Fabric API dependency to `0.116.19+1.21.1`. It does not claim that every pre-existing gameplay module is fixed or tested; the first build may reveal compile errors in the legacy source, which need to be fixed from the actual Gradle log.


## Attribution and license

Abyss X Thunder includes a Sodium Xray compatibility hook adapted for the MelaHack / ThunderHack Recode project.
Original project: https://github.com/Umanvacw/MelaHack
The inherited component is distributed under GNU GPL version 3. See the repository `LICENSE` file.
