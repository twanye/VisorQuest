package org.visorquest.pojlib;

import org.visorquest.core.config.VisorConfigPatcher;
import org.visorquest.core.runtime.JavaRuntimeProfile;
import org.visorquest.core.version.MinecraftTarget;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Coordinates multi-JRE selection, Visor configuration patching, and JVM launch
 * arguments for running Minecraft 1.20.1 (Java 17), 1.21.1 (Java 21), and 26.2 (Java 25)
 * inside QuestCraft's Pojlib environment.
 */
public final class MultiJreLauncher {

    public static final class LaunchPlan {
        private final MinecraftTarget target;
        private final JavaRuntimeProfile runtimeProfile;
        private final Map<String, String> environment;
        private final List<String> jvmArgs;

        public LaunchPlan(
                MinecraftTarget target,
                JavaRuntimeProfile runtimeProfile,
                Map<String, String> environment,
                List<String> jvmArgs
        ) {
            this.target = target;
            this.runtimeProfile = runtimeProfile;
            this.environment = environment;
            this.jvmArgs = jvmArgs;
        }

        public MinecraftTarget getTarget() { return target; }
        public JavaRuntimeProfile getRuntimeProfile() { return runtimeProfile; }
        public Map<String, String> getEnvironment() { return environment; }
        public List<String> getJvmArgs() { return jvmArgs; }
    }

    public LaunchPlan prepareLaunch(
            String mcVersion,
            String filesDir,
            String nativeLibDir,
            Path gameDir,
            String cacheDir,
            int allocatedRamMb,
            String androidRelease,
            String resolvConfPath,
            List<String> minecraftGameArgs
    ) throws IOException {
        MinecraftTarget target = MinecraftTarget.fromVersionString(mcVersion)
                .orElseThrow(() -> new IllegalArgumentException("Unsupported Minecraft version for VisorQuest: " + mcVersion));

        VisorConfigPatcher.writeQuestDefaults(gameDir);

        JavaRuntimeProfile profile = new JavaRuntimeProfile(
                target,
                filesDir,
                nativeLibDir,
                gameDir.toString(),
                cacheDir,
                allocatedRamMb
        );

        List<String> fullArgs = new ArrayList<>();
        fullArgs.add("java");
        fullArgs.addAll(profile.buildJvmArgs(androidRelease, resolvConfPath));
        if (minecraftGameArgs != null) {
            fullArgs.addAll(minecraftGameArgs);
        }

        return new LaunchPlan(target, profile, profile.buildEnvironment(), fullArgs);
    }
}
