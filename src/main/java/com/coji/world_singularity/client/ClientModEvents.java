package com.coji.world_singularity.client;

import com.coji.world_singularity.registry.ModMenus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class ClientModEvents {

    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.SINGULARITY_SCANNER.get(), SingularityScannerScreen::new);
    }
}