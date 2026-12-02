package com.berserkshinobi.client;

import com.berserkshinobi.BerserkConfig;
import com.berserkshinobi.BerserkShinobi;
import com.berserkshinobi.net.ActionPayload;
import com.berserkshinobi.net.PhaseSyncPayload;
import com.berserkshinobi.state.PhaseState;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;

public class BerserkShinobiClient implements ClientModInitializer {
	private static KeyMapping toggleKey;
	private static KeyMapping mistKey;
	private static KeyMapping phaseKey;
	private static KeyMapping portalKey;
	private static KeyMapping drawKey;
	private static boolean phaseWasDown = false;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(BerserkShinobi.id("main"));

		// Semua tombol bisa diganti di Options > Controls > Key Binds > Berserk Shinobi
		toggleKey = register("toggle_mode", InputConstants.KEY_R, category);
		mistKey = register("mist_raven", InputConstants.KEY_V, category);
		phaseKey = register("phase", InputConstants.KEY_G, category);
		portalKey = register("portal", InputConstants.KEY_Z, category);
		drawKey = register("mortal_draw", InputConstants.KEY_B, category);

		ClientPlayNetworking.registerGlobalReceiver(PhaseSyncPayload.TYPE, (payload, context) -> {
			LocalPlayer player = context.client().player;
			if (player != null) {
				PhaseState.set(player.getUUID(), payload.phasing());
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(BerserkShinobiClient::onTick);
	}

	private static KeyMapping register(String name, int key, KeyMapping.Category category) {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key." + BerserkShinobi.MOD_ID + "." + name,
			InputConstants.Type.KEYSYM,
			key,
			category
		));
	}

	private static void send(int action, boolean pressed) {
		ClientPlayNetworking.send(new ActionPayload(action, pressed));
	}

	private static void onTick(Minecraft client) {
		LocalPlayer player = client.player;
		if (player == null) {
			phaseWasDown = false;
			return;
		}

		while (toggleKey.consumeClick()) {
			send(ActionPayload.TOGGLE, true);
		}
		while (mistKey.consumeClick()) {
			send(ActionPayload.MIST_RAVEN, true);
		}
		while (portalKey.consumeClick()) {
			send(ActionPayload.PORTAL, true);
		}
		while (drawKey.consumeClick()) {
			send(ActionPayload.MORTAL_DRAW, true);
		}

		// Tembus tembok: tahan tombol. Kirim saat ditekan dan saat dilepas.
		boolean down = phaseKey.isDown();
		if (down != phaseWasDown) {
			phaseWasDown = down;
			send(ActionPayload.PHASE, down);
		}

		// Saat tembus tembok: lompat = naik, jongkok = turun (gravitasi sudah dimatikan server)
		if (PhaseState.isPhasing(player.getUUID())) {
			double vy = 0.0;
			if (client.options.keyJump.isDown()) {
				vy += BerserkConfig.PHASE_VERTICAL_SPEED;
			}
			if (client.options.keyShift.isDown()) {
				vy -= BerserkConfig.PHASE_VERTICAL_SPEED;
			}
			Vec3 motion = player.getDeltaMovement();
			player.setDeltaMovement(motion.x(), vy, motion.z());
		}
	}
}
