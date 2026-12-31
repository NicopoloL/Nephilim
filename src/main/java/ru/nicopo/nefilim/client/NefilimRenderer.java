package ru.nicopo.nefilim.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import ru.nicopo.nefilim.entity.NefilimEntity;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class NefilimRenderer extends GeoEntityRenderer<NefilimEntity> {
    public NefilimRenderer(EntityRendererProvider.Context context) {
        super(context, new NefilimModel());
        this.shadowRadius = 1.0f;
        this.scaleWidth = 1.87f;
        this.scaleHeight = 1.87f;
    }
}
