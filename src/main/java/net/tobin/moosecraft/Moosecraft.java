package net.tobin.moosecraft;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.potion.Potions;
import net.tobin.moosecraft.block.ModBlocks;
import net.tobin.moosecraft.command.ModCommands;
import net.tobin.moosecraft.entity.ModEntities;
import net.tobin.moosecraft.entity.custom.MooseEntity;
import net.tobin.moosecraft.item.ModItemGroups;
import net.tobin.moosecraft.item.ModItems;
import net.tobin.moosecraft.loot.condition.MooseHasAntlersCondition;
import net.tobin.moosecraft.sound.ModSounds;
import net.tobin.moosecraft.world.gen.ModEntitySpawns;
import net.tobin.moosecraft.world.gen.ModWorldGeneration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Moosecraft implements ModInitializer {
	public static final String MOD_ID = "moosecraft";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");

        ModItemGroups.registerModItemGroups();

        ModItems.registerModItems();
        ModBlocks.registerModBlocks();

        ModWorldGeneration.generateModWorldGeneration();

        ModEntities.registerModEntities();
        ModEntitySpawns.addSpawns();

        MooseHasAntlersCondition.register();
        ModCommands.registerModCommands();

        ModSounds.registerSounds();

        FabricDefaultAttributeRegistry.register(ModEntities.MOOSE, MooseEntity.createMooseAttributes());

        FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> builder.registerPotionRecipe(Potions.AWKWARD, ModBlocks.CLOVER.asItem(), Potions.LUCK));
    }
}