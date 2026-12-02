package com.berserkshinobi.net;

import com.berserkshinobi.BerserkShinobi;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client -> Server. "action" = skill mana, "pressed" = ditekan (true) atau dilepas (false). */
public record ActionPayload(int action, boolean pressed) implements CustomPacketPayload {
	public static final int TOGGLE = 0;
	public static final int MIST_RAVEN = 1;
	public static final int PHASE = 2;
	public static final int PORTAL = 3;
	public static final int MORTAL_DRAW = 4;

	public static final CustomPacketPayload.Type<ActionPayload> TYPE =
		new CustomPacketPayload.Type<>(BerserkShinobi.id("action"));

	public static final StreamCodec<RegistryFriendlyByteBuf, ActionPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.VAR_INT, ActionPayload::action,
		ByteBufCodecs.BOOL, ActionPayload::pressed,
		ActionPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
