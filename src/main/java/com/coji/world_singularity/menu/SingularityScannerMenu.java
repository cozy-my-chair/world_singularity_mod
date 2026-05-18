package com.coji.world_singularity.menu;

import com.coji.world_singularity.config.ModConfig;
import com.coji.world_singularity.data.AnchorSavedData;
import com.coji.world_singularity.registry.ModItems;
import com.coji.world_singularity.registry.ModMenus;
import com.coji.world_singularity.util.Cost;
import com.coji.world_singularity.util.CostUtil;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import java.util.ArrayList;
import java.util.List;

public class SingularityScannerMenu extends AbstractContainerMenu {
    public static final int ANCHOR_BUTTON_OFFSET = 10000;
    private static final long SCANNER_COOLDOWN_TICKS = 40;
    private static final Map<UUID, Long> SCANNER_COOLDOWNS = new HashMap<>();
    private final List<ResourceLocation> structures;
    private final List<AnchorSavedData.AnchorEntry> anchors;

    public SingularityScannerMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, List.of(), List.of());
    }

    public SingularityScannerMenu(int containerId, Inventory inventory,
                                  List<ResourceLocation> structures,
                                  List<AnchorSavedData.AnchorEntry> anchors) {
        super(ModMenus.SINGULARITY_SCANNER.get(), containerId);
        this.structures = new ArrayList<>(structures);
        this.anchors = new ArrayList<>(anchors);
    }

    public SingularityScannerMenu(int containerId, Inventory inventory, FriendlyByteBuf buf) {
        super(ModMenus.SINGULARITY_SCANNER.get(), containerId);

        this.structures = new ArrayList<>();
        this.anchors = new ArrayList<>();

        int structureSize = buf.readVarInt();
        for (int i = 0; i < structureSize; i++) {
            this.structures.add(buf.readResourceLocation());
        }

        int anchorSize = buf.readVarInt();
        for (int i = 0; i < anchorSize; i++) {
            ResourceLocation dimension = buf.readResourceLocation();
            int x = buf.readInt();
            int y = buf.readInt();
            int z = buf.readInt();
            String name = buf.readUtf(64);

            this.anchors.add(new AnchorSavedData.AnchorEntry(dimension, x, y, z, name));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!checkScannerCooldown(player)) {
            return false;
        }
        if (buttonId >= ANCHOR_BUTTON_OFFSET) {
            int anchorIndex = buttonId - ANCHOR_BUTTON_OFFSET;

            if (anchorIndex < 0 || anchorIndex >= anchors.size()) {
                return false;
            }

            findAnchor(player, anchors.get(anchorIndex));
            return true;
        }

        if (buttonId < 0 || buttonId >= structures.size()) {
            return false;
        }

        ResourceLocation structureId = structures.get(buttonId);
        ResourceKey<Structure> key = ResourceKey.create(Registries.STRUCTURE, structureId);

        findSingleStructure(player, key, structureId.toString());
        return true;
    }

    public List<ResourceLocation> getStructures() {
        return structures;
    }

    public List<AnchorSavedData.AnchorEntry> getAnchors() {
        return anchors;
    }

    private void findAnchor(Player player, AnchorSavedData.AnchorEntry anchor) {
        String anchorId = "world_singularity:singularity_anchor";

        List<Cost> costs = CostUtil.parseException(anchorId, ModConfig.EXCEPTION_COSTS.get());

        if (costs == null && ModConfig.USE_DEFAULT_COST.get()) {
            costs = CostUtil.parseCostList(ModConfig.DEFAULT_COSTS.get());
        }

        if (costs != null && !consumeCosts(player, costs)) {
            player.sendSystemMessage(Component.translatable(
                    "message.world_singularity.not_enough_materials"
            ));
            return;
        }

        ItemStack graph = new ItemStack(ModItems.SINGULARITY_GRAPH.get());

        CustomData data = graph.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);

        data = data.update(tag -> {
            tag.putInt("x", anchor.x());
            tag.putInt("y", anchor.y() + 1);
            tag.putInt("z", anchor.z());
            tag.putString("dimension", anchor.dimension().toString());
            tag.putString("structure", anchor.name());
        });

        graph.set(DataComponents.CUSTOM_DATA, data);

        if (!player.getInventory().add(graph)) {
            player.drop(graph, false);
        }

        player.sendSystemMessage(Component.translatable(
                "message.world_singularity.anchor_recorded",
                anchor.name()
        ));

        player.closeContainer();
    }

    private void findSingleStructure(Player player, ResourceKey<Structure> structureKey, String structureId) {
        List<Cost> costs = CostUtil.parseException(structureId, ModConfig.EXCEPTION_COSTS.get());

        if (costs == null && ModConfig.USE_DEFAULT_COST.get()) {
            costs = CostUtil.parseCostList(ModConfig.DEFAULT_COSTS.get());
        }

        if (costs != null && !consumeCosts(player, costs)) {
            player.sendSystemMessage(Component.translatable(
                    "message.world_singularity.not_enough_materials"
            ));
            return;
        }

        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        var registry = serverLevel.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var optionalHolder = registry.getHolder(structureKey);

        if (optionalHolder.isEmpty()) {
            player.sendSystemMessage(Component.translatable(
                    "message.world_singularity.structure_registry_missing",
                    structureId
            ));
            player.closeContainer();
            return;
        }

        Holder<Structure> holder = optionalHolder.get();

        Pair<BlockPos, Holder<Structure>> result =
                serverLevel.getChunkSource().getGenerator().findNearestMapStructure(
                        serverLevel,
                        HolderSet.direct(holder),
                        player.blockPosition(),
                        300,
                        false
                );

        if (result == null) {
            player.sendSystemMessage(Component.translatable(
                    "message.world_singularity.structure_not_found2",
                    structureId
            ));
            player.closeContainer();
            return;
        }

        giveGraph(player, result.getFirst(), structureId);
    }

    private void giveGraph(Player player, BlockPos found, String structureId) {
        ItemStack graph = new ItemStack(ModItems.SINGULARITY_GRAPH.get());

        CustomData data = graph.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);

        data = data.update(tag -> {
            tag.putInt("x", found.getX());
            tag.putInt("z", found.getZ());
            tag.putString("dimension", player.level().dimension().location().toString());
            tag.putString("structure", structureId);
        });

        graph.set(DataComponents.CUSTOM_DATA, data);

        if (!player.getInventory().add(graph)) {
            player.drop(graph, false);
        }
        player.level().playSound(
                null,
                player.blockPosition(),
                SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS,
                1.0F,
                1.0F
        );
        player.sendSystemMessage(Component.translatable(
                "message.world_singularity.structure_found",
                structureId,
                found.getX(),
                found.getZ()
        ));

        player.closeContainer();
    }

    private boolean consumeCosts(Player player, List<Cost> costs) {
        for (Cost cost : costs) {
            int found = 0;

            for (ItemStack stack : player.getInventory().items) {
                if (stack.is(cost.item())) {
                    found += stack.getCount();
                }
            }

            if (found < cost.count()) {
                return false;
            }
        }

        for (Cost cost : costs) {
            int remaining = cost.count();

            for (ItemStack stack : player.getInventory().items) {
                if (stack.is(cost.item())) {
                    int remove = Math.min(remaining, stack.getCount());
                    stack.shrink(remove);
                    remaining -= remove;

                    if (remaining <= 0) break;
                }
            }
        }

        player.getInventory().setChanged();
        return true;
    }
    private boolean checkScannerCooldown(Player player) {
        long gameTime = player.level().getGameTime();
        UUID uuid = player.getUUID();

        Long lastUse = SCANNER_COOLDOWNS.get(uuid);

        if (lastUse != null && gameTime - lastUse < SCANNER_COOLDOWN_TICKS) {
            return false;
        }

        SCANNER_COOLDOWNS.put(uuid, gameTime);
        return true;
    }
}