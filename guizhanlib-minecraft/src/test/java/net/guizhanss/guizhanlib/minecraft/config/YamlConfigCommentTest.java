package net.guizhanss.guizhanlib.minecraft.config;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.plugin.PluginMock;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

class YamlConfigCommentTest {

    private PluginMock plugin;
    private File configFile;

    @BeforeEach
    void setUp() {
        MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin("YamlConfigCommentTestPlugin");
        configFile = new File(plugin.getDataFolder(), "config-comments.yml");
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    private int countOccurrences(String content, String needle) {
        int count = 0;
        int index = 0;
        while ((index = content.indexOf(needle, index)) != -1) {
            count++;
            index += needle.length();
        }
        return count;
    }

    private String readConfigFile() throws IOException {
        return Files.readString(configFile.toPath());
    }

    @Test
    void resourceCommentsAreReplayedExactlyOnce() {
        YamlConfig config = new YamlConfig(plugin, "config-comments.yml");

        String saved = config.saveToString();

        Assertions.assertEquals(1, countOccurrences(saved, "# Comment for key-b"));
        Assertions.assertEquals(1, countOccurrences(saved, "# Comment for section.key-c"));
    }

    @Test
    void handwrittenCommentsSurviveSaveRoundtrip() throws IOException {
        YamlConfig config = new YamlConfig(plugin, "config-comments.yml");

        Files.writeString(configFile.toPath(), """
            key-a: a
            # handwritten note for key-b
            key-b: b
            """);
        config.reload();

        String saved = config.saveToString();
        Assertions.assertEquals(1, countOccurrences(saved, "# handwritten note for key-b"));

        config.save();
        YamlConfig reloaded = new YamlConfig(plugin, "config-comments.yml");

        Assertions.assertEquals(1, countOccurrences(readConfigFile(), "# handwritten note for key-b"));
        Assertions.assertEquals(1, countOccurrences(reloaded.saveToString(), "# handwritten note for key-b"));
    }

    @Test
    void dynamicCommentsSurviveSaveRoundtripAndOverwrite() throws IOException {
        YamlConfig config = new YamlConfig(plugin, "config-comments.yml");

        config.setComment("key-d", "dynamic comment");
        config.save();
        Assertions.assertEquals(1, countOccurrences(readConfigFile(), "# dynamic comment"));

        YamlConfig reloaded = new YamlConfig(plugin, "config-comments.yml");
        reloaded.save();
        Assertions.assertEquals(1, countOccurrences(readConfigFile(), "# dynamic comment"));

        config.setComment("key-b", "overwritten comment");
        config.setComment("section.key-c", null);
        config.save();
        String saved = readConfigFile();

        Assertions.assertEquals(0, countOccurrences(saved, "# Comment for key-b"));
        Assertions.assertEquals(1, countOccurrences(saved, "# overwritten comment"));
        Assertions.assertEquals(0, countOccurrences(saved, "# Comment for section.key-c"));
    }

    @Test
    void inMemoryCommentIsPresentInSavedFile() throws IOException {
        YamlConfig config = new YamlConfig(plugin, "config-comments.yml");

        config.setComment("key-d", "probe comment");
        Assertions.assertNotNull(config.getComment("key-d"));

        config.save();

        Assertions.assertEquals(1, countOccurrences(readConfigFile(), "# probe comment"));
    }
}
