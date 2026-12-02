package com.berserkshinobi.util;

import net.minecraft.world.entity.Entity;

/**
 * Vektor arah sederhana, dihitung dari yaw/pitch.
 * Sengaja ga pakai Vec3 biar kode ga gampang pecah antar versi Minecraft.
 */
public record Dir(double x, double y, double z) {

	/** Arah pandang entity (vektor satuan). */
	public static Dir look(Entity e) {
		double yaw = Math.toRadians(e.getYRot());
		double pitch = Math.toRadians(e.getXRot());
		double cp = Math.cos(pitch);
		return new Dir(-Math.sin(yaw) * cp, -Math.sin(pitch), Math.cos(yaw) * cp);
	}

	/** Versi horizontal (y = 0), sudah dinormalkan. */
	public Dir horizontal() {
		double len = Math.sqrt(x * x + z * z);
		if (len < 1.0E-4) {
			return new Dir(0.0, 0.0, 1.0);
		}
		return new Dir(x / len, 0.0, z / len);
	}

	/** Vektor ke samping (tegak lurus arah horizontal). */
	public Dir right() {
		Dir h = horizontal();
		return new Dir(-h.z(), 0.0, h.x());
	}
}
