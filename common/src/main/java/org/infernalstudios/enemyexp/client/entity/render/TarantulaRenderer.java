package org.infernalstudios.enemyexp.client.entity.render;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.infernalstudios.enemyexp.client.entity.model.TarantulaModel;
import org.infernalstudios.enemyexp.content.entity.TarantulaEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class TarantulaRenderer extends GeoEntityRenderer<TarantulaEntity> {
    public TarantulaRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new TarantulaModel());
        this.shadowRadius = 0.5F;
    }

    @Override
    public RenderType getRenderType(TarantulaEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }
}
