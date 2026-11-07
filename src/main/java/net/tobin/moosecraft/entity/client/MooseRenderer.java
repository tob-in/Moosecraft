package net.tobin.moosecraft.entity.client;

import com.google.common.collect.Maps;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.tobin.moosecraft.Moosecraft;
import net.tobin.moosecraft.entity.custom.MooseEntity;
import net.tobin.moosecraft.entity.custom.MooseVariant;

import java.util.Map;

public class MooseRenderer extends MobEntityRenderer<MooseEntity, MooseModel> {

    private static final Map<MooseVariant, Identifier> LOCATION_BY_VARIANT =
            Util.make(Maps.newEnumMap(MooseVariant.class), map -> {
                map.put(MooseVariant.BROWN, Identifier.of(Moosecraft.MOD_ID, "textures/entity/moose/moose_brown.png"));
                map.put(MooseVariant.BLACK_LEGS, Identifier.of(Moosecraft.MOD_ID, "textures/entity/moose/moose_black_legs.png"));
                map.put(MooseVariant.WHITE_LEGS, Identifier.of(Moosecraft.MOD_ID, "textures/entity/moose/moose_white_legs.png"));
                map.put(MooseVariant.LIGHT, Identifier.of(Moosecraft.MOD_ID, "textures/entity/moose/moose_light.png"));
            });

    public MooseRenderer(EntityRendererFactory.Context context) {
        super(context, new MooseModel(context.getPart(ModEntityModelLayers.MOOSE)), 0.75f);
    }

    @Override
    public Identifier getTexture(MooseEntity entity) {
        return LOCATION_BY_VARIANT.get(entity.getVariant());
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
