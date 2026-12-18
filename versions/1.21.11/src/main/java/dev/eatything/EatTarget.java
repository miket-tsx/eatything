package dev.eatything;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record EatTarget(int kind, BlockPos pos, int entityId) {
    private static final StreamCodec<RegistryFriendlyByteBuf, BlockPos> BLOCK_POS_CODEC = StreamCodec.of(
            (buf, pos) -> buf.writeBlockPos(pos),
            buf -> buf.readBlockPos()
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, EatTarget> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, EatTarget::kind,
            BLOCK_POS_CODEC, EatTarget::pos,
            ByteBufCodecs.VAR_INT, EatTarget::entityId,
            EatTarget::new
    );
}
