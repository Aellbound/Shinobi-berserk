package com.berserkshinobi.util;

import com.berserkshinobi.BerserkConfig;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Semua partikel dan suara ada di file ini.
 * Kalau ada nama partikel/suara yang ga cocok di versi lu, benerinnya cukup di sini.
 */
public final class Fx {
	private Fx() {
	}

	// ---------- dasar ----------

	public static void sound(ServerLevel level, double x, double y, double z, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, x, y, z, sound, SoundSource.PLAYERS, volume, pitch);
	}

	public static void burst(ServerLevel level, ParticleOptions type, double x, double y, double z, int count, double spread, double speed) {
		level.sendParticles(type, x, y, z, count, spread, spread, spread, speed);
	}

	public static void single(ServerLevel level, ParticleOptions type, double x, double y, double z) {
		level.sendParticles(type, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
	}

	/** Busur tebasan besar. count = 0 bikin angka offset dipakai sebagai skala (negatif = lebih besar). */
	public static void bigSweep(ServerLevel level, double x, double y, double z) {
		level.sendParticles(ParticleTypes.SWEEP_ATTACK, x, y, z, 0, -3.0, 0.0, 0.0, 1.0);
	}

	// ---------- mode ----------

	public static void berserkOn(ServerLevel level, ServerPlayer p) {
		burst(level, ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 50, 0.5, 0.08);
		burst(level, ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1.0, p.getZ(), 20, 0.4, 0.05);
		sound(level, p.getX(), p.getY(), p.getZ(), SoundEvents.ENDER_DRAGON_GROWL, 0.6f, 1.5f);
	}

	public static void berserkOff(ServerLevel level, ServerPlayer p) {
		burst(level, ParticleTypes.SMOKE, p.getX(), p.getY() + 1.0, p.getZ(), 25, 0.4, 0.02);
		sound(level, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_DEACTIVATE, 0.8f, 1.2f);
	}

	/** Aura tipis selama mode Berserk. */
	public static void aura(ServerLevel level, ServerPlayer p) {
		burst(level, ParticleTypes.SOUL_FIRE_FLAME, p.getX(), p.getY() + 1.0, p.getZ(), 2, 0.35, 0.01);
	}

	// ---------- Mist Raven ----------

	public static void mistDeparture(ServerLevel level, double x, double y, double z) {
		burst(level, ParticleTypes.LARGE_SMOKE, x, y + 1.0, z, 25, 0.5, 0.05);
		burst(level, ParticleTypes.SQUID_INK, x, y + 1.0, z, 25, 0.5, 0.12);
		sound(level, x, y, z, SoundEvents.BAT_TAKEOFF, 1.0f, 0.8f);
	}

	public static void mistTrail(ServerLevel level, double sx, double sy, double sz, double ex, double ey, double ez) {
		double dx = ex - sx;
		double dy = ey - sy;
		double dz = ez - sz;
		double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
		int steps = Math.max(1, (int) (length / 0.6));
		for (int i = 0; i <= steps; i++) {
			double t = (double) i / steps;
			double x = sx + dx * t;
			double y = sy + dy * t + 1.0;
			double z = sz + dz * t;
			burst(level, ParticleTypes.SQUID_INK, x, y, z, 3, 0.25, 0.05);
			burst(level, ParticleTypes.SMOKE, x, y, z, 2, 0.2, 0.01);
		}
	}

	public static void mistArrival(ServerLevel level, double x, double y, double z) {
		burst(level, ParticleTypes.LARGE_SMOKE, x, y + 1.0, z, 25, 0.5, 0.05);
		burst(level, ParticleTypes.SQUID_INK, x, y + 1.0, z, 20, 0.5, 0.1);
		sound(level, x, y, z, SoundEvents.ENDERMAN_TELEPORT, 0.8f, 1.4f);
	}

	// ---------- tembus tembok ----------

	public static void phaseStart(ServerLevel level, double x, double y, double z) {
		burst(level, ParticleTypes.PORTAL, x, y + 1.0, z, 40, 0.5, 0.8);
		sound(level, x, y, z, SoundEvents.PORTAL_TRIGGER, 0.4f, 1.8f);
	}

	public static void phaseAura(ServerLevel level, double x, double y, double z) {
		burst(level, ParticleTypes.PORTAL, x, y + 1.0, z, 8, 0.4, 0.4);
	}

	public static void phaseEnd(ServerLevel level, double x, double y, double z) {
		burst(level, ParticleTypes.REVERSE_PORTAL, x, y + 1.0, z, 30, 0.5, 0.1);
		sound(level, x, y, z, SoundEvents.ENDERMAN_TELEPORT, 0.5f, 1.8f);
	}

	// ---------- portal ----------

	public static void portalOpen(ServerLevel level, double x, double y, double z) {
		burst(level, ParticleTypes.PORTAL, x, y + 1.1, z, 60, 0.8, 0.6);
		sound(level, x, y, z, SoundEvents.ENDERMAN_TELEPORT, 0.8f, 0.7f);
	}

	/** Cincin portal tegak, menghadap arah (fx, fz). */
	public static void portalRing(ServerLevel level, double x, double y, double z, double fx, double fz, int tick, boolean second) {
		double sideX = -fz;
		double sideZ = fx;
		ParticleOptions type = second ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.PORTAL;
		for (int k = 0; k < 10; k++) {
			double angle = Math.toRadians(k * 36.0 + tick * 7.0);
			double across = Math.cos(angle) * 0.9;
			double up = Math.sin(angle) * 1.1;
			single(level, type, x + sideX * across, y + 1.1 + up, z + sideZ * across);
		}
	}

	// ---------- Mortal Draw ----------

	/** Fase "menarik napas": partikel berkumpul ke pemain. ratio 1 = baru mulai, 0 = siap tebas. */
	public static void drawWindup(ServerLevel level, ServerPlayer p, double ratio) {
		double radius = 0.5 + 1.8 * ratio;
		for (int k = 0; k < 10; k++) {
			double angle = Math.toRadians(k * 36.0 + ratio * 120.0);
			single(level, ParticleTypes.END_ROD,
				p.getX() + Math.cos(angle) * radius, p.getY() + 1.1, p.getZ() + Math.sin(angle) * radius);
		}
		if (ratio > 0.8) {
			sound(level, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_ACTIVATE, 0.5f, 2.0f);
		}
	}

	public static void drawRelease(ServerLevel level, double x, double y, double z) {
		bigSweep(level, x, y, z);
		burst(level, ParticleTypes.CRIT, x, y, z, 25, 0.6, 0.4);
		sound(level, x, y, z, SoundEvents.PLAYER_ATTACK_SWEEP, 1.2f, 0.7f);
		sound(level, x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.5f, 2.0f);
	}

	/** Busur tebasan melengkung, tegak lurus arah gelombang. */
	public static void drawArc(ServerLevel level, double x, double y, double z, Dir dir, int age) {
		Dir right = dir.right();
		for (int i = -5; i <= 5; i++) {
			double theta = Math.toRadians(i * 14.0);
			double side = Math.sin(theta) * BerserkConfig.DRAW_HALF_WIDTH;
			double back = (1.0 - Math.cos(theta)) * 1.5;
			double px = x + right.x() * side - dir.x() * back;
			double py = y + 0.15 * Math.abs(i);
			double pz = z + right.z() * side - dir.z() * back;
			single(level, (i % 2 == 0) ? ParticleTypes.END_ROD : ParticleTypes.CRIT, px, py, pz);
		}
		if (age % 2 == 0) {
			bigSweep(level, x, y, z);
		}
	}

	public static void drawHit(ServerLevel level, double x, double y, double z) {
		burst(level, ParticleTypes.CRIT, x, y, z, 15, 0.4, 0.5);
		sound(level, x, y, z, SoundEvents.PLAYER_ATTACK_CRIT, 1.0f, 0.9f);
	}

	public static void drawImpact(ServerLevel level, double x, double y, double z) {
		burst(level, ParticleTypes.CRIT, x, y, z, 12, 0.5, 0.3);
		sound(level, x, y, z, SoundEvents.PLAYER_ATTACK_SWEEP, 0.6f, 0.6f);
	}
}
