package com.coji.world_singularity.config;

import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.List;

public class ModConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue USE_DEFAULT_COST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> DEFAULT_COSTS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EXCEPTION_COSTS;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        USE_DEFAULT_COST = builder
                .comment("Use default cost when structure has no exception cost.")
                .define("useDefaultCost", true);

        DEFAULT_COSTS = builder
                .comment("Default cost list. Format: item_id*count")
                .defineListAllowEmpty(
                        "defaultCosts",
                        List.of("minecraft:ender_pearl*4"),
                        () -> "",
                        value -> value instanceof String
                );

        EXCEPTION_COSTS = builder
                .comment("Exception cost list. Format: structure_id=item_id*count,item_id*count")
                .defineListAllowEmpty(
                        "exceptionCosts",
                        List.of(
                                "world_singularity:singularity_anchor=minecraft:ender_pearl*1",
                                "minecraft:desert_pyramid=minecraft:sand*16,minecraft:ender_pearl*2",
                                "minecraft:jungle_temple=minecraft:vine*8"
                        ),
                        () -> "",
                        value -> value instanceof String
                );

        SPEC = builder.build();
    }
}