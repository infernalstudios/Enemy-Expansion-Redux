package org.infernalstudios.enemyexp.content.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import org.infernalstudios.enemyexp.content.entity.WaspThoraxProjectile;
import org.jetbrains.annotations.NotNull;

public class WaspThoraxItem extends Item {
    public WaspThoraxItem(Properties properties) {
        super(properties.stacksTo(16).rarity(Rarity.COMMON));
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack) {
        return 72000;
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (player.getAbilities().instabuild || !findAmmo(player).isEmpty()) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }

        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
        if (level.isClientSide || !(entity instanceof ServerPlayer player)) return;

        ItemStack ammo = findAmmo(player);
        if (!player.getAbilities().instabuild && ammo.isEmpty()) return;

        WaspThoraxProjectile projectile = WaspThoraxProjectile.shoot(level, player, level.getRandom());

        if (player.getAbilities().instabuild) {
            projectile.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
        } else {
            ammo.shrink(1);
            if (ammo.isEmpty()) {
                player.getInventory().removeItem(ammo);
            }
        }
    }

    private static ItemStack findAmmo(Player player) {
        ItemStack held = ProjectileWeaponItem.getHeldProjectile(player, WaspThoraxItem::isWaspThorax);
        if (!held.isEmpty()) return held;

        for (ItemStack stack : player.getInventory().items) {
            if (isWaspThorax(stack)) return stack;
        }

        for (ItemStack stack : player.getInventory().offhand) {
            if (isWaspThorax(stack)) return stack;
        }

        return ItemStack.EMPTY;
    }

    private static boolean isWaspThorax(ItemStack stack) {
        return stack.getItem() instanceof WaspThoraxItem;
    }
}
