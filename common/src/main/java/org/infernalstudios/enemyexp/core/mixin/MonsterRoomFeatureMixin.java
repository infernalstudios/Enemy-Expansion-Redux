package org.infernalstudios.enemyexp.core.mixin;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.levelgen.feature.MonsterRoomFeature;
import org.infernalstudios.enemyexp.core.platform.Services;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MonsterRoomFeature.class)
public abstract class MonsterRoomFeatureMixin {
    @Inject(method = "randomEntityId", at = @At("HEAD"), cancellable = true)
    private void enemyexp$randomEntityId(RandomSource random, CallbackInfoReturnable<EntityType<?>> cir) {
        cir.setReturnValue(Services.PLATFORM.getRandomDungeonMob(random));
    }
}
