package net.tobin.moosecraft;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.ComposterBlock;
import net.minecraft.client.render.RenderLayer;
import net.tobin.moosecraft.block.ModBlocks;
import net.tobin.moosecraft.entity.client.ModEntityModelLayers;
import net.tobin.moosecraft.entity.client.MooseModel;
import net.tobin.moosecraft.entity.client.MooseRenderer;
import net.tobin.moosecraft.entity.ModEntities;

public class MoosecraftClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {

        //moose model
        EntityModelLayerRegistry.registerModelLayer(ModEntityModelLayers.MOOSE, MooseModel::getTexturedModelData);
        EntityRendererRegistry.register(ModEntities.MOOSE, MooseRenderer::new);

        //clover cutout and compostability
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.CLOVER, RenderLayer.getCutout());
        ComposterBlock.ITEM_TO_LEVEL_INCREASE_CHANCE.put(ModBlocks.CLOVER.asItem(), 0.5f);
    }
}