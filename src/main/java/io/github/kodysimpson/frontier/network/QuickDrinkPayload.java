package io.github.kodysimpson.frontier.network;

import io.github.kodysimpson.frontier.Frontier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Empty client request asking the server to attempt a quick drink.
 */
public record QuickDrinkPayload() implements CustomPacketPayload {
	public static final QuickDrinkPayload INSTANCE = new QuickDrinkPayload();
	public static final Type<QuickDrinkPayload> TYPE = new Type<>(Frontier.id("quick_drink"));
	public static final StreamCodec<RegistryFriendlyByteBuf, QuickDrinkPayload> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public Type<QuickDrinkPayload> type() {
		return TYPE;
	}
}
