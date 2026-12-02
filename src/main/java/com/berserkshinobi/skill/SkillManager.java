package com.berserkshinobi.skill;

import com.berserkshinobi.BerserkConfig;
import com.berserkshinobi.net.ActionPayload;
import com.berserkshinobi.net.PhaseSyncPayload;
import com.berserkshinobi.state.BerserkState;
import com.berserkshinobi.state.PhaseState;
import com.berserkshinobi.util.Dir;
import com.berserkshinobi.util.Fx;
import com.berserkshinobi.util.Msg;
import com.berserkshinobi.util.Spaces;
import com.berserkshinobi.util.Teleporter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/**
 * Otak mod: semua logika skill jalan di server. Client cuma kirim tombol dan nampilin efek.
 * Semua state di sini hidup di thread server saja.
 */
public final class SkillManager {
	private SkillManager() {
	}

	// Waktu siap pakai (dalam tick server) per pemain
	private static final Map<UUID, Integer> TOGGLE_READY = new HashMap<>();
	private static final Map<UUID, Integer> MIST_READY = new HashMap<>();
	private static final Map<UUID, Integer> PHASE_READY = new HashMap<>();
	private static final Map<UUID, Integer> PORTAL_READY = new HashMap<>();
	private static final Map<UUID, Integer> DRAW_READY = new HashMap<>();
	private static final Map<UUID, Integer> ENTITY_PORTAL_READY = new HashMap<>();

	private static final Map<UUID, Integer> DODGE_UNTIL = new HashMap<>();
	private static final Map<UUID, Integer> PHASE_STARTED = new HashMap<>();
	private static final Map<UUID, PortalPair> PORTALS = new HashMap<>();
	private static final Set<UUID> SEEN = new HashSet<>();
	private static final List<DrawCast> CASTS = new ArrayList<>();
	private static final List<SlashWave> WAVES = new ArrayList<>();

	// ------------------------------------------------------------------
	// Helper
	// ------------------------------------------------------------------

	private static MinecraftServer server(ServerPlayer p) {
		return ((ServerLevel) p.level()).getServer();
	}

	private static int now(ServerPlayer p) {
		return server(p).getTickCount();
	}

	private static boolean ready(Map<UUID, Integer> map, UUID id, int now) {
		Integer t = map.get(id);
		return t == null || now >= t;
	}

	/** True kalau skill siap. Kalau belum, kasih tau sisa cooldown. Cooldown baru dipasang oleh pemanggil. */
	private static boolean cooldownOk(ServerPlayer p, Map<UUID, Integer> map, String name, int now) {
		UUID id = p.getUUID();
		if (ready(map, id, now)) {
			return true;
		}
		int left = (map.get(id) - now + 19) / 20;
		Msg.overlay(p, ChatFormatting.GRAY, name + " masih cooldown (" + left + " dtk)");
		return false;
	}

	/** Dipakai mixin: lagi kebal gara-gara Mist Raven / habis tembus tembok? */
	public static boolean isDodging(ServerPlayer p) {
		Integer until = DODGE_UNTIL.get(p.getUUID());
		return until != null && now(p) < until;
	}

	// ------------------------------------------------------------------
	// Input dari client
	// ------------------------------------------------------------------

	public static void handleAction(ServerPlayer player, int action, boolean pressed) {
		if (action == ActionPayload.PHASE && !pressed) {
			stopPhase(player);
			return;
		}
		if (!pressed) {
			return;
		}
		if (!player.isAlive() || player.isSpectator()) {
			return;
		}
		int now = now(player);

		if (action == ActionPayload.TOGGLE) {
			toggleMode(player, now);
			return;
		}
		if (!BerserkState.isBerserk(player.getUUID())) {
			Msg.overlay(player, ChatFormatting.GRAY, "Mode Human. Tekan tombol toggle buat masuk mode Berserk.");
			return;
		}
		switch (action) {
			case ActionPayload.MIST_RAVEN -> mistRaven(player, now);
			case ActionPayload.PHASE -> startPhase(player, now);
			case ActionPayload.PORTAL -> placePortal(player, now);
			case ActionPayload.MORTAL_DRAW -> startDraw(player, now);
			default -> {
			}
		}
	}

	// ------------------------------------------------------------------
	// Mode Human <-> Berserk
	// ------------------------------------------------------------------

	private static void toggleMode(ServerPlayer p, int now) {
		UUID id = p.getUUID();
		if (!ready(TOGGLE_READY, id, now)) {
			return;
		}
		TOGGLE_READY.put(id, now + BerserkConfig.TOGGLE_COOLDOWN);

		boolean on = !BerserkState.isBerserk(id);
		BerserkState.setBerserk(id, on);
		ServerLevel level = (ServerLevel) p.level();
		if (on) {
			Fx.berserkOn(level, p);
			Msg.overlay(p, ChatFormatting.DARK_RED, "MODE BERSERK AKTIF");
		} else {
			stopPhase(p);
			CASTS.removeIf(c -> c.owner.equals(id));
			Fx.berserkOff(level, p);
			Msg.overlay(p, ChatFormatting.GRAY, "Mode Human");
		}
	}

	// ------------------------------------------------------------------
	// Mist Raven
	// ------------------------------------------------------------------

	private static void mistRaven(ServerPlayer p, int now) {
		UUID id = p.getUUID();
		if (!cooldownOk(p, MIST_READY, "Mist Raven", now)) {
			return;
		}
		MIST_READY.put(id, now + BerserkConfig.MIST_COOLDOWN);

		ServerLevel level = (ServerLevel) p.level();
		Dir d = Dir.look(p);
		double dy = Math.max(-0.25, Math.min(0.8, d.y()));
		double sx = p.getX();
		double sy = p.getY();
		double sz = p.getZ();
		double bx = sx;
		double by = sy;
		double bz = sz;

		for (double t = 0.5; t <= BerserkConfig.MIST_DISTANCE; t += 0.5) {
			double x = sx + d.x() * t;
			double y = sy + dy * t;
			double z = sz + d.z() * t;
			if (!Spaces.isFree(level, BlockPos.containing(x, y, z))) {
				break;
			}
			bx = x;
			by = y;
			bz = z;
		}

		DODGE_UNTIL.put(id, now + BerserkConfig.MIST_INVULNERABLE_TICKS);
		Fx.mistDeparture(level, sx, sy, sz);
		if (Math.abs(bx - sx) + Math.abs(by - sy) + Math.abs(bz - sz) > 0.6) {
			Fx.mistTrail(level, sx, sy, sz, bx, by, bz);
			Teleporter.to(server(p), id, bx, by, bz);
		}
		Fx.mistArrival(level, bx, by, bz);
	}

	// ------------------------------------------------------------------
	// Tembus tembok
	// ------------------------------------------------------------------

	private static void startPhase(ServerPlayer p, int now) {
		UUID id = p.getUUID();
		if (PhaseState.isPhasing(id)) {
			return;
		}
		if (!cooldownOk(p, PHASE_READY, "Tembus tembok", now)) {
			return;
		}
		PhaseState.set(id, true);
		PHASE_STARTED.put(id, now);
		p.setNoGravity(true);
		ServerPlayNetworking.send(p, new PhaseSyncPayload(true));
		Fx.phaseStart((ServerLevel) p.level(), p.getX(), p.getY(), p.getZ());
	}

	public static void stopPhase(ServerPlayer p) {
		UUID id = p.getUUID();
		if (!PhaseState.isPhasing(id)) {
			return;
		}
		int now = now(p);
		PhaseState.set(id, false);
		PHASE_STARTED.remove(id);
		PHASE_READY.put(id, now + BerserkConfig.PHASE_COOLDOWN);
		p.setNoGravity(false);
		ServerPlayNetworking.send(p, new PhaseSyncPayload(false));
		DODGE_UNTIL.merge(id, now + 20, Math::max);

		ServerLevel level = (ServerLevel) p.level();
		BlockPos feet = p.blockPosition();
		if (!Spaces.isFree(level, feet)) {
			BlockPos safe = Spaces.nearestFree(level, feet, 8);
			if (safe != null) {
				Teleporter.to(server(p), id, safe.getX() + 0.5, safe.getY(), safe.getZ() + 0.5);
			}
		}
		Fx.phaseEnd(level, p.getX(), p.getY(), p.getZ());
	}

	// ------------------------------------------------------------------
	// Portal
	// ------------------------------------------------------------------

	private static void placePortal(ServerPlayer p, int now) {
		UUID id = p.getUUID();
		if (!cooldownOk(p, PORTAL_READY, "Portal", now)) {
			return;
		}
		ServerLevel level = (ServerLevel) p.level();
		Dir d = Dir.look(p);

		// Jalan lurus dari mata sampai ketemu blok padat
		double ex = p.getX();
		double ey = p.getEyeY();
		double ez = p.getZ();
		double px = ex;
		double py = ey;
		double pz = ez;
		for (double t = 0.5; t <= BerserkConfig.PORTAL_RANGE; t += 0.25) {
			double x = ex + d.x() * t;
			double y = ey + d.y() * t;
			double z = ez + d.z() * t;
			if (!Spaces.isPassable(level, BlockPos.containing(x, y, z))) {
				break;
			}
			px = x;
			py = y;
			pz = z;
		}

		// Turunkan sampai napak tanah (maksimal 8 blok)
		int bx = (int) Math.floor(px);
		int by = (int) Math.floor(py);
		int bz = (int) Math.floor(pz);
		int drop = 0;
		while (drop < 8 && Spaces.isPassable(level, new BlockPos(bx, by - 1, bz))) {
			by--;
			drop++;
		}
		BlockPos feet = new BlockPos(bx, by, bz);
		if (!Spaces.isFree(level, feet)) {
			Msg.overlay(p, ChatFormatting.GRAY, "Ga ada ruang buat portal di situ");
			return;
		}
		PORTAL_READY.put(id, now + BerserkConfig.PORTAL_COOLDOWN);

		Dir h = d.horizontal();
		Portal portal = new Portal(level, bx + 0.5, by, bz + 0.5, h.x(), h.z(), now + BerserkConfig.PORTAL_LIFETIME);
		PortalPair pair = PORTALS.computeIfAbsent(id, k -> new PortalPair());
		if (pair.a == null || pair.b != null || pair.a.level != level) {
			pair.a = portal;
			pair.b = null;
			Msg.overlay(p, ChatFormatting.LIGHT_PURPLE, "Portal A dibuat. Pakai lagi buat bikin portal B.");
		} else {
			pair.b = portal;
			Msg.overlay(p, ChatFormatting.LIGHT_PURPLE, "Portal B dibuat. Kedua portal tersambung.");
		}
		Fx.portalOpen(level, portal.x, portal.y, portal.z);
	}

	private static void tickPortals(MinecraftServer server, int now) {
		Iterator<PortalPair> it = PORTALS.values().iterator();
		while (it.hasNext()) {
			PortalPair pair = it.next();
			boolean expired = (pair.a != null && now >= pair.a.expiresAt) || (pair.b != null && now >= pair.b.expiresAt);
			if (expired || pair.a == null) {
				it.remove();
				continue;
			}
			if (now % 2 == 0) {
				Fx.portalRing(pair.a.level, pair.a.x, pair.a.y, pair.a.z, pair.a.fx, pair.a.fz, now, false);
				if (pair.b != null) {
					Fx.portalRing(pair.b.level, pair.b.x, pair.b.y, pair.b.z, pair.b.fx, pair.b.fz, now, true);
				}
			}
			if (pair.b != null) {
				passThrough(server, pair.a, pair.b, now);
				passThrough(server, pair.b, pair.a, now);
			}
		}
	}

	private static void passThrough(MinecraftServer server, Portal from, Portal to, int now) {
		AABB box = new AABB(from.x - 0.9, from.y - 0.1, from.z - 0.9, from.x + 0.9, from.y + 2.3, from.z + 0.9);
		List<Entity> found = from.level.getEntitiesOfClass(Entity.class, box, e -> e.isAlive() && !e.isSpectator());
		for (Entity e : found) {
			UUID id = e.getUUID();
			if (!ready(ENTITY_PORTAL_READY, id, now)) {
				continue;
			}
			ENTITY_PORTAL_READY.put(id, now + BerserkConfig.PORTAL_ENTITY_COOLDOWN);

			// Keluar sedikit di depan portal tujuan (kalau ada ruang)
			double tx = to.x;
			double tz = to.z;
			double ox = to.x + to.fx * 1.3;
			double oz = to.z + to.fz * 1.3;
			if (Spaces.isFree(to.level, BlockPos.containing(ox, to.y, oz))) {
				tx = ox;
				tz = oz;
			}
			Teleporter.to(server, id, tx, to.y, tz);
			Fx.portalOpen(to.level, tx, to.y, tz);
		}
	}

	// ------------------------------------------------------------------
	// Mortal Draw
	// ------------------------------------------------------------------

	private static void startDraw(ServerPlayer p, int now) {
		UUID id = p.getUUID();
		if (!cooldownOk(p, DRAW_READY, "Mortal Draw", now)) {
			return;
		}
		DRAW_READY.put(id, now + BerserkConfig.DRAW_COOLDOWN);
		CASTS.add(new DrawCast(id, now + BerserkConfig.DRAW_WINDUP_TICKS));
	}

	private static void tickCasts(MinecraftServer server, int now) {
		Iterator<DrawCast> it = CASTS.iterator();
		while (it.hasNext()) {
			DrawCast c = it.next();
			ServerPlayer p = server.getPlayerList().getPlayer(c.owner);
			if (p == null || !p.isAlive() || !BerserkState.isBerserk(c.owner)) {
				it.remove();
				continue;
			}
			ServerLevel level = (ServerLevel) p.level();
			if (now < c.releaseAt) {
				double ratio = (double) (c.releaseAt - now) / BerserkConfig.DRAW_WINDUP_TICKS;
				Fx.drawWindup(level, p, ratio);
			} else {
				releaseDraw(p, level);
				it.remove();
			}
		}
	}

	private static void releaseDraw(ServerPlayer p, ServerLevel level) {
		Dir d = Dir.look(p);
		double x = p.getX() + d.x() * 0.8;
		double y = p.getY() + 1.2 + d.y() * 0.8;
		double z = p.getZ() + d.z() * 0.8;
		Fx.drawRelease(level, x, y, z);
		WAVES.add(new SlashWave(p.getUUID(), level, x, y, z, d));
	}

	private static void tickWaves(MinecraftServer server) {
		Iterator<SlashWave> it = WAVES.iterator();
		while (it.hasNext()) {
			SlashWave w = it.next();
			ServerPlayer owner = server.getPlayerList().getPlayer(w.owner);
			if (owner == null || w.age >= BerserkConfig.DRAW_WAVE_TICKS) {
				it.remove();
				continue;
			}
			w.age++;
			w.x += w.dir.x() * BerserkConfig.DRAW_WAVE_SPEED;
			w.y += w.dir.y() * BerserkConfig.DRAW_WAVE_SPEED;
			w.z += w.dir.z() * BerserkConfig.DRAW_WAVE_SPEED;

			// Gelombang berhenti kalau nabrak blok padat
			if (!Spaces.isPassable(w.level, BlockPos.containing(w.x, w.y, w.z))) {
				Fx.drawImpact(w.level, w.x, w.y, w.z);
				it.remove();
				continue;
			}
			Fx.drawArc(w.level, w.x, w.y, w.z, w.dir, w.age);

			double half = BerserkConfig.DRAW_HALF_WIDTH;
			AABB box = new AABB(w.x - half, w.y - 1.0, w.z - half, w.x + half, w.y + 1.8, w.z + half);
			List<LivingEntity> targets = w.level.getEntitiesOfClass(LivingEntity.class, box,
				e -> e != owner && e.isAlive() && !w.hit.contains(e.getUUID()));
			for (LivingEntity target : targets) {
				w.hit.add(target.getUUID());
				target.hurtServer(w.level, w.level.damageSources().playerAttack(owner), BerserkConfig.DRAW_DAMAGE);
				Fx.drawHit(w.level, target.getX(), target.getY() + target.getBbHeight() * 0.5, target.getZ());
			}
		}
	}

	// ------------------------------------------------------------------
	// Tick server
	// ------------------------------------------------------------------

	public static void tick(MinecraftServer server) {
		int now = server.getTickCount();
		List<ServerPlayer> players = new ArrayList<>(server.getPlayerList().getPlayers());
		Set<UUID> online = new HashSet<>();

		for (ServerPlayer p : players) {
			UUID id = p.getUUID();
			online.add(id);
			if (SEEN.add(id)) {
				onJoin(p);
			}
			boolean berserk = BerserkState.isBerserk(id);
			boolean phasing = PhaseState.isPhasing(id);

			if (berserk && p.isAlive()) {
				if (now % 5 == 0) {
					Fx.aura((ServerLevel) p.level(), p);
				}
				if (!phasing && now % 20 == 0) {
					Msg.berserkIndicator(p);
				}
			}

			if (phasing) {
				Integer started = PHASE_STARTED.get(id);
				if (!berserk || !p.isAlive() || p.isSpectator() || started == null
					|| now - started >= BerserkConfig.PHASE_MAX_TICKS) {
					stopPhase(p);
				} else {
					if (now % 3 == 0) {
						Fx.phaseAura((ServerLevel) p.level(), p.getX(), p.getY(), p.getZ());
					}
					if (now % 10 == 0) {
						double left = (BerserkConfig.PHASE_MAX_TICKS - (now - started)) / 20.0;
						Msg.overlay(p, ChatFormatting.DARK_PURPLE,
							String.format(Locale.ROOT, "TEMBUS TEMBOK %.1f dtk", left));
					}
				}
			}
		}
		SEEN.retainAll(online);

		// Pemain keluar saat lagi tembus tembok
		for (UUID id : new ArrayList<>(PHASE_STARTED.keySet())) {
			if (!online.contains(id)) {
				PHASE_STARTED.remove(id);
				PhaseState.set(id, false);
			}
		}

		tickCasts(server, now);
		tickWaves(server);
		tickPortals(server, now);

		if (now % 200 == 0) {
			cleanup(now);
		}
	}

	/** Pemain baru masuk: bersihin sisa gravitasi mati kalau game sempat crash waktu tembus tembok. */
	private static void onJoin(ServerPlayer p) {
		if (!PhaseState.isPhasing(p.getUUID()) && p.isNoGravity()) {
			p.setNoGravity(false);
		}
	}

	private static void cleanup(int now) {
		TOGGLE_READY.values().removeIf(t -> t <= now);
		MIST_READY.values().removeIf(t -> t <= now);
		PHASE_READY.values().removeIf(t -> t <= now);
		PORTAL_READY.values().removeIf(t -> t <= now);
		DRAW_READY.values().removeIf(t -> t <= now);
		ENTITY_PORTAL_READY.values().removeIf(t -> t <= now);
		DODGE_UNTIL.values().removeIf(t -> t <= now);
	}

	public static void reset() {
		TOGGLE_READY.clear();
		MIST_READY.clear();
		PHASE_READY.clear();
		PORTAL_READY.clear();
		DRAW_READY.clear();
		ENTITY_PORTAL_READY.clear();
		DODGE_UNTIL.clear();
		PHASE_STARTED.clear();
		PORTALS.clear();
		SEEN.clear();
		CASTS.clear();
		WAVES.clear();
		PhaseState.clear();
	}

	// ------------------------------------------------------------------
	// Data kecil
	// ------------------------------------------------------------------

	private static final class Portal {
		final ServerLevel level;
		final double x;
		final double y;
		final double z;
		final double fx;
		final double fz;
		final int expiresAt;

		Portal(ServerLevel level, double x, double y, double z, double fx, double fz, int expiresAt) {
			this.level = level;
			this.x = x;
			this.y = y;
			this.z = z;
			this.fx = fx;
			this.fz = fz;
			this.expiresAt = expiresAt;
		}
	}

	private static final class PortalPair {
		Portal a;
		Portal b;
	}

	private static final class DrawCast {
		final UUID owner;
		final int releaseAt;

		DrawCast(UUID owner, int releaseAt) {
			this.owner = owner;
			this.releaseAt = releaseAt;
		}
	}

	private static final class SlashWave {
		final UUID owner;
		final ServerLevel level;
		final Dir dir;
		final Set<UUID> hit = new HashSet<>();
		double x;
		double y;
		double z;
		int age;

		SlashWave(UUID owner, ServerLevel level, double x, double y, double z, Dir dir) {
			this.owner = owner;
			this.level = level;
			this.x = x;
			this.y = y;
			this.z = z;
			this.dir = dir;
		}
	}
}
