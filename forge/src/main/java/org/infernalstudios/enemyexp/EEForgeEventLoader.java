package org.infernalstudios.enemyexp;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.RegisterEvent;
import org.infernalstudios.enemyexp.core.RegisterFunction;
import org.infernalstudios.enemyexp.setup.EECreativeTabs;
import org.infernalstudios.enemyexp.setup.EEItems;
import org.infernalstudios.enemyexp.setup.EEMenus;
import org.infernalstudios.enemyexp.setup.EEMobEffects;
import org.infernalstudios.enemyexp.setup.EEntities;

import java.util.function.Consumer;

public class EEForgeEventLoader {

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeBusEvents {

    }

    @Mod.EventBusSubscriber(modid = Constants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBusEvents {
        @SubscribeEvent
        public static void registerContent(RegisterEvent event) {
            if (event.getRegistryKey() == Registries.ENTITY_TYPE)
                register(event, EEntities::register);
            else if (event.getRegistryKey() == Registries.ITEM)
                register(event, EEItems::register);
            else if (event.getRegistryKey() == Registries.MOB_EFFECT)
                register(event, EEMobEffects::register);
            else if (event.getRegistryKey() == Registries.MENU)
                register(event, EEMenus::register);

        }

        private static <T> void register(RegisterEvent event, Consumer<RegisterFunction<T>> consumer) {
            consumer.accept((registry, id, value) -> event.register(registry.key(), id, () -> value));
        }

        @SubscribeEvent
        public static void createEntityAttributes(EntityAttributeCreationEvent event) {
            EEntities.registerAttributes(event::put);
        }

        @SubscribeEvent
        public static void commonSetup(FMLCommonSetupEvent event) {
            event.enqueueWork(ModBusEvents::registerBrewingRecipes);
        }

        private static void registerBrewingRecipes() {
            BrewingRecipeRegistry.addRecipe(new IBrewingRecipe() {
                @Override
                public boolean isInput(ItemStack input) {
                    Item item = input.getItem();
                    return (item == Items.POTION || item == Items.SPLASH_POTION || item == Items.LINGERING_POTION)
                            && PotionUtils.getPotion(input) == Potions.AWKWARD;
                }

                @Override
                public boolean isIngredient(ItemStack ingredient) {
                    return ingredient.is(EEItems.SCORPION_TAIL.get());
                }

                @Override
                public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
                    if (this.isInput(input) && this.isIngredient(ingredient)) {
                        return PotionUtils.setPotion(new ItemStack(input.getItem()), Potions.POISON);
                    }
                    return ItemStack.EMPTY;
                }
            });
        }

        @SubscribeEvent
        public static void creativeTabModifications(BuildCreativeModeTabContentsEvent event) {
            if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
                EECreativeTabs.getSpawnEggs().forEach(item -> event.accept(item.get()));
            }

            if (event.getTabKey() == CreativeModeTabs.COMBAT) {
                EECreativeTabs.getEquipment().forEach(item -> event.accept(item.get()));
                EECreativeTabs.getProjectiles().forEach(item -> event.accept(item.get()));
            }

            if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
                EECreativeTabs.getFoodItems().forEach(item -> event.accept(item.get()));
            }
        }
    }
}
