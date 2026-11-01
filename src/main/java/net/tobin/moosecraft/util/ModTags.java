package net.tobin.moosecraft.util;


import net.tobin.moosecraft.Moosecraft;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class ModTags {

    public static class Items {
        public static final TagKey<Item> MOOSE_FOOD = createTag("moose_food");
        public static final TagKey<Item> WOLF_TAMEABLE = createTag("wolf_tameable");

        private static TagKey<Item> createTag(String name) {
            return TagKey.of(RegistryKeys.ITEM, Identifier.of(Moosecraft.MOD_ID, name));
        }
    }
}