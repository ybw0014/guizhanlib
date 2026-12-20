package net.guizhanss.guizhanlib.minecraft.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;

import javax.annotation.Nullable;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility methods about Minecraft versions.
 */
@UtilityClass
public class MinecraftVersionUtil {

    private static final Pattern VERSION_PATTERN = Pattern.compile("(\\d+)\\.(\\d+)(?:\\.(\\d+))?");

    /**
     * Parse a version string into a {@link MinecraftVersion}.
     * <p>
     * The string is matched leniently: the first {@code major.minor[.patch]} sequence
     * found anywhere in the string is used, so prefixes and suffixes such as
     * {@code v1.21.11} or {@code 1.21.11-R0.1} are accepted. A missing patch defaults to 0.
     *
     * @param version The version string to parse, may be null.
     * @return The parsed version, or null if no version could be parsed.
     */
    @Nullable
    public static MinecraftVersion parse(@Nullable String version) {
        if (version == null) {
            return null;
        }
        Matcher matcher = VERSION_PATTERN.matcher(version);

        if (!matcher.find()) {
            return null;
        }

        return new MinecraftVersion(
            Integer.parseInt(matcher.group(1)),
            Integer.parseInt(matcher.group(2)),
            matcher.group(3) != null ? Integer.parseInt(matcher.group(3)) : 0
        );
    }

    /**
     * Check if the server's current minecraft version is at least the specified version (inclusive).
     * <p>
     * This method supports both semantic versioning (1.16, 1.18.2, 1.21.11) and
     * future year-based versions (26.1, 26.1.1, 26.2, 26.2.3, 27.1).
     *
     * @param major The major version.
     * @param minor The minor version.
     * @param patch The patch version.
     * @return Whether the server's current version is at least the specified version.
     */
    public static boolean isAtLeast(int major, int minor, int patch) {
        MinecraftVersion currentVersion = parse(Bukkit.getServer().getMinecraftVersion());

        if (currentVersion == null) {
            return false;
        }

        if (currentVersion.major() != major) {
            return currentVersion.major() > major;
        }
        if (currentVersion.minor() != minor) {
            return currentVersion.minor() > minor;
        }
        return currentVersion.patch() >= patch;
    }

    /**
     * Check if the server's current minecraft version is at least the specified version (inclusive).
     *
     * @param major The major version.
     * @param minor The minor version.
     * @return Whether the server's current version is at least the specified version.
     */
    public static boolean isAtLeast(int major, int minor) {
        // compatibility for old 1.x.x versions
        if (major > 1 && major <= 21) {
            return isAtLeast(1, major, minor);
        }
        return isAtLeast(major, minor, 0);
    }

    /**
     * Check if the server's current minecraft version is before the specified version (exclusive).
     *
     * @param major The major version.
     * @param minor The minor version.
     * @param patch The patch version.
     * @return Whether the server's current version is before the specified version.
     */
    public static boolean isBefore(int major, int minor, int patch) {
        return !isAtLeast(major, minor, patch);
    }

    /**
     * Check if the server's current minecraft version is before the specified version (exclusive).
     *
     * @param major The major version.
     * @param minor The minor version.
     * @return Whether the server's current version is before the specified version.
     */
    public static boolean isBefore(int major, int minor) {
        // compatibility for old 1.x.x versions
        if (major > 1 && major <= 21) {
            return isBefore(1, major, minor);
        }
        return isBefore(major, minor, 0);
    }
}
