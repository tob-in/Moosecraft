package net.tobin.moosecraft.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import net.tobin.moosecraft.Moosecraft;
import net.tobin.moosecraft.entity.custom.MooseEntity;

public class ModEntities {
    public static final EntityType<MooseEntity> MOOSE = Registry.register(Registries.ENTITY_TYPE,
            Identifier.of(Moosecraft.MOD_ID, "moose"),
            EntityType.Builder.create(MooseEntity::new, SpawnGroup.CREATURE).dimensions(1.25f, 2.1f).build());

    public static void registerModEntities() {
        Moosecraft.LOGGER.info("Registering Mod Entities for " + Moosecraft.MOD_ID);
    }
}
