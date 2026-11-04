package net.tobin.moosecraft.entity.custom;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.tobin.moosecraft.Moosecraft;

public class ModEntities {
    public static final EntityType<MooseEntity> MOOSE = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(Moosecraft.MOD_ID, "moose"),
            EntityType.Builder.create(MooseEntity::new, SpawnGroup.CREATURE).dimensions(1.5f, 2.5f).build());

    public static void registerModEntities() {
        Moosecraft.LOGGER.info("Registering Mod Entities for " + Moosecraft.MOD_ID);
    }
}
