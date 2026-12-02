package com.berserkshinobi;

/**
 * Semua angka skill ada di sini. Satuan waktu = tick (20 tick = 1 detik).
 * Ubah angkanya, build ulang, selesai.
 */
public final class BerserkConfig {
	private BerserkConfig() {
	}

	// Toggle mode Human <-> Berserk
	public static final int TOGGLE_COOLDOWN = 20;

	// Mist Raven: menghilang jadi kabut + gagak, kebal sebentar, lalu loncat ke arah pandang
	public static final int MIST_COOLDOWN = 50;
	public static final double MIST_DISTANCE = 9.0;
	public static final int MIST_INVULNERABLE_TICKS = 14;

	// Tembus tembok: tahan tombol. Ada batas durasi supaya ga bisa dipakai selamanya
	public static final int PHASE_MAX_TICKS = 160;
	public static final int PHASE_COOLDOWN = 100;
	public static final double PHASE_VERTICAL_SPEED = 0.35;

	// Portal: pemakaian 1 = portal A, pemakaian 2 = portal B (tersambung)
	public static final int PORTAL_COOLDOWN = 20;
	public static final int PORTAL_LIFETIME = 600;
	public static final double PORTAL_RANGE = 24.0;
	public static final int PORTAL_ENTITY_COOLDOWN = 40;

	// Mortal Draw: gelombang tebasan lurus ke depan (tanpa ayun pedang)
	public static final int DRAW_COOLDOWN = 80;
	public static final int DRAW_WINDUP_TICKS = 6;
	public static final int DRAW_WAVE_TICKS = 12;
	public static final double DRAW_WAVE_SPEED = 1.6;
	public static final double DRAW_HALF_WIDTH = 2.2;
	public static final float DRAW_DAMAGE = 20.0f;
}
