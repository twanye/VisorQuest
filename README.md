# VisorQuest (Clean-Room Rebuild)

VisorQuest is a modular integration layer that runs **Visor** (OpenXR VR core mod for Minecraft) on **Meta Quest** via **QuestCraft** and **Pojlib**, replacing Vivecraft.

## Architecture

1. **`visorquest-core`**: Version-independent core library.
   - `MinecraftTarget`: Registry of verified metadata for Minecraft `1.20.1` (Java 17), `1.21.1` (Java 21), and `26.2` (Java 25).
   - `JavaRuntimeProfile`: Per-version JRE selection (`JRE-17`, `JRE-21`, `JRE-25`), environment variables (`POJLIB_RENDERER=LightThinWrapper`, `LIBGL_ES=2`), and version-appropriate GC/VM flags.
   - `VRInitStateMachine` & `OpenXRAndroidContract`: Deterministic Android OpenXR initialization lifecycle (`ANDROID_HANDLES_ACQUIRED` -> `OPENXR_LOADER_INITIALIZED` -> `OPENXR_INSTANCE_CREATED` -> `OPENXR_GRAPHICS_BOUND` -> `VISOR_SESSION_READY` -> `GAME_READY_SIGNALED`).
   - `ModManifestGenerator` & `VisorConfigPatcher`: Generates `mods.json` / `supportedVersions.json` with Visor + VisorQuest replacing Vivecraft, and writes Quest-optimized Visor defaults.
2. **`visorquest-pojlib`**: QuestCraft / Pojlib launcher integration & Android NDK native bridge.
   - `vloader_visorquest.cpp` + `Android.mk`: JNI bridge (`libvloader_visorquest.so`) exposing `eglGetCurrentDisplay()`, `eglGetCurrentContext()`, `eglChooseConfig()`, `pojav_environ->dalvikJavaVMPtr`, `pojav_environ->activity`, and `API.gameReady = true`.
   - `MultiJreLauncher` & `VLoaderBridge`: Coordinates per-version JRE launch plans and Android Context registration.
3. **`visorquest-mod`**: Modular Fabric mod (`common` + `versions/mc_1_20_1`, `versions/mc_1_21_1`, `versions/mc_26_2`).
   - `VisorQuestNativeBridge`, `QuestOpenXRAdapter`, `VersionAdapter` SPI, and per-version `fabric.mod.json`.
4. **`visorquest-tests`**: Self-contained Java verification suite (`VisorQuestTestSuite`).

## Build & Test (Local Linux / JDK 17+)

```bash
cd visorquest
/bin/bash scripts/build_and_test.sh
java -cp build/classes:build/libs/gson-2.12.1.jar org.visorquest.core.mods.ManifestCli config
```

### Verified Build & Test Results (2026-12-02)
- **Compiler**: `javac 17.0.21.1` (OpenJDK 17)
- **Java Compilation**: All 7 Java source trees (`visorquest-core`, `visorquest-pojlib`, `visorquest-mod/common`, `mc_1_20_1`, `mc_1_21_1`, `mc_26_2`, `visorquest-tests`) compiled with 0 errors.
- **Test Suite (`VisorQuestTestSuite`)**: **28 passed, 0 failed**.

## Installation on Meta Quest (Android NDK + Gradle)

1. Build `libvloader_visorquest.so` for `arm64-v8a` using Android NDK `26.1.10909125` (`visorquest-pojlib/src/main/jni/Android.mk`) alongside Pojlib's `libopenxr_loader.so`, `libpojavexec.so`, and `libltw.so`.
2. Provision per-version Android OpenJDK `arm64-v8a` runtimes under `<filesDir>/runtimes/JRE-17`, `JRE-21`, and `JRE-25`.
3. Package the version-matched Fabric mod JAR (`mc_1_20_1`, `mc_1_21_1`, or `mc_26_2`) and `config/mods.json` into the QuestCraft APK.
4. Sideload the APK via ADB or SideQuest (`adb install -r visorquest.apk`).

## Implementation Status & Remaining Limitations

- **Implemented & Tested (JVM)**: Core version registry (`1.20.1`, `1.21.1`, `26.2`), multi-JRE launch planner, `mods.json`/`supportedVersions.json` generator, Visor Quest config defaults, `VRInitStateMachine`, and all 3 `VersionAdapter` modules.
- **Implemented (Uncompiled/Untested in Sandbox)**: Android NDK C++ JNI bridge (`vloader_visorquest.cpp` / `Android.mk`) and Gradle/Fabric Loom APK packaging (Android SDK/NDK and Meta Quest hardware are not present in this Linux x86_64 sandbox).
- **Partially Implemented / Requires Upstream Runtime**: Live AtumVR `XROpenGLBinding` patching for `XR_KHR_opengl_es_enable` (`XrGraphicsBindingOpenGLESAndroidKHR`) and `XR_KHR_android_create_instance`, plus Minecraft 26.2 Fabric Loom remapping/Mixin hooks, require testing against live Visor + AtumVR JARs on an actual Meta Quest device.

## Upstream Attribution

See `NOTICE.md`, `LICENSE-POJLIB-LGPL3.txt` (LGPL-3.0), and `LICENSE-VISOR-MPL2.md` (MPL-2.0).
