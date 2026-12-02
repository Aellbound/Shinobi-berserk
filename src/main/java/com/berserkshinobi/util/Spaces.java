package com.berserkshinobi.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/** Pengecekan ruang kosong buat teleport. */
public final class Spaces {
	private Spaces() {
	}

	/** Blok ini ga punya collision (udara, rumput, dll). */
	public static boolean isPassable(ServerLevel level, BlockPos pos) {
		return level.getBlockState(pos).getCollisionShape(level, pos).isEmpty();
	}

	/** Cukup buat berdiri: blok kaki dan blok kepala sama-sama kosong. */
	public static boolean isFree(ServerLevel level, BlockPos feet) {
		return isPassable(level, feet) && isPassable(level, feet.above());
	}

	/** Cari tempat berdiri kosong terdekat. Utamakan yang ada lantainya. Null kalau ga ada. */
	public static BlockPos nearestFree(ServerLevel level, BlockPos origin, int radius) {
		BlockPos best = search(level, origin, radius, true);
		if (best == null) {
			best = search(level, origin, radius, false);
		}
		return best;
	}

	private static BlockPos search(ServerLevel level, BlockPos origin, int radius, boolean needFloor) {
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (int dy = -radius; dy <= radius; dy++) {
			for (int dx = -radius; dx <= radius; dx++) {
				for (int dz = -radius; dz <= radius; dz++) {
					BlockPos p = origin.offset(dx, dy, dz);
					if (!isFree(level, p)) {
						continue;
					}
					if (needFloor && isPassable(level, p.below())) {
						continue;
					}
					double dist = dx * dx + dy * dy * 1.5 + dz * dz;
					if (dist < bestDist) {
						bestDist = dist;
						best = p;
					}
				}
			}
		}
		return best;
	}
}
