package com.coji.world_singularity.network;

import com.coji.world_singularity.WorldSingularity;
import com.coji.world_singularity.client.ClientStructureCache;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record StructureListPayload(List<ResourceLocation> structures) implements CustomPacketPayload {
    public static final Type<StructureListPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(WorldSingularity.MODID, "structure_list"));

    public static final StreamCodec<FriendlyByteBuf, StructureListPayload> CODEC =
            StreamCodec.ofMember(StructureListPayload::write, StructureListPayload::read);

    public static StructureListPayload read(FriendlyByteBuf buf) {
        int size = buf.readInt();
        List<ResourceLocation> structures = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            structures.add(buf.readResourceLocation());
        }

        return new StructureListPayload(structures);
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeInt(structures.size());

        for (ResourceLocation id : structures) {
            buf.writeResourceLocation(id);
        }
    }

    public static void handle(StructureListPayload payload, IPayloadContext context) {
        if (context.flow().isClientbound()) {
            context.enqueueWork(() -> ClientStructureCache.setStructures(payload.structures()));
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}