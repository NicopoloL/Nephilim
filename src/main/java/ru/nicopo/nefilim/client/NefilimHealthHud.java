package ru.nicopo.nefilim.client;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import ru.nicopo.nefilim.NefilimMod;
import ru.nicopo.nefilim.entity.NefilimEntity;

@EventBusSubscriber(modid = NefilimMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class NefilimHealthHud {
    private NefilimHealthHud() {}

    @SubscribeEvent
    public static void hideVanillaVehicleHealth(RenderGuiLayerEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player != null && player.getVehicle() instanceof NefilimEntity
                && event.getName().equals(VanillaGuiLayers.VEHICLE_HEALTH)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void renderHealth(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.options.hideGui
                || !(player.getVehicle() instanceof NefilimEntity nefilim)) {
            return;
        }

        var graphics = event.getGuiGraphics();
        int screenWidth = minecraft.getWindow().getGuiScaledWidth();
        int screenHeight = minecraft.getWindow().getGuiScaledHeight();
        int startX = screenWidth / 2 - 91;
        int firstRowY = screenHeight - 42;
        int secondRowY = screenHeight - 52;

        float health = nefilim.getHealth();
        float maxHealth = nefilim.getMaxHealth();

        // 20 hearts, arranged in two rows like the player's health display.
        for (int i = 0; i < 20; i++) {
            int row = i / 10;
            int column = i % 10;
            int x = startX + column * 9;
            int y = row == 0 ? firstRowY : secondRowY;
            boolean filled = health >= (i + 1) * (maxHealth / 20.0F);
            String heart = filled ? "♥" : "♡";
            int color = filled ? 0xFFFF4545 : 0xFF777777;
            graphics.drawString(minecraft.font, Component.literal(heart), x, y, color, false);
        }
    }
}
