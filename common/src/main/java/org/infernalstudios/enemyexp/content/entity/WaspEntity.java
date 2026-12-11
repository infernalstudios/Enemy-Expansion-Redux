package org.infernalstudios.enemyexp.content.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.infernalstudios.enemyexp.EEMod;
import org.infernalstudios.enemyexp.content.EEAnimations;
import org.infernalstudios.enemyexp.setup.EEMobEffects;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.EnumSet;
import java.util.List;

public class WaspEntity extends Monster implements GeoEntity {
    private static final EntityDataAccessor<String> TEXTURE = SynchedEntityData.defineId(WaspEntity.class, EntityDataSerializers.STRING);

    private static final int SWIFT_FLIGHT_MIN_DELAY = 15;
    private static final int SWIFT_FLIGHT_MAX_DELAY = 25;
    private static final int SWIFT_FLIGHT_MIN_DURATION = 40;
    private static final int SWIFT_FLIGHT_MAX_DURATION = 80;
    private static final double SWIFT_FLIGHT_RANGE = 16.0D;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public WaspEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 5;
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.setNoGravity(true);
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.FLYING_SPEED, 0.3D);
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return new FlyingPathNavigation(this, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(TEXTURE, "wasp");
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        this.goalSelector.addGoal(1, new WaspAttackGoal(this));
        this.goalSelector.addGoal(2, new RandomStrollGoal(this, 0.8D, 20) {
            @Override
            protected @NotNull Vec3 getPosition() {
                RandomSource random = WaspEntity.this.getRandom();
                return new Vec3(
                        WaspEntity.this.getX() + (random.nextFloat() * 2.0F - 1.0F) * 16.0D,
                        WaspEntity.this.getY() + (random.nextFloat() * 2.0F - 1.0F) * 16.0D,
                        WaspEntity.this.getZ() + (random.nextFloat() * 2.0F - 1.0F) * 16.0D
                );
            }
        });
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, false) {
            @Override
            protected double getAttackReachSqr(@NotNull LivingEntity target) {
                return WaspEntity.this.getBbWidth() * WaspEntity.this.getBbWidth() + target.getBbWidth();
            }
        });
        this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

        this.targetSelector.addGoal(5, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(6, new NearestAttackableTargetGoal<>(this, Player.class, false, false) {
            @Override
            public boolean canUse() {
                return !WaspEntity.this.level().isDay() && super.canUse();
            }
        });
        this.targetSelector.addGoal(7, new NearestAttackableTargetGoal<>(this, Villager.class, false, false) {
            @Override
            public boolean canUse() {
                return !WaspEntity.this.level().isDay() && super.canUse();
            }
        });
    }

    @Override
    public @NotNull MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    protected @NotNull SoundEvent getAmbientSound() {
        return SoundEvents.BEE_LOOP;
    }

    @Override
    protected @NotNull SoundEvent getHurtSound(@NotNull DamageSource source) {
        return SoundEvents.BEE_HURT;
    }

    @Override
    protected @NotNull SoundEvent getDeathSound() {
        return SoundEvents.BEE_DEATH;
    }

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier, @NotNull DamageSource source) {
        return false;
    }

    @Override
    protected void checkFallDamage(double y, boolean onGround, @NotNull BlockState state, @NotNull BlockPos pos) {
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        super.setTarget(target);
        if (target != null) {
            this.setTexture("wasp_hostile");
        }
    }

    @Override
    public boolean hurt(@NotNull DamageSource source, float amount) {
        if (!this.level().isClientSide) {
            this.onWaspHurt();
        }

        return super.hurt(source, amount);
    }

    private void onWaspHurt() {
        this.removeEffect(EEMobEffects.SWIFT_FLIGHT.get());
        this.setDeltaMovement(Mth.nextDouble(this.random, -1.5D, 1.5D), 0.0D, Mth.nextDouble(this.random, -1.5D, 1.5D));

        if (this.isOnFire()) return;

        List<WaspEntity> wasps = this.level().getEntitiesOfClass(WaspEntity.class, this.getBoundingBox().inflate(SWIFT_FLIGHT_RANGE));

        for (WaspEntity wasp : wasps) {
            wasp.removeEffect(EEMobEffects.SWIFT_FLIGHT.get());
            wasp.setDeltaMovement(Mth.nextDouble(this.random, -1.5D, 1.5D), 0.0D, Mth.nextDouble(this.random, -1.5D, 1.5D));

            int delay = Mth.nextInt(this.random, SWIFT_FLIGHT_MIN_DELAY, SWIFT_FLIGHT_MAX_DELAY);
            EEMod.scheduleTask((ServerLevel) this.level(), delay, () -> {
                if (wasp.isDeadOrDying()) return;

                int duration = Mth.nextInt(this.random, SWIFT_FLIGHT_MIN_DURATION, SWIFT_FLIGHT_MAX_DURATION);
                int amplifier = Mth.nextInt(this.random, 0, 2);
                wasp.addEffect(new MobEffectInstance(EEMobEffects.SWIFT_FLIGHT.get(), duration, amplifier, false, false));
                wasp.setTexture("wasp_hostile");
            });
        }
    }

    public String getTexture() {
        return this.entityData.get(TEXTURE);
    }

    public void setTexture(String texture) {
        this.entityData.set(TEXTURE, texture);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putString("Texture", this.getTexture());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Texture")) {
            this.setTexture(compound.getString("Texture"));
        }
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "movement", 4, this::movementPredicate));
    }

    private PlayState movementPredicate(AnimationState<WaspEntity> event) {
        if (this.hasEffect(EEMobEffects.SWIFT_FLIGHT.get())) {
            return event.setAndContinue(EEAnimations.WASP_SPRINT);
        }

        if (!this.onGround()) {
            return event.setAndContinue(EEAnimations.WASP_FLYING);
        }

        return event.setAndContinue(EEAnimations.WASP_IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    private static class WaspAttackGoal extends Goal {
        private final WaspEntity wasp;

        private WaspAttackGoal(WaspEntity wasp) {
            this.wasp = wasp;
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            return this.wasp.getTarget() != null && !this.wasp.getMoveControl().hasWanted();
        }

        @Override
        public boolean canContinueToUse() {
            return this.wasp.getMoveControl().hasWanted() && this.wasp.getTarget() != null && this.wasp.getTarget().isAlive();
        }

        @Override
        public void start() {
            LivingEntity target = this.wasp.getTarget();
            if (target != null) {
                Vec3 eye = target.getEyePosition(1.0F);
                this.wasp.getMoveControl().setWantedPosition(eye.x, eye.y, eye.z, 1.0D);
            }
        }

        @Override
        public void tick() {
            LivingEntity target = this.wasp.getTarget();
            if (target == null) return;

            if (this.wasp.getBoundingBox().intersects(target.getBoundingBox())) {
                this.wasp.doHurtTarget(target);
                return;
            }

            if (this.wasp.distanceToSqr(target) < 16.0D) {
                Vec3 eye = target.getEyePosition(1.0F);
                this.wasp.getMoveControl().setWantedPosition(eye.x, eye.y, eye.z, 1.0D);
            }
        }
    }
}