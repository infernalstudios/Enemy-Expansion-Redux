package org.infernalstudios.enemyexp.content.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class SwiftFlightEffect extends MobEffect {
    private static final double SEARCH_RANGE = 16.0D;
    private static final double VERTICAL_ADJUSTMENT = 0.2D;

    public SwiftFlightEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xCCFFFF);
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyEffectTick(@NotNull LivingEntity entity, int amplifier) {
        if (entity.level().isClientSide) return;

        double speed = (amplifier + 1) / 5.0D;
        double yaw = Math.toRadians(-entity.getYRot());
        double x = Math.sin(yaw) * speed;
        double z = Math.cos(yaw) * speed;
        double y = 0.0D;

        List<LivingEntity> nearby = entity.level().getEntitiesOfClass(
                LivingEntity.class,
                entity.getBoundingBox().inflate(SEARCH_RANGE),
                other -> other != entity
        );

        LivingEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;

        for (LivingEntity other : nearby) {
            double distance = entity.distanceToSqr(other);
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = other;
            }
        }

        if (nearest != null) {
            if (entity.getY() > nearest.getY()) {
                y = -VERTICAL_ADJUSTMENT;
            } else if (entity.getY() < nearest.getY()) {
                y = VERTICAL_ADJUSTMENT;
            }
        }

        entity.setDeltaMovement(x, y, z);
        entity.hasImpulse = true;
    }
}
