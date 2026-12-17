package org.infernalstudios.enemyexp.setup;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import org.infernalstudios.enemyexp.EEMod;
import org.infernalstudios.enemyexp.content.item.HeadBiterArmor;
import org.infernalstudios.enemyexp.content.item.HorseHeadArmor;
import org.infernalstudios.enemyexp.content.item.MeatheadArmor;
import org.infernalstudios.enemyexp.content.item.ScorpionTailItem;
import org.infernalstudios.enemyexp.content.item.VampearItem;
import org.infernalstudios.enemyexp.content.item.WaspThoraxItem;
import org.infernalstudios.enemyexp.core.DeferredObject;
import org.infernalstudios.enemyexp.core.RegisterFunction;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

@SuppressWarnings("unused")
public final class EEItems {
    static final Map<String, DeferredObject<? extends Item>> items = new HashMap<>(); // For register function

    public static final DeferredObject<Item> SPRINTER_SPAWN_EGG = spawnEgg("sprinter_spawn_egg", EEntities.SPRINTER.get(), -14269861, -9273797);
    public static final DeferredObject<Item> HAUL_SPAWN_EGG = spawnEgg("haul_spawn_egg", EEntities.HAUL.get(), 0xDEB289, 0x5A4539);
    public static final DeferredObject<Item> SLUGGER_SPAWN_EGG = spawnEgg("slugger_spawn_egg", EEntities.SLUGGER.get(), -12244867, -10910598);
    public static final DeferredObject<Item> FRIGID_SPAWN_EGG = spawnEgg("frigid_spawn_egg", EEntities.FRIGID.get(), 0x639392, 0x004e5a);
    public static final DeferredObject<Item> MEATURE_SPAWN_EGG = spawnEgg("meature_spawn_egg", EEntities.MEATURE.get(), -9359573, -6730933);
    public static final DeferredObject<Item> VAMPIRE_SPAWN_EGG = spawnEgg("vampire_spawn_egg", EEntities.VAMPIRE.get(), 0xbebcdc, 0x76739b);
    public static final DeferredObject<Item> BITER_SPAWN_EGG = spawnEgg("biter_spawn_egg", EEntities.BITER.get(), 0x76739b, 0xbebcdc);
    public static final DeferredObject<Item> EQUESTRIAN_SPAWN_EGG = spawnEgg("equestrian_spawn_egg", EEntities.EQUESTRIAN.get(), 0xbedac3, 0xa8cab6);
    public static final DeferredObject<Item> GOBLIN_THIEF_SPAWN_EGG = spawnEgg("goblin_thief_spawn_egg", EEntities.GOBLIN_THIEF.get(), 0x2d5e69, 0x364151);
    public static final DeferredObject<Item> STARVED_SPAWN_EGG = spawnEgg("starved_spawn_egg", EEntities.STARVED.get(), 0x963E22, 0xC3D7A9);
    public static final DeferredObject<Item> DIREWOLF_SPAWN_EGG = spawnEgg("direwolf_spawn_egg", EEntities.DIREWOLF.get(), 0x6E686B, 0x4B4545);
    public static final DeferredObject<Item> TARANTULA_SPAWN_EGG = spawnEgg("tarantula_spawn_egg", EEntities.TARANTULA.get(), 0x7E5630, 0x8F7C6E);
    public static final DeferredObject<Item> WASP_SPAWN_EGG = spawnEgg("wasp_spawn_egg", EEntities.WASP.get(), 0xEDC343, 0xF35241);
    public static final DeferredObject<Item> DRONE_SPAWN_EGG = spawnEgg("drone_spawn_egg", EEntities.DRONE.get(), 0xB66C47, 0xF35241);
    public static final DeferredObject<Item> SCORPION_SPAWN_EGG = spawnEgg("scorpion_spawn_egg", EEntities.SCORPION.get(), 0x4C3835, 0x8E7A72);
    public static final DeferredObject<Item> WASP_THORAX = projectile("wasp_thorax", () -> new WaspThoraxItem(new Item.Properties()));
    public static final DeferredObject<Item> SCORPION_TAIL = food("scorpion_tail", () -> new ScorpionTailItem(new Item.Properties()));
    public static final DeferredObject<Item> VAMPEAR = item("vampear", () -> new VampearItem(new Item.Properties()), true, true);
    public static final DeferredObject<Item> MEATHEAD = armor("meathead", MeatheadArmor::new);
    public static final DeferredObject<Item> HORSEHEAD = armor("horsehead", HorseHeadArmor::new);
    public static final DeferredObject<Item> HEADBITER = armor("headbiter", HeadBiterArmor::new);
    private EEItems() {
        // Prevent instantiation, why would you even want to? :p
    }

    public static void register(RegisterFunction<Item> function) {
        items.forEach(((id, item) ->
                function.register(BuiltInRegistries.ITEM, EEMod.location(id), item.get())));
    }

    /**
     * Creates and saves a spawn egg item for the given entity type, util method that calls the generic item method
     * with default model and tab addition set to true.
     *
     * @param name           The registry name of the item used in registration
     * @param entityType     The entity type this spawn egg will spawn
     * @param primaryColor   The primary color of the spawn egg
     * @param secondaryColor The secondary color of the spawn egg
     * @return The deferred object that holds the spawn egg item instance
     */
    static DeferredObject<Item> spawnEgg(String name, EntityType<? extends Mob> entityType, int primaryColor, int secondaryColor) {
        DeferredObject<Item> ret = item(name, () -> new SpawnEggItem(entityType, primaryColor, secondaryColor, new Item.Properties()), false, false);
        EECreativeTabs.addSpawnEgg(ret);
        return ret;
    }

    static <T extends Item> DeferredObject<T> armor(String name, Supplier<T> itemSupplier) {
        var ret = item(name, itemSupplier, true, false);
        EECreativeTabs.addEquipment(ret);
        return ret;
    }

    static <T extends Item> DeferredObject<T> projectile(String name, Supplier<T> itemSupplier) {
        var ret = item(name, itemSupplier, true, false);
        EECreativeTabs.addProjectile(ret);
        return ret;
    }

    static <T extends Item> DeferredObject<T> food(String name, Supplier<T> itemSupplier) {
        var ret = item(name, itemSupplier, true, false);
        EECreativeTabs.addFood(ret);
        return ret;
    }

    /**
     * Save the item for registration on the different loaders, also giving the option to add the item to the mod's creative
     * tab and data gen the model in case is a simple item (item with just a png as texture/model)
     *
     * @param name         The registry name of the item used in registration
     * @param itemSupplier The supplier that provides the item instance when requested
     * @param defaultModel Whether to data gen a simple item model for this item
     * @param defaultTab   Whether to add this item to the mod's creative tab by default
     * @return The deferred object that holds the item instance
     */
    static <T extends Item> DeferredObject<T> item(String name, Supplier<T> itemSupplier, boolean defaultModel, boolean defaultTab) {
        var ret = new DeferredObject<>(itemSupplier);
        items.put(name, ret);
        if (defaultTab) EECreativeTabs.addItem(ret);
        if (defaultModel) EEDataGenProcessor.addDefaultItem(name, ret);
        return ret;
    }
}
