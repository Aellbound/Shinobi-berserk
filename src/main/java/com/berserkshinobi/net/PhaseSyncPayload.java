package com.berserkshinobi.net;

import com.berserkshinobi.BerserkShinobi;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Server -> Client. Kasih tau client apakah pemain ini sedang tembus tembok. */
public record PhaseSyncPayload(boolean phasing) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<PhaseSyncPayload> TYPE =
		new CustomPacketPayload.Type<>(BerserkShinobi.id("phase_sync"));

	public static final StreamCodec<RegistryFriendlyByteBuf, PhaseSyncPayload> CODEC = StreamCodec.composite(
		ByteBufCodecs.BOOL, PhaseSyncPayload::phasing,
		PhaseSyncPayload::new
	);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
