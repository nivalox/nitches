# Nitches notes: how the Morphe patches repo works

Written from reading morphe-patches v2.4.0. Nitches is a stripped copy of its build setup.

## Big picture
- Output is one `.mpp` patch bundle (a jar with DEX), built by `./gradlew :patches:buildAndroid`
  into `patches/build/libs/`. Morphe Manager / Morphe CLI loads it and patches an APK.
- Everything is driven by the Gradle plugin `app.morphe.patches` (declared in settings.gradle.kts).
  It adds the `patches { about { } }` block, the `buildAndroid` task, and auto-discovers
  extension modules under `extensions/`.
- The plugin and `morphe-patches-library` (shared helpers like sharedExtensionPatch, settings
  UI, gms support) are NOT in the repo. They come from the GitHub Packages registry
  `MorpheApp/registry`, which needs a token even though it is public (see Credentials).
- Patcher API lives in package `app.morphe.patcher.*`, smali via `com.android.tools.smali.dexlib2`.

## Layout (original repo)
- `patches/src/main/kotlin/app/morphe/patches/<app>/...`: patches, one folder per app
  (`youtube`, `music`, `reddit`), plus `shared/` (reused across apps) and `all/` (universal).
- Inside an app, features are folders like `ad/`, `layout/`, `misc/`, `interaction/`, each with a
  `Fingerprints.kt` and one `*Patch.kt`.
- `shared/Constants.kt` per app holds the `Compatibility(...)`: package name, signature hash,
  apk type, and an `AppTarget` list of supported versions (flag `isExperimental`, `minSdk`).
- `extensions/<app>/`: Java code that gets compiled to DEX and merged into the patched app.
  Patches call into it with `invoke-static` smali. `extensions/<app>/stub/` holds compile-only
  stubs of the target app's classes. `extensions/shared*` is common code.
- `patches/stub/`: Android API stubs so patch code compiles.
- `extensions/proguard-rules.pro`: keep rules, referenced from settings.gradle.kts.
- Release tooling (semantic-release, `.releaserc`, patches-bundle.json, crowdin, issue triage) is
  Morphe project infrastructure. Not copied here.

## How a patch works
```kotlin
val myPatch = patch(name = "...", description = "...", default = true) {
    compatibleWith(COMPATIBILITY_APP)      // omit for a universal patch
    dependsOn(settingsPatch, versionCheckPatch)
    execute {
        SomeFingerprint.method.addInstructions(0, """
            invoke-static { }, Lapp/.../MyExt;->hook()V
        """)
        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
```
- Public top-level `val ... = patch(...)` with a `name` shows up in the bundle. No name = internal helper.
- `Fingerprint` finds the target method (strings, opcodes, method calls via `InstructionFilter`).
  Never use obfuscated names. A fingerprint must match exactly one method.
- Resource edits: `resourceXml("AndroidManifest.xml").use { ... }`.
- Options: `stringOption`, `booleanOption`.
- Extension hooks check a setting first and do nothing when off.

## Multi-app plan for Nitches
- One folder per app under `patches/src/main/kotlin/app/nitches/patches/<app>/`, with its own
  `shared/Constants.kt` holding that app's `Compatibility`.
- Shared logic goes in `patches/.../shared/`, universal patches in `all/`.
- If an app needs Java code: add `extensions/<app>/build.gradle.kts` + `src/main/java/app/nitches/extension/<app>/`
  (copy `extensions/reddit` from the Morphe repo as the model), and use sharedExtensionPatch
  with that app's activity/application onCreate hooks.

## Credentials
Gradle needs read access to GitHub Packages. Either put in `~/.gradle/gradle.properties`:
`gpr.user=<github user>` and `gpr.key=<PAT with read:packages>`, or export GITHUB_ACTOR and
GITHUB_TOKEN. The CI workflow already passes the built-in token.

## Status
- Only patch so far: "Nitches marker" (universal, adds a manifest meta-data tag).
- Untested: skeleton was assembled offline, so the first real build may need small fixes.
- Provided zip seems partial (no `app.morphe.util` or `all/misc/extension` sources), so rely on
  the library for those rather than copying the original patches wholesale.
