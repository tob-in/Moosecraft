package net.tobin.moosecraft;

import net.fabricmc.api.ModInitializer;

import net.tobin.moosecraft.block.ModBlocks;
import net.tobin.moosecraft.item.ModItemGroups;
import net.tobin.moosecraft.item.ModItems;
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
    }
}
