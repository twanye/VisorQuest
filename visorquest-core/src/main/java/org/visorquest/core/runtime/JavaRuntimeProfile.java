package org.visorquest.core.runtime;

import org.visorquest.core.version.MinecraftTarget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Resolves per-version Android OpenJDK runtime paths, environment variables,
 * and JVM launch flags for Pojlib + Visor.
 */
public final class JavaRuntimeProfile {

    private final MinecraftTarget target;
    private final String filesDir;
    private final String nativeLibDir;
    private final String gameDir;
    private final String cacheDir;
    private final int allocatedRamMb;

    public JavaRuntimeProfile(
            MinecraftTarget target,
            String filesDir,
            String nativeLibDir,
            String gameDir,
            String cacheDir,
            int allocatedRamMb
    ) {
        if (target == null) throw new IllegalArgumentException("target must not be null");
        this.target = target;
        this.filesDir = filesDir;
        this.nativeLibDir = nativeLibDir;
        this.gameDir = gameDir;
        this.cacheDir = cacheDir;
        this.allocatedRamMb = Math.max(allocatedRamMb, 1536);
    }

    public String getJreHome() {
        return filesDir + "/runtimes/JRE-" + target.getJavaMajorVersion();
    }

    public String getLdLibraryPath() {
        String jre = getJreHome();
        return jre + "/bin:" + jre + "/lib:/system/lib64:/vendor/lib64:/vendor/lib64/hw:" + nativeLibDir;
    }

    public Map<String, String> buildEnvironment() {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("POJLIB_NATIVEDIR", nativeLibDir);
        env.put("JAVA_HOME", getJreHome());
        env.put("HOME", gameDir);
        env.put("TMPDIR", cacheDir);
        env.put("POJLIB_RENDERER", "LightThinWrapper");
        env.put("LIBGL_ES", "2");
        env.put("VISORQUEST_MC_VERSION", target.getMcVersion());
        env.put("VISORQUEST_JAVA_MAJOR", String.valueOf(target.getJavaMajorVersion()));
        env.put("VISOR_OPENXR_LOADER", nativeLibDir + "/libopenxr_loader.so");
        env.put("LD_LIBRARY_PATH", getLdLibraryPath());
        return Collections.unmodifiableMap(env);
    }

    public List<String> buildJvmArgs(String androidRelease, String resolvConfPath) {
        List<String> args = new ArrayList<>();
        args.add("-Djava.home=" + getJreHome());
        args.add("-Djava.io.tmpdir=" + cacheDir);
        args.add("-Duser.home=" + gameDir);
        args.add("-Dos.name=Linux");
        args.add("-Dos.version=Android-" + (androidRelease == null ? "12" : androidRelease));
        args.add("-Dorg.lwjgl.librarypath=" + nativeLibDir);
        args.add("-Djna.boot.library.path=" + nativeLibDir);
        args.add("-Djna.nosys=true");
        args.add("-Djava.library.path=" + nativeLibDir);
        args.add("-Dglfwstub.windowWidth=1280");
        args.add("-Dglfwstub.windowHeight=720");
        args.add("-Dglfwstub.initEgl=false");
        args.add("-Dlog4j2.formatMsgNoLookups=true");
        args.add("-Dnet.minecraft.clientmodname=VisorQuest");
        args.add("-Dext.net.resolvPath=" + resolvConfPath);
        args.add("-Dsodium.checks.issue2561=false");
        args.add("-Dorg.sqlite.lib.path=" + nativeLibDir);
        args.add("-Dvisorquest.openxr.android=true");
        args.add("-Dorg.lwjgl.opengl.libname=" + nativeLibDir + "/libltw.so");
        args.add("-Dorg.lwjgl.opengles.libname=/system/lib64/libGLESv3.so");
        args.add("-Dorg.lwjgl.egl.libname=/system/lib64/libEGL_dri.so");

        // Memory
        args.add("-Xms1024M");
        args.add("-Xmx" + allocatedRamMb + "M");

        // Version-specific GC flags
        args.addAll(target.getRecommendedGcFlags());

        // Common QuestCraft VM stability flags
        args.add("-XX:+UnlockDiagnosticVMOptions");
        args.add("-XX:-ImplicitNullChecks");
        args.add("-XX:+DisableExplicitGC");
        args.add("-XX:+UseSignalChaining");

        return Collections.unmodifiableList(args);
    }
}
