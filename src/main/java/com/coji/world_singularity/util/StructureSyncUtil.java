package com.coji.world_singularity.util;

import com.coji.world_singularity.network.StructureListPayload;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StructureSyncUtil {

    public static void syncStructures(ServerPlayer player) {
        ServerLevel level = player.serverLevel();

        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);

        List<ResourceLocation> ids = new ArrayList<>();

        for (ResourceLocation id : registry.keySet()) {
            ids.add(id);
        }

        ids.sort(
                Comparator
                        .comparing(ResourceLocation::getNamespace)
                        .thenComparing(ResourceLocation::getPath)
        );

        PacketDistributor.sendToPlayer(player, new StructureListPayload(ids));
    }
}