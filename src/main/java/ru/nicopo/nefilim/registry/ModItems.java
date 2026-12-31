package ru.nicopo.nefilim.registry;

import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.nicopo.nefilim.NefilimMod;
import ru.nicopo.nefilim.item.NefilimSpawnerItem;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NefilimMod.MOD_ID);

    public static final DeferredItem<NefilimSpawnerItem> NEFILIM_SPAWNER =
            ITEMS.registerItem("nefilim_spawner", NefilimSpawnerItem::new, new Item.Properties().stacksTo(1));

    private ModItems() {}
}
