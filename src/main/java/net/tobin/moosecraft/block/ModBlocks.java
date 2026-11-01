package net.tobin.moosecraft.block;

import net.minecraft.block.*;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.tobin.moosecraft.Moosecraft;
import net.tobin.moosecraft.block.custom.CloverBlock;

public class ModBlocks {

    public static final Block CLOVER = registerBlock(new CloverBlock(
            AbstractBlock.Settings.create()
                    .mapColor(MapColor.DARK_GREEN)
                    .noCollision()
                    .breakInstantly()
                    .sounds(BlockSoundGroup.GRASS)
                    .pistonBehavior(PistonBehavior.DESTROY)));

    private static Block registerBlock(Block block) {
        registerBlockItem(block);
        return Registry.register(Registries.BLOCK, Identifier.of(Moosecraft.MOD_ID, "clover"), block);
    }

    private static Item registerBlockItem(Block block) {
        return Registry.register(Registries.ITEM, Identifier.of(Moosecraft.MOD_ID, "clover"), new BlockItem(block, new Item.Settings()));
    }

    public static void registerModBlocks() {
        Moosecraft.LOGGER.info("Registering ModBlocks for " + Moosecraft.MOD_ID);
    }
}
