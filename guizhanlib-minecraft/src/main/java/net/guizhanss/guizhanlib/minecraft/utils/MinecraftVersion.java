package net.guizhanss.guizhanlib.minecraft.utils;

/**
 * A parsed minecraft version, consisting of major, minor and patch parts.
 *
 * @param major The major version.
 * @param minor The minor version.
 * @param patch The patch version.
 */
public record MinecraftVersion(int major, int minor, int patch) {
}
