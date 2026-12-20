package net.guizhanss.guizhanlib.minecraft.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TestMinecraftVersionUtil {

    @Test
    void testParse() {
        assertEquals(new MinecraftVersion(1, 21, 11), MinecraftVersionUtil.parse("1.21.11"));
        assertEquals(new MinecraftVersion(1, 21, 0), MinecraftVersionUtil.parse("1.21"));
        assertEquals(new MinecraftVersion(1, 18, 2), MinecraftVersionUtil.parse("1.18.2"));
        assertEquals(new MinecraftVersion(26, 1, 0), MinecraftVersionUtil.parse("26.1"));
        assertEquals(new MinecraftVersion(26, 1, 1), MinecraftVersionUtil.parse("26.1.1"));
        assertEquals(new MinecraftVersion(27, 1, 0), MinecraftVersionUtil.parse("27.1"));
    }

    @Test
    void testParseInvalid() {
        assertNull(MinecraftVersionUtil.parse(null));
        assertNull(MinecraftVersionUtil.parse(""));
        assertNull(MinecraftVersionUtil.parse("abc"));
        assertNull(MinecraftVersionUtil.parse("1"));
    }

    @Test
    void testParseLenient() {
        // find() semantics: the first version sequence anywhere in the string
        assertEquals(new MinecraftVersion(1, 21, 11), MinecraftVersionUtil.parse("v1.21.11"));
        assertEquals(new MinecraftVersion(1, 21, 11), MinecraftVersionUtil.parse("1.21.11-R0.1"));
    }
}
