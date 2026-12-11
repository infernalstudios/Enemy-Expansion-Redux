package org.infernalstudios.enemyexp.core;

import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

/// Weighted mob list used by vanilla monster rooms (dungeons).
///
/// On Forge this is backed by `DungeonHooks`; on Fabric this class provides the equivalent
/// behavior through a mixin on `MonsterRoomFeature`.
public final class DungeonMobs {
    private static final List<WeightedEntry.Wrapper<EntityType<?>>> MOBS = new ArrayList<>();

    static {
        add(EntityType.ZOMBIE, 200);
        add(EntityType.SKELETON, 100);
        add(EntityType.SPIDER, 100);
    }

    private DungeonMobs() {
    }

    public static synchronized void add(EntityType<?> type, int weight) {
        if (weight <= 0) {
            throw new IllegalArgumentException("Weight must be greater than zero");
        }

        for (int i = 0; i < MOBS.size(); i++) {
            WeightedEntry.Wrapper<EntityType<?>> entry = MOBS.get(i);
            if (entry.getData() == type) {
                MOBS.remove(i);
                MOBS.add(WeightedEntry.wrap(type, entry.getWeight().asInt() + weight));
                return;
            }
        }

        MOBS.add(WeightedEntry.wrap(type, weight));
    }

    public static EntityType<?> getRandom(RandomSource random) {
        return WeightedRandom.getRandomItem(random, MOBS)
                .map(WeightedEntry.Wrapper::getData)
                .orElse(EntityType.ZOMBIE);
    }
}