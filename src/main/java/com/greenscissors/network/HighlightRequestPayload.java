package com.greenscissors.network;

import com.greenscissors.GreenscissorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent by the client when the highlight key is pressed. The server is the authority for radius, duration and cooldown.
 */
public record HighlightRequestPayload() implements CustomPacketPayload {
	public static final HighlightRequestPayload INSTANCE = new HighlightRequestPayload();
	public static final Type<HighlightRequestPayload> TYPE = new Type<>(GreenscissorsMod.id("highlight_request"));
	public static final StreamCodec<RegistryFriendlyByteBuf, HighlightRequestPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
