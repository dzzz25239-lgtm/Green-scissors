package com.greenscissors.network;

import com.greenscissors.GreenscissorsMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Server response for a highlight request, used for action bar feedback and a cooldown estimate on the client.
 */
public record HighlightResultPayload(Result result, int mobCount, int cooldownTicks) implements CustomPacketPayload {
	public static final Type<HighlightResultPayload> TYPE = new Type<>(GreenscissorsMod.id("highlight_result"));
	public static final StreamCodec<RegistryFriendlyByteBuf, HighlightResultPayload> STREAM_CODEC = StreamCodec.of(
		(buf, payload) -> {
			buf.writeVarInt(payload.result().ordinal());
			buf.writeVarInt(payload.mobCount());
			buf.writeVarInt(payload.cooldownTicks());
		},
		buf -> {
			int ordinal = buf.readVarInt();
			Result[] results = Result.values();
			Result result = results[Math.max(0, Math.min(ordinal, results.length - 1))];
			return new HighlightResultPayload(result, buf.readVarInt(), buf.readVarInt());
		}
	);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public enum Result {
		ACTIVATED,
		NO_MOBS,
		ON_COOLDOWN
	}
}
