package ru.nicopo.nefilim.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import ru.nicopo.nefilim.NefilimMod;
import ru.nicopo.nefilim.registry.ModEntities;

@EventBusSubscriber(modid = NefilimMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {
    @SubscribeEvent public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.NEFILIM.get(), NefilimRenderer::new);
    }
}
