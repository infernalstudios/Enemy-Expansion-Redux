package org.infernalstudios.enemyexp.setup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import org.infernalstudios.enemyexp.EEMod;
import org.infernalstudios.enemyexp.content.entity.*;
import org.infernalstudios.enemyexp.core.DeferredObject;
import org.infernalstudios.enemyexp.core.RegisterFunction;
import org.infernalstudios.enemyexp.core.mixin.SpawnPlacementsAccessor;
import org.infernalstudios.enemyexp.core.platform.Services;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;

public final class EEntities {
    static Map<String, DeferredObject<EntityType<? extends Entity>>> entityTypes = new HashMap<>();
    static Map<String, DeferredObject<EntityType<? extends Entity>>> projectileTypes = new HashMap<>();

    public static final DeferredObject<EntityType<SprinterEntity>> SPRINTER = entity(SprinterEntity::new, "sprinter", MobCategory.MONSTER, 0.6F, 2.4F);
    public static final DeferredObject<EntityType<HaulEntity>> HAUL = entity(HaulEntity::new, "haul", MobCategory.MONSTER, 0.6F, 2.3F);
    public static final DeferredObject<EntityType<SluggerEntity>> SLUGGER = entity(SluggerEntity::new, "slugger", MobCategory.MONSTER, 0.8F, 2.5F);
    public static final DeferredObject<EntityType<FrigidEntity>> FRIGID = entity(FrigidEntity::new, "frigid", MobCategory.MONSTER, 0.6F, 1F);
    public static final DeferredObject<EntityType<MeatureEntity>> MEATURE = entity(MeatureEntity::new, "meature", MobCategory.MONSTER, 0.6F, 0.6F);
    public static final DeferredObject<EntityType<VampireEntity>> VAMPIRE = entity(VampireEntity::new, "vampire", MobCategory.MONSTER, 1.0F, 2.3F);
    public static final DeferredObject<EntityType<BiterEntity>> BITER = entity(BiterEntity::new, "biter", MobCategory.MONSTER, 0.4F, 0.8F);
    public static final DeferredObject<EntityType<EquestrianEntity>> EQUESTRIAN = entity(EquestrianEntity::new, "equestrian", MobCategory.MONSTER, 1.4F, 2.5F);
    public static final DeferredObject<EntityType<GoblinThiefEntity>> GOBLIN_THIEF = entity(GoblinThiefEntity::new, "goblin_thief", MobCategory.MONSTER, 0.6F, 1.4F);
    public static final DeferredObject<EntityType<StarvedEntity>> STARVED = entity(StarvedEntity::new, "starved", MobCategory.MONSTER, 2.2F, 0.95F);
    public static final DeferredObject<EntityType<DirewolfEntity>> DIREWOLF = entity(DirewolfEntity::new, "direwolf", MobCategory.MONSTER, 0.95F, 0.8F);
    public static final DeferredObject<EntityType<TarantulaEntity>> TARANTULA = entity(TarantulaEntity::new, "tarantula", MobCategory.MONSTER, 1.5F, 1.1F);
    public static final DeferredObject<EntityType<WaspEntity>> WASP = entity(WaspEntity::new, "wasp", MobCategory.MONSTER, 0.45F, 1.6F);
    public static final DeferredObject<EntityType<DroneEntity>> DRONE = entity(DroneEntity::new, "drone", MobCategory.CREATURE, 0.45F, 1.6F);
    public static final DeferredObject<EntityType<ScorpionEntity>> SCORPION = entity(ScorpionEntity::new, "scorpion", MobCategory.MONSTER, 1.5F, 1.1F);
    public static final DeferredObject<EntityType<WaspThoraxProjectile>> WASP_THORAX_PROJECTILE = projectile("wasp_thorax_projectile", EntityType.Builder.<WaspThoraxProjectile>of(WaspThoraxProjectile::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(64).updateInterval(1));

    private EEntities() {
    }

    // Registers
    public static void register(RegisterFunction<EntityType<?>> function) {
        entityTypes.forEach(((id, entityType) -> function.register(BuiltInRegistries.ENTITY_TYPE, EEMod.location(id), entityType.get())));
        projectileTypes.forEach(((id, entityType) -> function.register(BuiltInRegistries.ENTITY_TYPE, EEMod.location(id), entityType.get())));
        EEntities.registerSpawns();
    }

    public static void registerSpawns() {
        registerMobSpawn(EEntities.SPRINTER.get());
        registerMobSpawn(EEntities.HAUL.get());
        registerMobSpawn(EEntities.SLUGGER.get());
        registerMobSpawn(EEntities.FRIGID.get());
        registerMobSpawn(EEntities.MEATURE.get());
        registerMobSpawn(EEntities.VAMPIRE.get());
        registerMobSpawn(EEntities.BITER.get());
        registerMobSpawn(EEntities.EQUESTRIAN.get());
        registerMobSpawn(EEntities.GOBLIN_THIEF.get());
        registerMobSpawn(EEntities.STARVED.get(), EEntities::checkSurfaceHostileRules);
        registerMobSpawn(EEntities.DIREWOLF.get(), EEntities::checkSurfaceHostileRules);
        registerMobSpawn(EEntities.TARANTULA.get());
        registerMobSpawn(EEntities.WASP.get(), EEntities::checkSurfaceHostileRules);
        registerMobSpawn(EEntities.SCORPION.get(), EEntities::checkSurfaceHostileRules);

        Services.PLATFORM.addDungeonMob(EEntities.WASP.get(), 180);
    }

    public static void registerMobSpawn(EntityType<?> type) {
        SpawnPlacementsAccessor.callRegister(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, EEntities::checkHostileRules);
    }

    public static void registerMobSpawn(EntityType<?> type, SpawnPlacements.SpawnPredicate<?> predicate) {
        SpawnPlacementsAccessor.callRegister(type, SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, predicate);
    }


    /**
     * Surface mob spawn rules that require direct sky access instead of darkness,
     * used by the starved and the direwolf.
     */
    public static boolean checkSurfaceHostileRules(EntityType<?> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL
                && level.canSeeSky(pos)
                && Mob.checkMobSpawnRules((EntityType<? extends Mob>) type, level, spawnType, pos, random);
    }

    public static void registerAttributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> consumer) {
        consumer.accept(SPRINTER.get(), SprinterEntity.createAttributes().build());
        consumer.accept(HAUL.get(), SprinterEntity.createAttributes().build());
        consumer.accept(SLUGGER.get(), SluggerEntity.createAttributes().build());
        consumer.accept(FRIGID.get(), FrigidEntity.createAttributes().build());
        consumer.accept(MEATURE.get(), MeatureEntity.createAttributes().build());
        consumer.accept(VAMPIRE.get(), VampireEntity.createAttributes().build());
        consumer.accept(BITER.get(), BiterEntity.createAttributes().build());
        consumer.accept(EQUESTRIAN.get(), EquestrianEntity.createAttributes().build());
        consumer.accept(GOBLIN_THIEF.get(), GoblinThiefEntity.createAttributes().build());
        consumer.accept(STARVED.get(), StarvedEntity.createAttributes().build());
        consumer.accept(DIREWOLF.get(), DirewolfEntity.createAttributes().build());
        consumer.accept(TARANTULA.get(), TarantulaEntity.createAttributes().build());
        consumer.accept(WASP.get(), WaspEntity.createAttributes().build());
        consumer.accept(DRONE.get(), DroneEntity.createAttributes().build());
        consumer.accept(SCORPION.get(), ScorpionEntity.createAttributes().build());
    }

    public static Map<String, DeferredObject<EntityType<? extends Entity>>> getEntityTypes() {
        return entityTypes;
    }

    static <T extends Entity> DeferredObject<EntityType<T>> entity(EntityType.EntityFactory<T> factory, String name, MobCategory category, float width, float height) {
        return entity(name, EntityType.Builder.of(factory, category).sized(width, height).clientTrackingRange(64).updateInterval(3));
    }

    @SuppressWarnings("unchecked")
    static <T extends Entity> DeferredObject<EntityType<T>> entity(String name, EntityType.Builder<T> builder) {
        DeferredObject<EntityType<T>> ret = new DeferredObject<>(() -> builder.build(EEMod.location(name).toString()));
        entityTypes.put(name, (DeferredObject<EntityType<? extends Entity>>) (Object) ret);
        return ret;
    }

    @SuppressWarnings("unchecked")
    static <T extends Entity> DeferredObject<EntityType<T>> projectile(String name, EntityType.Builder<T> builder) {
        DeferredObject<EntityType<T>> ret = new DeferredObject<>(() -> builder.build(EEMod.location(name).toString()));
        projectileTypes.put(name, (DeferredObject<EntityType<? extends Entity>>) (Object) ret);
        return ret;
    }

    /**
     * Common hostile mob spawn rules check used by most hostile mobs.
     */
    public static boolean checkHostileRules(EntityType<?> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getDifficulty() != Difficulty.PEACEFUL && Monster.isDarkEnoughToSpawn(level, pos, random) && Mob.checkMobSpawnRules((EntityType<? extends Mob>) type, level, spawnType, pos, random);
    }
}