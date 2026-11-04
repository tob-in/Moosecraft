package net.tobin.moosecraft.entity.client;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.tobin.moosecraft.Moosecraft;
import net.tobin.moosecraft.entity.custom.MooseEntity;

public class MooseRenderer extends MobEntityRenderer<MooseEntity, MooseModel> {

    public MooseRenderer(EntityRendererFactory.Context context) {
        super(context, new MooseModel(context.getPart(ModEntityModelLayers.MOOSE)), 1.0f);
    }

    @Override
    public Identifier getTexture(MooseEntity entity) {
        return Identifier.of(Moosecraft.MOD_ID, "textures/entity/moose/moose.png");
    }

    @Override
    public void render(MooseEntity livingEntity, float f, float g, MatrixStack matrixStack,
                       VertexConsumerProvider vertexConsumerProvider, int i) {
        if(livingEntity.isBaby()) {
            matrixStack.scale(0.6f, 0.6f, 0.6f);
        }

        super.render(livingEntity, f, g, matrixStack, vertexConsumerProvider, i);
    }
}
