package org.visorquest.tests;

import org.visorquest.core.config.VisorConfigPatcher;
import org.visorquest.core.mods.ModManifestGenerator;
import org.visorquest.core.runtime.JavaRuntimeProfile;
import org.visorquest.core.version.MinecraftTarget;
import org.visorquest.core.vr.AndroidOpenXRConfig;
import org.visorquest.core.vr.OpenXRAndroidContract;
import org.visorquest.core.vr.VRInitState;
import org.visorquest.core.vr.VRInitStateMachine;
import org.visorquest.mod.lifecycle.VersionAdapter;
import org.visorquest.mod.lifecycle.VisorQuestModInitializer;
import org.visorquest.mod.version.mc_1_20_1.VersionAdapter1201;
import org.visorquest.mod.version.mc_1_21_1.VersionAdapter1211;
import org.visorquest.mod.version.mc_26_2.VersionAdapter262;
import org.visorquest.pojlib.MultiJreLauncher;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Self-contained verification suite for VisorQuest core, Pojlib multi-JRE launcher,
 * OpenXR Android initialization state machine, and MC 1.20.1/1.21.1/26.2 adapters.
 */
public final class VisorQuestTestSuite {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        testMinecraftTargetMatrix();
        testJavaRuntimeProfiles();
        testModManifestReplacesVivecraftWithVisor();
        testVisorConfigPatcher();
        testVrInitStateMachineHappyPath();
        testVrInitStateMachineInvalidHandles();
        testMultiJreLauncher();
        testVersionAdapters();

        System.out.println("=========================================");
        System.out.println("VisorQuest Test Summary: " + passed + " passed, " + failed + " failed");
        System.out.println("=========================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }

    private static void testMinecraftTargetMatrix() {
        MinecraftTarget mc1201 = MinecraftTarget.fromVersionString("1.20.1").orElseThrow();
        assertTrue("1.20.1 uses Java 17", mc1201.getJavaMajorVersion() == 17);
        assertTrue("1.20.1 uses LWJGL 3.3.1", "3.3.1".equals(mc1201.getLwjglMinecraftVersion()));

        MinecraftTarget mc1211 = MinecraftTarget.fromVersionString("1.21.1").orElseThrow();
        assertTrue("1.21.1 uses Java 21", mc1211.getJavaMajorVersion() == 21);
        assertTrue("1.21.1 uses CustomPacketPayload", mc1211.usesCustomPacketPayload());

        MinecraftTarget mc262 = MinecraftTarget.fromVersionString("26.2").orElseThrow();
        assertTrue("26.2 uses Java 25", mc262.getJavaMajorVersion() == 25);
        assertTrue("26.2 uses 26.x render pipeline", mc262.uses26xRenderPipeline());
        assertTrue("26.2 uses LWJGL 3.4.1", "3.4.1".equals(mc262.getLwjglMinecraftVersion()));
    }

    private static void testJavaRuntimeProfiles() {
        JavaRuntimeProfile p17 = new JavaRuntimeProfile(
                MinecraftTarget.MC_1_20_1, "/data/files", "/data/lib", "/data/game", "/data/cache", 2048);
        assertTrue("JRE-17 path", p17.getJreHome().endsWith("/runtimes/JRE-17"));
        assertTrue("1.20.1 uses G1GC", p17.buildJvmArgs("12", "/data/resolv.conf").contains("-XX:+UseG1GC"));

        JavaRuntimeProfile p21 = new JavaRuntimeProfile(
                MinecraftTarget.MC_1_21_1, "/data/files", "/data/lib", "/data/game", "/data/cache", 2048);
        assertTrue("JRE-21 path", p21.getJreHome().endsWith("/runtimes/JRE-21"));
        assertTrue("1.21.1 uses Generational ZGC", p21.buildJvmArgs("12", "/data/resolv.conf").contains("-XX:+ZGenerational"));

        JavaRuntimeProfile p25 = new JavaRuntimeProfile(
                MinecraftTarget.MC_26_2, "/data/files", "/data/lib", "/data/game", "/data/cache", 2048);
        assertTrue("JRE-25 path", p25.getJreHome().endsWith("/runtimes/JRE-25"));
        assertTrue("26.2 uses ZGC without legacy flag",
                p25.buildJvmArgs("12", "/data/resolv.conf").contains("-XX:+UseZGC")
                        && !p25.buildJvmArgs("12", "/data/resolv.conf").contains("-XX:+ZGenerational"));
    }

    private static void testModManifestReplacesVivecraftWithVisor() {
        String supported = ModManifestGenerator.generateSupportedVersionsJson();
        assertTrue("supportedVersions includes 1.20.1, 1.21.1, 26.2",
                supported.contains("1.20.1") && supported.contains("1.21.1") && supported.contains("26.2"));

        String modsJson = ModManifestGenerator.generateModsJson();
        assertTrue("mods.json includes Visor and VisorQuest",
                modsJson.contains("\"Visor\"") && modsJson.contains("\"VisorQuest\""));
        assertTrue("mods.json excludes Vivecraft",
                !modsJson.toLowerCase().contains("vivecraft"));
    }

    private static void testVisorConfigPatcher() throws Exception {
        Path tmpGameDir = Files.createTempDirectory("visorquest_cfg_test");
        Path out = VisorConfigPatcher.writeQuestDefaults(tmpGameDir);
        String content = new String(Files.readAllBytes(out));
        assertTrue("Visor config sets OPENXR", content.contains("vr_provider=OPENXR"));
        assertTrue("Visor config sets vr_enabled=true", content.contains("vr_enabled=true"));
    }

    private static void testVrInitStateMachineHappyPath() {
        AtomicBoolean setupCalled = new AtomicBoolean(false);
        OpenXRAndroidContract mockBridge = new OpenXRAndroidContract() {
            @Override public long getEGLDisplay() { return 101L; }
            @Override public long getEGLContext() { return 202L; }
            @Override public long getEGLConfig() { return 303L; }
            @Override public long getDalvikVM() { return 404L; }
            @Override public long getDalvikActivity() { return 505L; }
            @Override public void setupAndroid() { setupCalled.set(true); }
        };

        VRInitStateMachine sm = new VRInitStateMachine();
        sm.execute(mockBridge, new VRInitStateMachine.OpenXRCallbacks() {
            @Override public void initializeAndroidLoader(long vm, long act) {}
            @Override public void createAndroidInstance(long vm, long act) {}
            @Override public void bindOpenGLESGraphics(long dpy, long cfg, long ctx) {}
            @Override public void initializeVisorSession() {}
        });

        assertTrue("VRInitStateMachine reaches GAME_READY_SIGNALED", sm.getState() == VRInitState.GAME_READY_SIGNALED);
        assertTrue("setupAndroid() was invoked", setupCalled.get());
        assertTrue("Required Android OpenXR extensions present",
                AndroidOpenXRConfig.getRequiredExtensions().contains(AndroidOpenXRConfig.EXT_OPENGL_ES_ENABLE));
    }

    private static void testVrInitStateMachineInvalidHandles() {
        OpenXRAndroidContract badBridge = new OpenXRAndroidContract() {
            @Override public long getEGLDisplay() { return 0L; }
            @Override public long getEGLContext() { return 0L; }
            @Override public long getEGLConfig() { return 0L; }
            @Override public long getDalvikVM() { return 0L; }
            @Override public long getDalvikActivity() { return 0L; }
            @Override public void setupAndroid() {}
        };

        VRInitStateMachine sm = new VRInitStateMachine();
        sm.execute(badBridge, new VRInitStateMachine.OpenXRCallbacks() {
            @Override public void initializeAndroidLoader(long vm, long act) {}
            @Override public void createAndroidInstance(long vm, long act) {}
            @Override public void bindOpenGLESGraphics(long dpy, long cfg, long ctx) {}
            @Override public void initializeVisorSession() {}
        });
        assertTrue("Invalid handles transition to FAILED", sm.getState() == VRInitState.FAILED);
    }

    private static void testMultiJreLauncher() throws Exception {
        Path tmpGameDir = Files.createTempDirectory("visorquest_launch_test");
        MultiJreLauncher launcher = new MultiJreLauncher();
        MultiJreLauncher.LaunchPlan plan = launcher.prepareLaunch(
                "26.2",
                "/data/files",
                "/data/lib",
                tmpGameDir,
                "/data/cache",
                3072,
                "12",
                "/data/resolv.conf",
                Arrays.asList("--username", "TestPlayer")
        );
        assertTrue("LaunchPlan targets 26.2", plan.getTarget() == MinecraftTarget.MC_26_2);
        assertTrue("LaunchPlan environment uses JRE-25", plan.getEnvironment().get("JAVA_HOME").endsWith("JRE-25"));
        assertTrue("LaunchPlan args include game args", plan.getJvmArgs().contains("--username"));
    }

    private static void testVersionAdapters() {
        List<VersionAdapter> adapters = Arrays.asList(
                new VersionAdapter1201(),
                new VersionAdapter1211(),
                new VersionAdapter262()
        );
        OpenXRAndroidContract mockBridge = new OpenXRAndroidContract() {
            @Override public long getEGLDisplay() { return 1L; }
            @Override public long getEGLContext() { return 2L; }
            @Override public long getEGLConfig() { return 3L; }
            @Override public long getDalvikVM() { return 4L; }
            @Override public long getDalvikActivity() { return 5L; }
            @Override public void setupAndroid() {}
        };

        for (VersionAdapter adapter : adapters) {
            VisorQuestModInitializer init = new VisorQuestModInitializer(adapter, mockBridge);
            VRInitState result = init.initialize(new VRInitStateMachine.OpenXRCallbacks() {
                @Override public void initializeAndroidLoader(long vm, long act) {}
                @Override public void createAndroidInstance(long vm, long act) {}
                @Override public void bindOpenGLESGraphics(long dpy, long cfg, long ctx) {}
                @Override public void initializeVisorSession() {}
            });
            assertTrue("Adapter " + adapter.getTarget().getMcVersion() + " initializes cleanly",
                    result == VRInitState.GAME_READY_SIGNALED);
        }
    }
}
