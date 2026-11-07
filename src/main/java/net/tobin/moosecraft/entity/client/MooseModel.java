package net.tobin.moosecraft.entity.client;

import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.tobin.moosecraft.entity.client.animations.MooseAnimations;
import net.tobin.moosecraft.entity.custom.MooseEntity;

public class MooseModel extends SinglePartEntityModel<MooseEntity> {
    private final ModelPart moose;
    private final ModelPart body;
    private final ModelPart torso;
    private final ModelPart head;
    private final ModelPart skull;
    private final ModelPart ears;
    private final ModelPart right_ear;
    private final ModelPart left_ear;
    private final ModelPart antlers;
    private final ModelPart front_right_leg;
    private final ModelPart front_left_leg;
    private final ModelPart back_left_leg;
    private final ModelPart back_right_leg;

    public MooseModel(ModelPart root) {
        this.moose = root.getChild("moose");
        this.body = this.moose.getChild("body");
        this.torso = this.body.getChild("torso");
        this.head = this.body.getChild("head");
        this.skull = this.head.getChild("skull");
        this.ears = this.skull.getChild("ears");
        this.right_ear = this.ears.getChild("right_ear");
        this.left_ear = this.ears.getChild("left_ear");
        this.antlers = this.skull.getChild("antlers");
        this.front_right_leg = this.moose.getChild("front_right_leg");
        this.front_left_leg = this.moose.getChild("front_left_leg");
        this.back_left_leg = this.moose.getChild("back_left_leg");
        this.back_right_leg = this.moose.getChild("back_right_leg");
    }
    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData modelPartData = modelData.getRoot();
        ModelPartData moose = modelPartData.addChild("moose", ModelPartBuilder.create(), ModelTransform.of(0.0F, -6.0F, 16.0F, 0.0F, 1.5708F, 0.0F));

        ModelPartData body = moose.addChild("body", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, 0.0F, 0.0F));

        ModelPartData torso = body.addChild("torso", ModelPartBuilder.create().uv(0, 38).cuboid(-15.0F, -5.0F, -6.0F, 14.0F, 15.0F, 13.0F, new Dilation(0.0F))
                .uv(54, 43).cuboid(-31.0F, -4.0F, -5.0F, 16.0F, 12.0F, 11.0F, new Dilation(0.0F)), ModelTransform.pivot(28.0F, 0.0F, -0.5F));

        ModelPartData head = body.addChild("head", ModelPartBuilder.create(), ModelTransform.pivot(27.0F, 2.0F, 0.0F));

        ModelPartData neck_r1 = head.addChild("neck_r1", ModelPartBuilder.create().uv(41, 29).cuboid(-3.0F, -7.0F, -3.5F, 11.0F, 7.0F, 7.0F, new Dilation(0.0F)), ModelTransform.of(0.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.3927F));

        ModelPartData skull = head.addChild("skull", ModelPartBuilder.create().uv(0, 0).cuboid(0.0F, -6.0F, -4.0F, 9.0F, 8.0F, 8.0F, new Dilation(0.0F))
                .uv(24, 16).cuboid(9.0F, -4.0F, -3.0F, 6.0F, 6.0F, 6.0F, new Dilation(0.0F)), ModelTransform.pivot(1.0F, -4.0F, 0.0F));

        ModelPartData ears = skull.addChild("ears", ModelPartBuilder.create(), ModelTransform.pivot(0.0F, -6.0F, 0.0F));

        ModelPartData right_ear = ears.addChild("right_ear", ModelPartBuilder.create().uv(0, 20).cuboid(-1.0F, -2.0F, -1.0F, 2.0F, 3.0F, 1.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 0.0F, -4.0F));

        ModelPartData left_ear = ears.addChild("left_ear", ModelPartBuilder.create().uv(0, 16).cuboid(-1.0F, -2.0F, 0.0F, 2.0F, 3.0F, 1.0F, new Dilation(0.0F)), ModelTransform.pivot(0.0F, 0.0F, 4.0F));

        ModelPartData antlers = skull.addChild("antlers", ModelPartBuilder.create().uv(0, 16).cuboid(0.0F, -8.0F, -14.0F, 0.0F, 9.0F, 12.0F, new Dilation(0.0F))
                .uv(12, 16).cuboid(0.0F, -8.0F, 2.0F, 0.0F, 9.0F, 12.0F, new Dilation(0.0F)), ModelTransform.pivot(2.0F, -6.0F, 0.0F));

        ModelPartData front_right_leg = moose.addChild("front_right_leg", ModelPartBuilder.create().uv(0, 66).cuboid(-2.0F, -3.0F, -3.0F, 4.0F, 30.0F, 3.0F, new Dilation(0.0F)), ModelTransform.pivot(23.0F, 3.0F, -6.5F));

        ModelPartData front_left_leg = moose.addChild("front_left_leg", ModelPartBuilder.create().uv(0, 66).cuboid(-2.0F, -3.0F, 0.0F, 4.0F, 30.0F, 3.0F, new Dilation(0.0F)), ModelTransform.pivot(23.0F, 3.0F, 6.5F));

        ModelPartData back_left_leg = moose.addChild("back_left_leg", ModelPartBuilder.create().uv(14, 66).cuboid(-3.0F, 10.0F, 0.0F, 4.0F, 15.0F, 3.0F, new Dilation(0.0F))
                .uv(28, 66).cuboid(-3.0F, -3.0F, 0.0F, 6.0F, 13.0F, 3.0F, new Dilation(0.0F)), ModelTransform.pivot(3.0F, 5.0F, 5.5F));

        ModelPartData back_right_leg = moose.addChild("back_right_leg", ModelPartBuilder.create().uv(14, 66).cuboid(-3.0F, 10.0F, -3.0F, 4.0F, 15.0F, 3.0F, new Dilation(0.0F))
                .uv(28, 66).cuboid(-3.0F, -3.0F, -3.0F, 6.0F, 13.0F, 3.0F, new Dilation(0.0F)), ModelTransform.pivot(3.0F, 5.0F, -5.5F));
        return TexturedModelData.of(modelData, 128, 128);
    }

    @Override
    public void setAngles(MooseEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        this.getPart().traverse().forEach(ModelPart::resetTransform);
        this.setHeadAngles(netHeadYaw, headPitch);

        float headScale = entity.isBaby() ? 1.2F : 1.0F;
        this.skull.xScale = headScale;
        this.skull.yScale = headScale;
        this.skull.zScale = headScale;

        this.animateMovement(MooseAnimations.WALK, limbSwing, limbSwingAmount, 2f, 2.5f);
        this.updateAnimation(entity.idleAnimationState, MooseAnimations.IDLE, ageInTicks, 1f);
        this.updateAnimation(entity.lowerHeadAnimationState, MooseAnimations.LOWER_HEAD, ageInTicks, 1f);
        this.updateAnimation(entity.chargeAnimationState, MooseAnimations.CHARGE, ageInTicks, 1f);
        this.updateAnimation(entity.buckAnimationState, MooseAnimations.BUCK, ageInTicks, 1f);
        this.updateAnimation(entity.eatAnimationState, MooseAnimations.EAT, ageInTicks, 1f);
        this.updateAnimation(entity.shedAntlersAnimationState, MooseAnimations.SHED_ANTLERS, ageInTicks, 1f);

        this.antlers.visible = entity.hasAntlers() && !entity.isBaby() && !entity.isShedAntlersAnimationFinished();
    }

    private void setHeadAngles(float headYaw, float headPitch) {
        headYaw = MathHelper.clamp(headYaw, -40.0F, 40.0F);
        headPitch = MathHelper.clamp(headPitch, -25.0F, 45.0F);

        this.head.yaw = headYaw * 0.017453292F;
        this.head.pitch = 0.0F;
        this.head.roll = headPitch * 0.017453292F;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertexConsumer, int light, int overlay, int color) {
        moose.render(matrices, vertexConsumer, light, overlay, color);
    }

    @Override
    public ModelPart getPart() {
        return moose;
    }

}
