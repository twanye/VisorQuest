# VisorQuest Dependency & Compatibility Matrix

Sources:
- Mojang Piston Meta (`https://piston-meta.mojang.com/mc/game/version_manifest_v2.json`)
- Visor (`https://github.com/VisorModStudio/Visor/blob/main/multiversion.properties.toml`)
- Pojlib (`https://github.com/QuestCraftPlusPlus/Pojlib`)

| Dimension | Minecraft 1.20.1 | Minecraft 1.21.1 | Minecraft 26.2 |
| --- | --- | --- | --- |
| **Java Runtime** | Java 17 (`java-runtime-gamma`) | Java 21 (`java-runtime-delta`) | Java 25 (`java-runtime-epsilon`) |
| **Asset Index** | `5` | `17` | `32` |
| **Fabric Loader** | `>=0.16.14` | `>=0.16.14` | `>=0.19.5` |
| **Fabric API** | `0.92.3+1.20.1` | `0.116.17+1.21.1` | `0.161.0+26.2` |
| **MC LWJGL** | `3.3.1` | `3.3.3` | `3.4.1` |
| **Visor OpenXR LWJGL** | `3.3.6` | `3.3.6` | `3.4.1` |
| **MixinExtras** | `0.4.1` | `0.4.1` | `0.5.4` |
| **Sodium** | `mc1.20.1-0.5.8` | `mc1.21.1-0.6.13-fabric` | `mc26.2-0.9.2-fabric` |
| **Iris** | `1.7.1+1.20.1` | `1.8.8+1.21.1-fabric` | `1.11.4+26.2-fabric` |
| **GC Flags** | `-XX:+UseG1GC` | `-XX:+UseZGC -XX:+ZGenerational` | `-XX:+UseZGC` |
| **Networking API** | Pre-1.20.5 `FriendlyByteBuf` | `CustomPacketPayload` + `PayloadTypeRegistry` | `CustomPacketPayload` + `PayloadTypeRegistry` |
| **OptionsScreen Package** | `net.minecraft.client.gui.screens` | `net.minecraft.client.gui.screens.options` | `net.minecraft.client.gui.screens.options` |
| **Rendering Notes** | OpenGL 4.x via LTW | OpenGL 4.x via LTW | Reversed depth buffer; `LevelRenderer.render`; LTW OpenGL ES forced over experimental Vulkan |
