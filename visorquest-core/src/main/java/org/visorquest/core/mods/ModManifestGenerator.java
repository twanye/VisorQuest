package org.visorquest.core.mods;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.visorquest.core.version.MinecraftTarget;

/**
 * Generates Pojlib-compatible mods.json and supportedVersions.json manifests
 * with Visor + VisorQuest replacing Vivecraft across MC 1.20.1, 1.21.1, and 26.2.
 */
public final class ModManifestGenerator {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private ModManifestGenerator() {}

    public static String generateSupportedVersionsJson() {
        JsonObject root = new JsonObject();
        JsonArray arr = new JsonArray();
        for (MinecraftTarget target : MinecraftTarget.values()) {
            arr.add(target.getMcVersion());
        }
        root.add("supportedVersions", arr);
        return GSON.toJson(root);
    }

    public static String generateModsJson() {
        JsonObject root = new JsonObject();
        JsonArray versions = new JsonArray();

        for (MinecraftTarget target : MinecraftTarget.values()) {
            JsonObject ver = new JsonObject();
            ver.addProperty("name", target.getMcVersion());
            ver.addProperty("javaMajorVersion", target.getJavaMajorVersion());
            ver.addProperty("fabricLoader", target.getFabricLoaderVersion());

            JsonArray coreMods = new JsonArray();
            coreMods.add(modEntry(
                    "Visor",
                    "0.6.1+" + target.getMcVersion(),
                    "https://modrinth.com/mod/visor"
            ));
            coreMods.add(modEntry(
                    "VisorQuest",
                    "0.1.0-alpha+" + target.getMcVersion(),
                    "local://visorquest-mod-" + target.getMcVersion() + "-fabric.jar"
            ));
            coreMods.add(modEntry(
                    "Fabric-API",
                    target.getFabricApiVersion(),
                    "https://modrinth.com/mod/fabric-api"
            ));
            ver.add("coreMods", coreMods);

            JsonArray defaultMods = new JsonArray();
            defaultMods.add(modEntry(
                    "Sodium",
                    target.getSodiumVersion(),
                    "https://modrinth.com/mod/sodium"
            ));
            ver.add("defaultMods", defaultMods);

            versions.add(ver);
        }

        root.add("versions", versions);
        return GSON.toJson(root);
    }

    private static JsonObject modEntry(String slug, String version, String downloadLink) {
        JsonObject obj = new JsonObject();
        obj.addProperty("slug", slug);
        obj.addProperty("version", version);
        obj.addProperty("download_link", downloadLink);
        return obj;
    }
}
