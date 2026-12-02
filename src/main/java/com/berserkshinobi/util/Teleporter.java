package com.berserkshinobi.util;

import java.util.Locale;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;

/**
 * Teleport lewat command /tp bawaan Minecraft.
 * Sengaja begini karena API teleport di kode Java sering berubah antar versi,
 * sedangkan sintaks command-nya stabil. "execute ... at @s" bikin dimensi ikut dimensi entity.
 */
public final class Teleporter {
	private Teleporter() {
	}

	public static void to(MinecraftServer server, UUID entityId, double x, double y, double z) {
		String command = String.format(Locale.ROOT,
			"execute as %s at @s run tp @s %.4f %.4f %.4f", entityId, x, y, z);
		server.getCommands().performPrefixedCommand(
			server.createCommandSourceStack().withSuppressedOutput(), command);
	}
}
