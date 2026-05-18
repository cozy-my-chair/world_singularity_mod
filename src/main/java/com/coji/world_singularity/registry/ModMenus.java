package com.coji.world_singularity.registry;

import com.coji.world_singularity.WorldSingularity;
import com.coji.world_singularity.menu.SingularityScannerMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, WorldSingularity.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<SingularityScannerMenu>> SINGULARITY_SCANNER =
            MENUS.register("singularity_scanner",
                    () -> IMenuTypeExtension.create(SingularityScannerMenu::new));
}