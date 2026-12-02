package com.berserkshinobi.state;

import com.berserkshinobi.BerserkShinobi;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Siapa yang lagi di mode Berserk. Disimpan ke config/berserk_shinobi_players.txt
 * (satu UUID per baris) jadi tetap ingat setelah relog atau restart.
 * Pemain yang ga ada di daftar = mode Human.
 */
public final class BerserkState {
	private static final Set<UUID> BERSERK = ConcurrentHashMap.newKeySet();

	private BerserkState() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("berserk_shinobi_players.txt");
	}

	public static boolean isBerserk(UUID id) {
		return BERSERK.contains(id);
	}

	public static void setBerserk(UUID id, boolean on) {
		boolean changed = on ? BERSERK.add(id) : BERSERK.remove(id);
		if (changed) {
			save();
		}
	}

	public static void load() {
		BERSERK.clear();
		Path f = file();
		if (!Files.exists(f)) {
			return;
		}
		try {
			for (String line : Files.readAllLines(f)) {
				String trimmed = line.trim();
				if (trimmed.isEmpty()) {
					continue;
				}
				try {
					BERSERK.add(UUID.fromString(trimmed));
				} catch (IllegalArgumentException ignored) {
					// baris rusak, lewati
				}
			}
		} catch (IOException e) {
			BerserkShinobi.LOGGER.warn("Gagal baca {}", f, e);
		}
	}

	private static void save() {
		Path f = file();
		try {
			Files.createDirectories(f.getParent());
			List<String> lines = new ArrayList<>();
			for (UUID id : BERSERK) {
				lines.add(id.toString());
			}
			Files.write(f, lines);
		} catch (IOException e) {
			BerserkShinobi.LOGGER.warn("Gagal simpan {}", f, e);
		}
	}
}
