package sheep.adwaita;

import org.junit.jupiter.api.Test;
import sheep.loader.json.Json;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModManifestTest {
    private static Path manifestPath() {
        Path direct = Paths.get("src/main/resources/mod.json");
        if (Files.isRegularFile(direct)) {
            return direct;
        }
        return Paths.get("sheep-adwaita/src/main/resources/mod.json");
    }

    @Test
    @SuppressWarnings("unchecked")
    void manifestFollowsSchemaVersion3DualPlatformRequirements() throws Exception {
        Path path = manifestPath();
        assertTrue(Files.isRegularFile(path), "mod.json not found at " + path.toAbsolutePath());
        Map<String, Object> json = Json.parseObject(new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
        assertNotNull(json);
        assertEquals(3, ((Number) json.get("schemaVersion")).intValue());
        assertEquals("sheep.theme.adwaita", json.get("id"));
        assertEquals("1.0.0", json.get("version"));
        assertEquals("*", json.get("environment"));
        assertTrue(String.valueOf(json.get("name")).contains("Sheep Adwaita Theme"));

        Map<String, Object> entrypoints = (Map<String, Object>) json.get("entrypoints");
        assertNotNull(entrypoints);
        List<Object> main = (List<Object>) entrypoints.get("main");
        assertNotNull(main);
        assertEquals("sheep.adwaita.SheepAdwaitaMod", main.get(0));

        Map<String, Object> depends = (Map<String, Object>) json.get("depends");
        assertEquals(">=0.9.0, <2.0.0", depends.get("sheeploader"));
        assertEquals(">=0.9.0, <2.0.0", depends.get("sheep.api"));

        assertFalse(json.containsKey("mixins"));
        assertFalse(json.containsKey("jars"));
        assertFalse(json.containsKey("scripts"));
    }
}
