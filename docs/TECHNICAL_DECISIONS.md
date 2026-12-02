# VisorQuest Technical Decisions & Limitations Log

## Significant Technical Decisions

1. **Dedicated `VisorQuestNativeBridge` instead of `org.vivecraft.util.VLoader`**:
   - Upstream Pojlib's `vloader.cpp` hardcodes JNI symbols under `Java_org_vivecraft_util_VLoader_*`.
   - VisorQuest defines `org.visorquest.mod.bridge.VisorQuestNativeBridge` backed by `vloader_visorquest.cpp` (`libvloader_visorquest.so`) so VisorQuest has zero runtime dependency on Vivecraft packages while preserving Pojlib's `pojav_environ` and `API.gameReady` contract.

2. **Per-Version JRE Isolation (`JRE-17`, `JRE-21`, `JRE-25`)**:
   - Upstream Pojlib's `Installer.installJVM` extracts a single `runtimes/JRE` archive.
   - Mojang's `version_manifest_v2.json` confirms 1.20.1 requires Java 17, 1.21.1 requires Java 21, and 26.2 requires Java 25. `JavaRuntimeProfile` isolates runtimes by major version and adapts GC flags (e.g., omitting `-XX:+ZGenerational` on Java 25).

3. **Explicit Android OpenXR Extension & EGL Binding Contract**:
   - Inspecting Visor's bundled `atumvr-core-1.14.0beta-snapshot#27.jar` revealed `XROpenGLBinding` targets desktop GLX/WGL/EGL (`XrGraphicsBindingEGLMNDX`), without `xrInitializeLoaderKHR` (`XrLoaderInitInfoAndroidKHR`) or `XR_KHR_opengl_es_enable` (`XrGraphicsBindingOpenGLESAndroidKHR`).
   - `AndroidOpenXRConfig` and `VRInitStateMachine` enforce the Android initialization sequence before signaling `setupAndroid()` (`API.gameReady = true`).

4. **Modular Version Adapter SPI (`VersionAdapter`)**:
   - Rather than preprocessor comments alone, `visorquest-mod` isolates `1.20.1`, `1.21.1`, and `26.2` into separate version modules implementing `VersionAdapter`, capturing `OptionsScreen` package moves, `CustomPacketPayload` networking (1.21.1+), and 26.2's reversed depth buffer + `LevelRenderer.render` / LTW OpenGL ES enforcement.

5. **Replacing `CheckVivecraftConfig` with `VisorConfigPatcher`**:
   - Visor stores configuration via AtumConfig (`config/visor_client/`) rather than `vivecraft-client-config.json`. `VisorConfigPatcher` writes Quest-safe defaults (80% stereo resolution scale, mirror disabled, OpenXR enabled).

## Remaining Limitations

- **No Android NDK / Meta Quest Hardware in Sandbox**: `libvloader_visorquest.so` (C++), Fabric Loom mod JAR remapping, and Unity `QCXR-XR-Wrapper` APK builds could not be compiled or executed on-device in this Linux x86_64 sandbox.
- **AtumVR Live Runtime Hook**: `QuestOpenXRAdapter` defines the exact Android OpenXR/EGL callback sequence, but live Mixin/bytecode injection into `me.phoenixra.atumvr.core.session.XRInstance` and `XROpenGLBinding` requires testing against the full Fabric Loom + Visor + AtumVR runtime on Quest.
- **Minecraft 26.2 Experimental Vulkan**: Minecraft 26.2 introduced experimental Vulkan rendering; QuestCraft's `LightThinWrapper` (`libltw.so`) translates OpenGL 4.x to OpenGL ES 3.2, so `VersionAdapter262` assumes OpenGL mode is forced until Vulkan swapchain sharing with Unity XR is implemented.
