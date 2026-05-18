package com.coji.world_singularity.registry;

import com.coji.world_singularity.WorldSingularity;
import com.coji.world_singularity.item.SingularityGraphItem;
import com.coji.world_singularity.item.SpatialRopeItem;
import com.coji.world_singularity.item.ParachuteItem;
import com.coji.world_singularity.item.SpatialShrinkerBlockItem;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;


public class ModItems {
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(WorldSingularity.MODID);

    public static final DeferredItem<Item> SPATIAL_ROPE =
            ITEMS.register("spatial_rope", () -> new SpatialRopeItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> PARACHUTE =
            ITEMS.register("parachute",
                () -> new ParachuteItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> SINGULARITY_GRAPH =
            ITEMS.register("singularity_graph",
                () -> new SingularityGraphItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<BlockItem> SINGULARITY_SCANNER =
            ITEMS.registerSimpleBlockItem("singularity_scanner", ModBlocks.SINGULARITY_SCANNER);

    public static final DeferredItem<BlockItem> SINGULARITY_ANCHOR =
            ITEMS.registerSimpleBlockItem("singularity_anchor", ModBlocks.SINGULARITY_ANCHOR);

    public static final DeferredItem<BlockItem> SPATIAL_SHRINKER =
            ITEMS.register("spatial_shrinker",
                    () -> new SpatialShrinkerBlockItem(
                            ModBlocks.SPATIAL_SHRINKER.get(),
                            new Item.Properties()
                    ));

        }