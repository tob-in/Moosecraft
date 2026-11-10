package net.tobin.moosecraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.ComposterBlock;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.tobin.moosecraft.block.ModBlocks;
import net.tobin.moosecraft.entity.client.ModEntityModelLayers;
import net.tobin.moosecraft.entity.client.MooseModel;
import net.tobin.moosecraft.entity.client.MooseRenderer;
import net.tobin.moosecraft.entity.ModEntities;
import net.tobin.moosecraft.item.ModItems;

public class MoosecraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        //moose model
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.MOOSE, MooseModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.MOOSE, MooseRenderer::new);

        //clover cutout and compostability
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CLOVER, RenderLayer.getCutout());
        ComposterBlock.ITEM_TO_LEVEL_INCREASE_CHANCE.put(ModBlocks.CLOVER.asItem(), 0.5f);

        //tooltips for items
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            if (stack.isOf(ModItems.ANTLER)) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.8").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.9").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.10").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip.extended.11").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("item.moosecraft.antler.tooltip").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }

            if (stack.isOf(ModItems.MOOSE_HIDE)) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.8").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip.extended.9").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("item.moosecraft.moose_hide.tooltip").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }

            if (stack.isOf(ModItems.RAW_MOOSE_MEAT)) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip.extended.8").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("item.moosecraft.raw_moose_meat.tooltip").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }

            if (stack.isOf(ModItems.COOKED_MOOSE_MEAT)) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip.extended.8").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("item.moosecraft.cooked_moose_meat.tooltip").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }

            if (stack.isOf(ModBlocks.CLOVER.asItem())) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.8").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip.extended.9").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("block.moosecraft.clover.tooltip").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }

            if (stack.isOf(Items.BIRCH_SAPLING)) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.8").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling.extended.9").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("tooltip.moosecraft.birch_sapling").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }

            if (stack.isOf(Items.BIRCH_LEAVES)) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves.extended.8").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("tooltip.moosecraft.birch_leaves").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }

            if (stack.isOf(Items.SWEET_BERRIES)) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.8").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries.extended.9").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("tooltip.moosecraft.sweet_berries").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }

            if (stack.isOf(Items.LILY_PAD)) {
                if (Screen.hasShiftDown()) {
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.1").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.2").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.3").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.4").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.5").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.6").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.7").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.8").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad.extended.9").formatted(Formatting.GRAY));
                } else {
                    lines.add(Text.translatable("tooltip.moosecraft.lily_pad").formatted(Formatting.GRAY));
                    lines.add(Text.translatable("tooltip.moosecraft.hold_shift").formatted(Formatting.DARK_GRAY));
                }
            }
        });
    }
}