package org.visorquest.core.mods;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * CLI utility to emit QuestCraft-compatible mods.json and supportedVersions.json
 * configured for Visor + VisorQuest.
 */
public final class ManifestCli {
    public static void main(String[] args) throws IOException {
        Path outDir = args.length > 0 ? Paths.get(args[0]) : Paths.get("config");
        Files.createDirectories(outDir);
        Files.write(outDir.resolve("supportedVersions.json"),
                ModManifestGenerator.generateSupportedVersionsJson().getBytes(StandardCharsets.UTF_8));
        Files.write(outDir.resolve("mods.json"),
                ModManifestGenerator.generateModsJson().getBytes(StandardCharsets.UTF_8));
        System.out.println("Generated supportedVersions.json and mods.json in " + outDir.toAbsolutePath());
    }
}
