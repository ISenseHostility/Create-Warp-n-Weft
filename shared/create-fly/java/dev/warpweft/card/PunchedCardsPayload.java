package dev.warpweft.card;

import dev.warpweft.WarpWeft;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** The message with the {@link PunchedCards}. */
public record PunchedCardsPayload(PunchedCards cards) implements CustomPacketPayload {

	public static final Type<PunchedCardsPayload> TYPE = new Type<>(WarpWeft.id("punched_cards"));
	public static final StreamCodec<ByteBuf, PunchedCardsPayload> CODEC = ByteBufCodecs.fromCodec(PunchedCards.CODEC)
		.map(PunchedCardsPayload::new, PunchedCardsPayload::cards);

	@Override
	public Type<PunchedCardsPayload> type() {
		return TYPE;
	}
}
