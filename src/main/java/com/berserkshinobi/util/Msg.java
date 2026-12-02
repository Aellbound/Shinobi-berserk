package com.berserkshinobi.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** Pesan singkat di atas hotbar (action bar). */
public final class Msg {
	private Msg() {
	}

	public static void overlay(ServerPlayer player, ChatFormatting color, String text) {
		player.sendOverlayMessage(Component.literal(text).withStyle(color));
	}

	public static void berserkIndicator(ServerPlayer player) {
		player.sendOverlayMessage(Component.literal("BERSERK").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
	}
}
