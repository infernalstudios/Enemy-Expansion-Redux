package org.infernalstudios.enemyexp.content.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import org.infernalstudios.enemyexp.content.EEAnimations;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;
import java.util.UUID;

public class DroneEntity extends Monster implements GeoEntity, OwnableEntity {
    private static final int SPAWN_ANIMATION_TICKS = 15;

    private static final EntityDataAccessor<Boolean> SPAWNING = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> OWNER_UUID = SynchedEntityData.defineId(DroneEntity.class, EntityDataSerializers.OPTIONAL_UUID);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public DroneEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
        this.xpReward = 0;
    }

    public static AttributeSupplier.@NotNull Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.MAX_HEALTH, 16.0D)
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D)
                .add(Attributes.ATTACK_KNOCKBACK, 1.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(SPAWNING, false);
        this.entityData.define(OWNER_UUID, Optional.empty());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2D, false) {
            @Override
            protected double getAttackReachSqr(@NotNull LivingEntity target) {
                return DroneEntity.this.getBbWidth() * DroneEntity.this.getBbWidth() + target.getBbWidth();
            }
        });
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(3, new DroneFollowOwnerGoal(this, 1.0D, 10.0F, 2.0F));

        this.targetSelector.addGoal(1, new DroneHurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new DroneOwnerHurtByTargetGoal(this));
        this.targetSelector.addGoal(3, new DroneOwnerHurtTargetGoal(this));
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, Monster.class, false, false));
    }

    @Override
    public @NotNull MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    @Override
    public float maxUpStep() {
        return 0.6F;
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
    public @Nullable UUID getOwnerUUID() {
        return this.entityData.get(OWNER_UUID).orElse(null);
    }

    public void setOwnerUUID(@Nullable UUID uuid) {
        this.entityData.set(OWNER_UUID, Optional.ofNullable(uuid));
    }

    public boolean isOwned() {
        return this.getOwnerUUID() != null;
    }

    public boolean isOwner(@Nullable Entity entity) {
        if (entity == null) return false;
        UUID owner = this.getOwnerUUID();
        return owner != null && owner.equals(entity.getUUID());
    }

    private boolean isAlliedWithOwner(LivingEntity target) {
        UUID owner = this.getOwnerUUID();
        if (owner == null) return false;
        if (target instanceof OwnableEntity ownable && owner.equals(ownable.getOwnerUUID())) return true;
        LivingEntity ownerEntity = this.getOwner();
        return ownerEntity != null && target.isAlliedTo(ownerEntity);
    }

    private boolean wantsToAttack(@Nullable LivingEntity target, @Nullable LivingEntity owner) {
        if (target == null || target == this || owner == null) return false;
        if (this.isOwner(target)) return false;
        if (target instanceof OwnableEntity ownable && owner.getUUID().equals(ownable.getOwnerUUID())) return false;
        return !target.isAlliedTo(owner);
    }

    @Override
    public boolean canAttack(@NotNull LivingEntity target) {
        if (this.isOwner(target) || this.isAlliedWithOwner(target)) return false;
        return super.canAttack(target);
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && (this.isOwner(target) || this.isAlliedWithOwner(target))) {
            target = null;
        }
        super.setTarget(target);
    }

    @Override
    public boolean requiresCustomPersistence() {
        return this.isOwned() || super.requiresCustomPersistence();
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        if (this.getOwnerUUID() != null) {
            compound.putUUID("Owner", this.getOwnerUUID());
        }
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.hasUUID("Owner")) {
            this.setOwnerUUID(compound.getUUID("Owner"));
        }
    }

    public boolean isSpawning() {
        return this.entityData.get(SPAWNING);
    }

    private void setSpawning(boolean spawning) {
        this.entityData.set(SPAWNING, spawning);
    }

    @Override
    public @Nullable SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType reason, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, spawnData, dataTag);

        if (!this.level().isClientSide) {
            // Helping the spawn animation :)
            this.setSpawning(true);
            this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 2, 0, false, false));

            BlockPos pos = this.blockPosition();
            this.level().levelEvent(2001, pos, Block.getId(this.level().getBlockState(pos.below(2))));
            this.level().playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.NEUTRAL, 1.0F, 1.0F);
        }

        return result;
    }

    @Override
    public void tick() {
        super.tick();

        if (!this.level().isClientSide && this.isSpawning() && this.tickCount >= SPAWN_ANIMATION_TICKS) {
            this.setSpawning(false);
        }
    }

    @Override
    public boolean doHurtTarget(@NotNull Entity entity) {
        boolean hurt = super.doHurtTarget(entity);
        this.triggerAnim("attack", "attack");
        return hurt;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "movement", 0, this::movementPredicate));
        data.add(new AnimationController<>(this, "attack", 0, state -> PlayState.STOP)
                .triggerableAnim("attack", EEAnimations.DRONE_ATTACK));
    }

    private PlayState movementPredicate(AnimationState<DroneEntity> event) {
        if (this.isSpawning()) {
            return event.setAndContinue(EEAnimations.DRONE_SPAWN);
        }
        return event.setAndContinue(EEAnimations.IDLE);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    static class DroneHurtByTargetGoal extends HurtByTargetGoal {
        public DroneHurtByTargetGoal(DroneEntity drone) {
            super(drone);
            this.setAlertOthers();
        }

        @Override
        public boolean canUse() {
            LivingEntity attacker = this.mob.getLastHurtByMob();
            if (attacker != null && ((DroneEntity) this.mob).isOwner(attacker)) {
                return false;
            }
            return super.canUse();
        }
    }

    static class DroneOwnerHurtByTargetGoal extends Goal {
        private final DroneEntity drone;

        public DroneOwnerHurtByTargetGoal(DroneEntity drone) {
            this.drone = drone;
        }

        @Override
        public boolean canUse() {
            if (!this.drone.isOwned()) return false;
            LivingEntity owner = this.drone.getOwner();
            if (owner == null) return false;
            LivingEntity attacker = owner.getLastHurtByMob();
            return this.drone.wantsToAttack(attacker, owner);
        }

        @Override
        public void start() {
            LivingEntity owner = this.drone.getOwner();
            if (owner != null) {
                this.drone.setTarget(owner.getLastHurtByMob());
            }
            super.start();
        }
    }

    static class DroneOwnerHurtTargetGoal extends Goal {
        private final DroneEntity drone;

        public DroneOwnerHurtTargetGoal(DroneEntity drone) {
            this.drone = drone;
        }

        @Override
        public boolean canUse() {
            if (!this.drone.isOwned()) return false;
            LivingEntity owner = this.drone.getOwner();
            if (owner == null) return false;
            LivingEntity hurtMob = owner.getLastHurtMob();
            return this.drone.wantsToAttack(hurtMob, owner);
        }

        @Override
        public void start() {
            LivingEntity owner = this.drone.getOwner();
            if (owner != null) {
                this.drone.setTarget(owner.getLastHurtMob());
            }
            super.start();
        }
    }

    static class DroneFollowOwnerGoal extends Goal {
        private final DroneEntity drone;
        private final double speedModifier;
        private final float startDistance;
        private final float stopDistance;
        private int timeToRecalcPath;

        public DroneFollowOwnerGoal(DroneEntity drone, double speedModifier, float startDistance, float stopDistance) {
            this.drone = drone;
            this.speedModifier = speedModifier;
            this.startDistance = startDistance;
            this.stopDistance = stopDistance;
        }

        @Override
        public boolean canUse() {
            if (!this.drone.isOwned()) return false;
            LivingEntity owner = this.drone.getOwner();
            if (owner == null || owner.isSpectator()) return false;
            return this.drone.distanceToSqr(owner) >= (double) (this.startDistance * this.startDistance);
        }

        @Override
        public boolean canContinueToUse() {
            LivingEntity owner = this.drone.getOwner();
            if (owner == null) return false;
            return this.drone.distanceToSqr(owner) > (double) (this.stopDistance * this.stopDistance);
        }

        @Override
        public void start() {
            this.timeToRecalcPath = 0;
        }

        @Override
        public void stop() {
            this.drone.getNavigation().stop();
        }

        @Override
        public void tick() {
            LivingEntity owner = this.drone.getOwner();
            if (owner == null) return;

            this.drone.getLookControl().setLookAt(owner, 10.0F, this.drone.getMaxHeadXRot());

            if (--this.timeToRecalcPath <= 0) {
                this.timeToRecalcPath = this.adjustedTickDelay(10);
                if (this.drone.distanceToSqr(owner) >= 144.0D) {
                    this.teleportToOwner(owner);
                } else {
                    this.drone.getNavigation().moveTo(owner, this.speedModifier);
                }
            }
        }

        private void teleportToOwner(LivingEntity owner) {
            BlockPos ownerPos = owner.blockPosition();
            for (int i = 0; i < 10; ++i) {
                int dx = this.randomIntInclusive(-3, 3);
                int dy = this.randomIntInclusive(-1, 1);
                int dz = this.randomIntInclusive(-3, 3);
                if (this.teleportTo(ownerPos.getX() + dx, ownerPos.getY() + dy, ownerPos.getZ() + dz)) {
                    return;
                }
            }
        }

        private boolean teleportTo(int x, int y, int z) {
            if (Math.abs((double) x - this.drone.getX()) < 2.0D && Math.abs((double) z - this.drone.getZ()) < 2.0D) {
                return false;
            }
            if (!this.drone.level().hasChunkAt(new BlockPos(x, y, z))) {
                return false;
            }
            this.drone.teleportTo(x + 0.5D, y, z + 0.5D);
            this.drone.getNavigation().stop();
            return true;
        }

        private int randomIntInclusive(int min, int max) {
            return this.drone.getRandom().nextInt(max - min + 1) + min;
        }
    }
}