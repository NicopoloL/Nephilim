package ru.nicopo.nefilim.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import ru.nicopo.nefilim.NefilimMod;

public final class ModTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, NefilimMod.MOD_ID);
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> NEFILIM = TABS.register("nefilim", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.nefilim")).icon(() -> ModItems.NEFILIM_SPAWNER.get().getDefaultInstance()).displayItems((params, output) -> output.accept(ModItems.NEFILIM_SPAWNER.get())).build());
    private ModTabs() {}
}
