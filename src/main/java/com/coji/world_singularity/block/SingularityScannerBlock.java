package com.coji.world_singularity.block;

import com.coji.world_singularity.blockentity.SingularityAnchorBlockEntity;
import com.coji.world_singularity.data.AnchorSavedData;
import com.coji.world_singularity.menu.SingularityScannerMenu;
import com.coji.world_singularity.util.StructureSyncUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import java.util.Comparator;
import net.minecraft.resources.ResourceLocation;

public class SingularityScannerBlock extends Block {

    public SingularityScannerBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                            Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        if (player instanceof ServerPlayer serverPlayer) {
            StructureSyncUtil.syncStructures(serverPlayer);

            serverPlayer.openMenu(
                    new SimpleMenuProvider(
                            (containerId, inventory, p) -> {
                                var registry = serverPlayer.serverLevel()
                                        .registryAccess()
                                        .registryOrThrow(Registries.STRUCTURE);

                                var structures = registry.keySet().stream()
                                        .sorted(
                                                Comparator
                                                        .comparing((ResourceLocation id) -> id.getNamespace())
                                                        .thenComparing(ResourceLocation::getPath)
                                        )
                                        .toList();
                                var rawAnchors = AnchorSavedData.get(serverPlayer.serverLevel()).getAnchors();

                                var anchors = rawAnchors.stream().map(anchor -> {
                                    String name = anchor.name();

                                    var be = serverPlayer.serverLevel().getBlockEntity(
                                            new BlockPos(anchor.x(), anchor.y(), anchor.z())
                                    );

                                    if (be instanceof com.coji.world_singularity.blockentity.SingularityAnchorBlockEntity anchorBE) {
                                        name = anchorBE.getAnchorName();
                                    }

                                    return new AnchorSavedData.AnchorEntry(
                                            anchor.dimension(),
                                            anchor.x(),
                                            anchor.y(),
                                            anchor.z(),
                                            name
                                    );
                                }).toList();

                                return new SingularityScannerMenu(containerId, inventory, structures, anchors);
                            },
                            Component.literal("Singularity Scanner")
                    ),
                    buf -> {
                        var registry = serverPlayer.serverLevel()
                                .registryAccess()
                                .registryOrThrow(Registries.STRUCTURE);

                        var structures = registry.keySet().stream()
                                .sorted(
                                        Comparator
                                                .comparing((ResourceLocation id) -> id.getNamespace())
                                                .thenComparing(ResourceLocation::getPath)
                                )
                                .toList();

                        buf.writeVarInt(structures.size());
                        for (var id : structures) {
                            buf.writeResourceLocation(id);
                        }

                        var anchors = AnchorSavedData.get(serverPlayer.serverLevel()).getAnchors();

                        buf.writeVarInt(anchors.size());
                        for (var anchor : anchors) {
                            buf.writeResourceLocation(anchor.dimension());
                            buf.writeInt(anchor.x());
                            buf.writeInt(anchor.y());
                            buf.writeInt(anchor.z());

                            String name = anchor.name();

                            BlockEntity be = serverPlayer.serverLevel().getBlockEntity(
                                    new BlockPos(anchor.x(), anchor.y(), anchor.z())
                            );

                            if (be instanceof SingularityAnchorBlockEntity anchorBE) {
                                name = anchorBE.getAnchorName();
                            }

                            buf.writeUtf(name, 64);
                        }
                    }
            );
        }

        return InteractionResult.SUCCESS;
    }
}