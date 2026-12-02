package com.berserkshinobi.mixin;

import com.berserkshinobi.skill.SkillManager;
import com.berserkshinobi.state.PhaseState;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
	protected LivingEntityMixin(EntityType<?> type, Level level) {
		super(type, level);
	}

	/**
	 * Tembus tembok. Player.tick() mereset noPhysics tiap tick, jadi kita nyalain lagi
	 * di awal LivingEntity.tick() (dipanggil setelah reset itu, sebelum gerakan dihitung).
	 * Jalan di client dan server, datanya dari PhaseState.
	 */
	@Inject(method = "tick", at = @At("HEAD"))
	private void berserk$phase(CallbackInfo ci) {
		if ((Object) this instanceof Player player && PhaseState.isPhasing(player.getUUID())) {
			this.noPhysics = true;
		}
	}

	/** Mist Raven: kebal damage selama durasi singkat (kecuali damage yang memang nembus invulnerable, mis. void). */
	@Inject(method = "hurtServer", at = @At("HEAD"), cancellable = true)
	private void berserk$dodge(ServerLevel level, DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof ServerPlayer player
			&& SkillManager.isDodging(player)
			&& !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
			cir.setReturnValue(false);
		}
	}
}
