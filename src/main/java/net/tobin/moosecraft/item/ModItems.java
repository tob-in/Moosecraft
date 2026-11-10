package net.tobin.moosecraft.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroupEntries;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.tobin.moosecraft.Moosecraft;
import net.tobin.moosecraft.block.ModBlocks;
import net.tobin.moosecraft.entity.ModEntities;

public class ModItems {

    //mod items
    public static final Item MOOSE_SPAWN_EGG = registerItem("moose_spawn_egg", new SpawnEggItem(ModEntities.MOOSE, 0x3a302b, 0xffecd1, new Item.Settings()));

    //moose drops
    public static final Item ANTLER = registerItem("antler", new Item(new Item.Settings()));
    public static final Item MOOSE_HIDE = registerItem("moose_hide", new Item(new Item.Settings()));
    public static final Item RAW_MOOSE_MEAT = registerItem("raw_moose_meat", new Item(new Item.Settings().food(ModFoodComponent.RAW_MOOSE_MEAT)));
    public static final Item COOKED_MOOSE_MEAT = registerItem("cooked_moose_meat", new Item(new Item.Settings().food(ModFoodComponent.COOKED_MOOSE_MEAT)));


    private static Item registerItem(String name, Item item) {
        return Registry.register(Registries.ITEM, Identifier.of(Moosecraft.MOD_ID, name), item);
    }

    //add to item groups
    private static void customNatural(FabricItemGroupEntries entries) {
        entries.add(ModBlocks.CLOVER);
    }
    private static void customFood(FabricItemGroupEntries entries) {
        entries.add(RAW_MOOSE_MEAT);
        entries.add(COOKED_MOOSE_MEAT);
    }
    private static void customIngredients(FabricItemGroupEntries entries) {
        entries.add(ANTLER);
        entries.add(MOOSE_HIDE);
    }
    private static void customSpawnEggs(FabricItemGroupEntries entries) {
        entries.add(MOOSE_SPAWN_EGG);
    }


    public static void registerModItems() {
        System.out.println("Registering Mod Items for " + Moosecraft.MOD_ID);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(ModItems::customNatural);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.FOOD_AND_DRINK).register(ModItems::customFood);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(ModItems::customIngredients);
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.SPAWN_EGGS).register(ModItems::customSpawnEggs);
    }
}
