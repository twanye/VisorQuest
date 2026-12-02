package org.visorquest.core.version;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Defines supported Minecraft Java Edition compatibility targets for VisorQuest,
 * capturing verified Java runtime, LWJGL, Fabric, and rendering pipeline differences.
 */
public enum MinecraftTarget {
    MC_1_20_1(
            "1.20.1",
            17,
            "java-runtime-gamma",
            "5",
            "0.16.14",
            "0.92.3+1.20.1",
            "3.3.1",
            "3.3.6",
            "0.4.1",
            "mc1.20.1-0.5.8",
            "1.7.1+1.20.1",
            ">=1.20 <1.20.2",
            false,
            false,
            Arrays.asList("-XX:+UseG1GC", "-XX:+UnlockExperimentalVMOptions")
    ),
    MC_1_21_1(
            "1.21.1",
            21,
            "java-runtime-delta",
            "17",
            "0.16.14",
            "0.116.17+1.21.1",
            "3.3.3",
            "3.3.6",
            "0.4.1",
            "mc1.21.1-0.6.13-fabric",
            "1.8.8+1.21.1-fabric",
            ">=1.21 <1.21.2",
            true,
            false,
            Arrays.asList("-XX:+UseZGC", "-XX:+ZGenerational", "-XX:-ZProactive")
    ),
    MC_26_2(
            "26.2",
            25,
            "java-runtime-epsilon",
            "32",
            "0.19.5",
            "0.161.0+26.2",
            "3.4.1",
            "3.4.1",
            "0.5.4",
            "mc26.2-0.9.2-fabric",
            "1.11.4+26.2-fabric",
            ">=26.2 <26.3",
            true,
            true,
            Arrays.asList("-XX:+UseZGC", "-XX:-ZProactive")
    );

    private final String mcVersion;
    private final int javaMajorVersion;
    private final String javaComponent;
    private final String assetIndex;
    private final String fabricLoaderVersion;
    private final String fabricApiVersion;
    private final String lwjglMinecraftVersion;
    private final String lwjglOpenXrVersion;
    private final String mixinExtrasVersion;
    private final String sodiumVersion;
    private final String irisVersion;
    private final String fabricVersionRange;
    private final boolean usesCustomPacketPayload;
    private final boolean uses26xRenderPipeline;
    private final List<String> recommendedGcFlags;

    MinecraftTarget(
            String mcVersion,
            int javaMajorVersion,
            String javaComponent,
            String assetIndex,
            String fabricLoaderVersion,
            String fabricApiVersion,
            String lwjglMinecraftVersion,
            String lwjglOpenXrVersion,
            String mixinExtrasVersion,
            String sodiumVersion,
            String irisVersion,
            String fabricVersionRange,
            boolean usesCustomPacketPayload,
            boolean uses26xRenderPipeline,
            List<String> recommendedGcFlags
    ) {
        this.mcVersion = mcVersion;
        this.javaMajorVersion = javaMajorVersion;
        this.javaComponent = javaComponent;
        this.assetIndex = assetIndex;
        this.fabricLoaderVersion = fabricLoaderVersion;
        this.fabricApiVersion = fabricApiVersion;
        this.lwjglMinecraftVersion = lwjglMinecraftVersion;
        this.lwjglOpenXrVersion = lwjglOpenXrVersion;
        this.mixinExtrasVersion = mixinExtrasVersion;
        this.sodiumVersion = sodiumVersion;
        this.irisVersion = irisVersion;
        this.fabricVersionRange = fabricVersionRange;
        this.usesCustomPacketPayload = usesCustomPacketPayload;
        this.uses26xRenderPipeline = uses26xRenderPipeline;
        this.recommendedGcFlags = Collections.unmodifiableList(recommendedGcFlags);
    }

    public String getMcVersion() { return mcVersion; }
    public int getJavaMajorVersion() { return javaMajorVersion; }
    public String getJavaComponent() { return javaComponent; }
    public String getAssetIndex() { return assetIndex; }
    public String getFabricLoaderVersion() { return fabricLoaderVersion; }
    public String getFabricApiVersion() { return fabricApiVersion; }
    public String getLwjglMinecraftVersion() { return lwjglMinecraftVersion; }
    public String getLwjglOpenXrVersion() { return lwjglOpenXrVersion; }
    public String getMixinExtrasVersion() { return mixinExtrasVersion; }
    public String getSodiumVersion() { return sodiumVersion; }
    public String getIrisVersion() { return irisVersion; }
    public String getFabricVersionRange() { return fabricVersionRange; }
    public boolean usesCustomPacketPayload() { return usesCustomPacketPayload; }
    public boolean uses26xRenderPipeline() { return uses26xRenderPipeline; }
    public List<String> getRecommendedGcFlags() { return recommendedGcFlags; }

    public static Optional<MinecraftTarget> fromVersionString(String version) {
        if (version == null) return Optional.empty();
        for (MinecraftTarget target : values()) {
            if (target.mcVersion.equals(version.trim())) {
                return Optional.of(target);
            }
        }
        return Optional.empty();
    }
}
