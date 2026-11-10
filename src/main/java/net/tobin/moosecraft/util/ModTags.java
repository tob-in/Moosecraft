package net.tobin.moosecraft.util;


import net.minecraft.entity.EntityType;
import net.tobin.moosecraft.Moosecraft;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public class ModTags {

    /**
     * Mod Items Tags
     */
    public static class Items {

        public static final TagKey<Item> MOOSE_FOOD = createItemTag("moose_food");
        public static final TagKey<Item> WOLF_TAMEABLE = createItemTag("wolf_tameable");

        //helper
        private static TagKey<Item> createItemTag(String name) {
            return TagKey.of(RegistryKeys.ITEM, Identifier.of(Moosecraft.MOD_ID, name));
        }
    }

    /**
     * Mod EntityType Tags
     */
    public static class EntityTypes {

        public static final TagKey<EntityType<?>> SWEET_BERRY_BUSH_IMMUNE = createEntityTypeTag("sweet_berry_bush_immune_entity_types");

        private static TagKey<EntityType<?>> createEntityTypeTag(String name) {
            return TagKey.of(RegistryKeys.ENTITY_TYPE, Identifier.of(Moosecraft.MOD_ID, name));
        }
    }

}