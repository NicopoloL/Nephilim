package ru.nicopo.nefilim.entity;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import ru.nicopo.nefilim.NefilimMod;

@EventBusSubscriber(modid = NefilimMod.MOD_ID, bus = EventBusSubscriber.Bus.GAME)
public final class NefilimRiderEvents {
    private NefilimRiderEvents() {}

    @SubscribeEvent
    public static void onRiderAttack(AttackEntityEvent event) {
        if (!(event.getEntity().getVehicle() instanceof NefilimEntity nefilim)) {
            return;
        }

        // Prevent the rider's own attack; the mount performs the attack instead.
        event.setCanceled(true);
        if (!event.getEntity().level().isClientSide) {
            nefilim.riderAttack(event.getTarget());
        }
    }
}
