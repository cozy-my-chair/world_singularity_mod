package com.coji.world_singularity.network;

import com.coji.world_singularity.WorldSingularity;
import com.coji.world_singularity.blockentity.SingularityAnchorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AnchorRenamePayload(BlockPos pos, String name) implements CustomPacketPayload {

    public static final Type<AnchorRenamePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(WorldSingularity.MODID, "anchor_rename"));

    public static final StreamCodec<FriendlyByteBuf, AnchorRenamePayload> CODEC =
            StreamCodec.ofMember(AnchorRenamePayload::write, AnchorRenamePayload::read);

    public static AnchorRenamePayload read(FriendlyByteBuf buf) {
        BlockPos pos = buf.readBlockPos();
        String name = buf.readUtf(64);
        return new AnchorRenamePayload(pos, name);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBlockPos(pos);
        buf.writeUtf(name, 64);
    }

    public static void handle(AnchorRenamePayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) return;

            String fixedName = payload.name().trim();
            if (fixedName.isEmpty()) {
                fixedName = "Unnamed Anchor";
            }

            if (fixedName.length() > 64) {
                fixedName = fixedName.substring(0, 64);
            }

            BlockEntity be = player.level().getBlockEntity(payload.pos());

            if (be instanceof SingularityAnchorBlockEntity anchor) {
                anchor.setAnchorName(fixedName);
                player.sendSystemMessage(Component.literal("Anchor renamed to: " + fixedName));
            } else {
                player.sendSystemMessage(Component.literal("Anchor not found."));
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}