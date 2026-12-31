package ru.nicopo.nefilim;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import ru.nicopo.nefilim.registry.ModEntities;
import ru.nicopo.nefilim.registry.ModItems;
import ru.nicopo.nefilim.registry.ModTabs;
import ru.nicopo.nefilim.entity.NefilimEntity;

@Mod(NefilimMod.MOD_ID)
public class NefilimMod {
    public static final String MOD_ID = "nefilim";

    public NefilimMod(IEventBus modBus) {
        ModEntities.ENTITY_TYPES.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModTabs.TABS.register(modBus);
        modBus.addListener(this::registerAttributes);
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ModEntities.NEFILIM.get(), NefilimEntity.createAttributes().build());
    }
}
