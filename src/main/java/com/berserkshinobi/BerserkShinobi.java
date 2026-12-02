package com.berserkshinobi;

import com.berserkshinobi.net.ActionPayload;
import com.berserkshinobi.net.PhaseSyncPayload;
import com.berserkshinobi.skill.SkillManager;
import com.berserkshinobi.state.BerserkState;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BerserkShinobi implements ModInitializer {
	public static final String MOD_ID = "berserk_shinobi";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		BerserkState.load();

		// Client -> Server: tombol skill ditekan / dilepas
		PayloadTypeRegistry.serverboundPlay().register(ActionPayload.TYPE, ActionPayload.CODEC);
		// Server -> Client: status "lagi tembus tembok" (client butuh ini buat noclip)
		PayloadTypeRegistry.clientboundPlay().register(PhaseSyncPayload.TYPE, PhaseSyncPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(ActionPayload.TYPE, (payload, context) ->
			SkillManager.handleAction(context.player(), payload.action(), payload.pressed()));

		ServerTickEvents.END_SERVER_TICK.register(SkillManager::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> SkillManager.reset());

		LOGGER.info("Berserk Shinobi siap. Mode Human / Berserk aktif.");
	}
}
