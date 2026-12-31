package ru.nicopo.nefilim.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import ru.nicopo.nefilim.NefilimMod;
import ru.nicopo.nefilim.item.NefilimSpawnerItem;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NefilimMod.MOD_ID);
    public static final DeferredHolder<Item, Item> NEFILIM_SPAWNER = ITEMS.register("nefilim_spawner", () -> new NefilimSpawnerItem(new Item.Properties().stacksTo(1)));
    private ModItems() {}
}
