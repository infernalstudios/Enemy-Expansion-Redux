package org.infernalstudios.enemyexp.client.entity.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.infernalstudios.enemyexp.EEMod;
import org.infernalstudios.enemyexp.client.entity.model.ScorpionModel;
import org.infernalstudios.enemyexp.content.entity.ScorpionEntity;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class ScorpionRenderer extends GeoEntityRenderer<ScorpionEntity> {
    public ScorpionRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ScorpionModel());
        this.shadowRadius = 0.5F;
        this.addRenderLayer(new ScorpionGlowLayer(this));
    }

    @Override
    public RenderType getRenderType(ScorpionEntity animatable, ResourceLocation texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityCutoutNoCull(texture);
    }

    private static class ScorpionGlowLayer extends GeoRenderLayer<ScorpionEntity> {
        private static final ResourceLocation GLOW_TEXTURE = EEMod.location("textures/entity/scorpion_glow.png");

        private ScorpionGlowLayer(GeoRenderer<ScorpionEntity> renderer) {
            super(renderer);
        }

        @Override
        public void render(PoseStack poseStack, ScorpionEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
            RenderType glowRenderType = RenderType.entityTranslucentEmissive(GLOW_TEXTURE);
            animatable.setForceGlowRender(true);
            try {
                getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, glowRenderType,
                        bufferSource.getBuffer(glowRenderType), partialTick, 15728640, OverlayTexture.NO_OVERLAY,
                        1.0F, 1.0F, 1.0F, 1.0F);
            } finally {
                animatable.setForceGlowRender(false);
            }
        }
    }
}
