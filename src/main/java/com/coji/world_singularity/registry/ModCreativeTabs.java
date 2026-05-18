package com.coji.world_singularity.registry;

import com.coji.world_singularity.WorldSingularity;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WorldSingularity.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WORLD_SINGULARITY_TAB =
            CREATIVE_MODE_TABS.register("world_singularity_tab", () -> CreativeModeTab.builder()
                    .title(Component.literal("World Singularity"))
                    .icon(() -> ModItems.SINGULARITY_GRAPH.get().getDefaultInstance())
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.SPATIAL_SHRINKER.get());
                        output.accept(ModItems.SPATIAL_ROPE.get());
                        output.accept(ModItems.PARACHUTE.get());
                        output.accept(ModItems.SINGULARITY_GRAPH.get());
                        output.accept(ModItems.SINGULARITY_SCANNER.get());
                        output.accept(ModItems.SINGULARITY_ANCHOR.get());
                    })
                    .build());
}