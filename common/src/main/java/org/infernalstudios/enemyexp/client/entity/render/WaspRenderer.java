package org.infernalstudios.enemyexp.client.entity.render;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.infernalstudios.enemyexp.client.entity.model.WaspModel;
import org.infernalstudios.enemyexp.content.entity.WaspEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class WaspRenderer extends GeoEntityRenderer<WaspEntity> {
    public WaspRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new WaspModel());
        this.shadowRadius = 0.5F;
    }

    @Override
    public RenderType getRenderType(WaspEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
