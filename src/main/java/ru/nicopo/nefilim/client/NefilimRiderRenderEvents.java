package ru.nicopo.nefilim.client;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import ru.nicopo.nefilim.NefilimMod;
import ru.nicopo.nefilim.entity.NefilimEntity;

@EventBusSubscriber(modid = NefilimMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class NefilimRiderRenderEvents {
    private static final Map<UUID, Integer> MOUNT_START_TICKS = new HashMap<>();

    private NefilimRiderRenderEvents() {}

    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (Minecraft.getInstance().level == null) {
            return;
        }

        Entity renderedEntity = Minecraft.getInstance().level.getEntity(event.getRenderState().id);
        if (!(renderedEntity instanceof Player player)) {
            return;
        }

        if (!(player.getVehicle() instanceof NefilimEntity)) {
            MOUNT_START_TICKS.remove(player.getUUID());
            return;
        }

        int startTick = MOUNT_START_TICKS.computeIfAbsent(
                player.getUUID(), ignored -> player.tickCount
        );
        float progress = Mth.clamp(
                (player.tickCount - startTick + event.getPartialTick()) / 10.0F,
                0.0F,
                1.0F
        );

        if (progress >= 1.0F) {
            event.setCanceled(true);
            return;
        }

        event.getPoseStack().translate(0.0D, -1.65D * progress, 0.0D);
        float scale = 1.0F - progress;
        event.getPoseStack().scale(scale, scale, scale);
    }
}
