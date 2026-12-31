package ru.nicopo.nefilim.client;

import net.minecraft.resources.ResourceLocation;
import ru.nicopo.nefilim.NefilimMod;
import ru.nicopo.nefilim.entity.NefilimEntity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoRenderer;

public class NefilimModel extends GeoModel<NefilimEntity> {
    @Override
    public ResourceLocation getModelResource(NefilimEntity entity, GeoRenderer<NefilimEntity> renderer) {
        return ResourceLocation.fromNamespaceAndPath(NefilimMod.MOD_ID, "geo/nefilim.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(NefilimEntity entity, GeoRenderer<NefilimEntity> renderer) {
        return ResourceLocation.fromNamespaceAndPath(NefilimMod.MOD_ID, "textures/entity/nefilim.png");
    }

    @Override
    public ResourceLocation getAnimationResource(NefilimEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(NefilimMod.MOD_ID, "animations/nefilim.animation.json");
    }
}
