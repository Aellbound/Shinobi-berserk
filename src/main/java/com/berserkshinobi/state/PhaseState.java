package com.berserkshinobi.state;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Siapa yang lagi tembus tembok. Dipakai di dua sisi:
 * server mengisinya sendiri, client mengisinya lewat PhaseSyncPayload.
 * Mixin membaca ini supaya noPhysics aktif di kedua sisi.
 */
public final class PhaseState {
	private static final Set<UUID> PHASING = ConcurrentHashMap.newKeySet();

	private PhaseState() {
	}

	public static boolean isPhasing(UUID id) {
		return PHASING.contains(id);
	}

	public static void set(UUID id, boolean on) {
		if (on) {
			PHASING.add(id);
		} else {
			PHASING.remove(id);
		}
	}

	public static void clear() {
		PHASING.clear();
	}
}
