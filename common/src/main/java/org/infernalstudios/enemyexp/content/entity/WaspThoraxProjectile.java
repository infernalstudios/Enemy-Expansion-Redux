package org.infernalstudios.enemyexp.content.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.infernalstudios.enemyexp.setup.EEntities;
import org.infernalstudios.enemyexp.setup.EEItems;
import org.jetbrains.annotations.NotNull;

public class WaspThoraxProjectile extends AbstractArrow implements ItemSupplier {
    private boolean hatched;

    public WaspThoraxProjectile(EntityType<? extends WaspThoraxProjectile> entityType, Level level) {
        super(entityType, level);
    }

    public WaspThoraxProjectile(EntityType<? extends WaspThoraxProjectile> entityType, double x, double y, double z, Level level) {
        super(entityType, x, y, z, level);
    }

    public WaspThoraxProjectile(EntityType<? extends WaspThoraxProjectile> entityType, LivingEntity owner, Level level) {
        super(entityType, owner, level);
    }

    @Override
    public @NotNull ItemStack getItem() {
        return new ItemStack(EEItems.WASP_THORAX.get());
    }

    @Override
    protected @NotNull ItemStack getPickupItem() {
        return new ItemStack(EEItems.WASP_THORAX.get());
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        super.onHitEntity(result);
        this.hatchDrone(result.getEntity().blockPosition());
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        super.onHitBlock(result);
        this.hatchDrone(result.getBlockPos().relative(result.getDirection()));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.inGround) {
            this.hatchDrone(this.blockPosition());
            this.discard();
        }
    }

    private void hatchDrone(BlockPos pos) {
        if (this.level().isClientSide || this.hatched) return;
        this.hatched = true;

        if (this.level() instanceof ServerLevel serverLevel) {
            Entity spawned = EEntities.DRONE.get().spawn(serverLevel, pos, MobSpawnType.TRIGGERED);
            if (spawned instanceof DroneEntity drone && this.getOwner() instanceof Player player) {
                drone.setOwnerUUID(player.getUUID());
            }
        }

        this.discard();
    }

    public static WaspThoraxProjectile shoot(Level level, LivingEntity shooter, RandomSource random) {
        return shoot(level, shooter, random, 1.0F, 2.0D, 0);
    }

    public static WaspThoraxProjectile shoot(Level level, LivingEntity shooter, RandomSource random, float power, double damage, int knockback) {
        WaspThoraxProjectile projectile = new WaspThoraxProjectile(EEntities.WASP_THORAX_PROJECTILE.get(), shooter, level);
        Vec3 look = shooter.getLookAngle();

        projectile.shoot(look.x, look.y, look.z, power * 2.0F, 0.0F);
        projectile.setSilent(true);
        projectile.setCritArrow(true);
        projectile.setBaseDamage(damage);
        projectile.setKnockback(knockback);
        level.addFreshEntity(projectile);

        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), SoundEvents.EGG_THROW, SoundSource.PLAYERS,
                1.0F, 1.0F / (random.nextFloat() * 0.5F + 1.0F) + power / 2.0F);

        return projectile;
    }
}
