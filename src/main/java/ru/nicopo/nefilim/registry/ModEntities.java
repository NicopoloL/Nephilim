package ru.nicopo.nefilim.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.nicopo.nefilim.NefilimMod;
import ru.nicopo.nefilim.entity.NefilimEntity;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, NefilimMod.MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<NefilimEntity>> NEFILIM =
            ENTITY_TYPES.register("nefilim", () -> EntityType.Builder
                    .of(NefilimEntity::new, MobCategory.MISC)
                    .sized(1.15f, 4.0f)
                    .passengerAttachments(3.35f)
                    .clientTrackingRange(12)
                    .build(ResourceKey.create(
                            Registries.ENTITY_TYPE,
                            ResourceLocation.fromNamespaceAndPath(NefilimMod.MOD_ID, "nefilim")
                    )));

    private ModEntities() {}
}
