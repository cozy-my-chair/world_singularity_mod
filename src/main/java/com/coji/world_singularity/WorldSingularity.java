package com.coji.world_singularity;

import com.coji.world_singularity.event.ParachuteHandler;
import com.coji.world_singularity.registry.ModBlockEntities;
import com.coji.world_singularity.registry.ModBlocks;
import com.coji.world_singularity.registry.ModCreativeTabs;
import com.coji.world_singularity.registry.ModItems;
import com.coji.world_singularity.registry.ModMenus;
import com.coji.world_singularity.command.ModCommands;

import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import com.coji.world_singularity.client.ClientModEvents;
import net.neoforged.fml.config.ModConfig;
import com.coji.world_singularity.network.StructureListPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.coji.world_singularity.network.AnchorRenamePayload;

@Mod(WorldSingularity.MODID)
public class WorldSingularity {
    public static final String MODID = "world_singularity";
    
    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(WorldSingularity.MODID);

        registrar.playToClient(
                StructureListPayload.TYPE,
                StructureListPayload.CODEC,
                StructureListPayload::handle
        );
        registrar.playToServer(
                AnchorRenamePayload.TYPE,
                AnchorRenamePayload.CODEC,
                AnchorRenamePayload::handle
        );
    }

    public WorldSingularity(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(ClientModEvents::registerScreens);
        modEventBus.addListener(this::registerPayloads);
        ModMenus.MENUS.register(modEventBus);
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modEventBus);
        ModCreativeTabs.CREATIVE_MODE_TABS.register(modEventBus);
        modContainer.registerConfig(
        ModConfig.Type.COMMON,
        com.coji.world_singularity.config.ModConfig.SPEC
    );
        NeoForge.EVENT_BUS.addListener(this::registerCommands);
        NeoForge.EVENT_BUS.register(ParachuteHandler.class);
    }
    private void registerCommands(RegisterCommandsEvent event) {
        ModCommands.register(event.getDispatcher());
    }
}