package net.tobin.moosecraft.item;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.tobin.moosecraft.Moosecraft;
import net.tobin.moosecraft.block.ModBlocks;

public class ModItemGroups {
    public static final ItemGroup MOOSECRAFT = Registry.register(Registries.ITEM_GROUP,
            Identifier.of(Moosecraft.MOD_ID, "moosecraft"),
            FabricItemGroup.builder().displayName(Text.translatable("itemGroup.moosecraft"))
                    .icon(() -> new ItemStack(ModItems.ANTLER))
                    .entries((context, entries) -> {
                        entries.add(ModItems.MOOSE_SPAWN_EGG);
                        entries.add(ModItems.ANTLER);
                        entries.add(ModItems.MOOSE_HIDE);
                        entries.add(ModItems.RAW_MOOSE_MEAT);
                        entries.add(ModItems.COOKED_MOOSE_MEAT);
                        entries.add(ModBlocks.CLOVER);
                    })
                    .build());

    public static void registerModItemGroups() {
        System.out.println("Registering Mod Item Groups for " + Moosecraft.MOD_ID);
    }

}
