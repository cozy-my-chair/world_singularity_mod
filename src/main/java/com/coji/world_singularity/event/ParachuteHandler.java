package com.coji.world_singularity.event;

import com.coji.world_singularity.registry.ModItems;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public class ParachuteHandler {

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();

        if (player.level().isClientSide) return;

        boolean holding =
                player.getMainHandItem().is(ModItems.PARACHUTE.get()) ||
                player.getOffhandItem().is(ModItems.PARACHUTE.get());

        if (holding && !player.isShiftKeyDown()) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.SLOW_FALLING,
                    2,
                    0,
                    true,
                    false,
                    false
            ));
        }
    }
}