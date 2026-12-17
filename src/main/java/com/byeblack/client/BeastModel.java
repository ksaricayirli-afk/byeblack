package com.byeblack.client;

import com.byeblack.ByeBlack;
import net.minecraft.client.model.*;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.util.math.MathHelper;

/** Tek model sinifi, 4 farkli olcu (BeastShape) ile kullanilir. */
public class BeastModel extends EntityModel<LivingEntityRenderState> {
    private final BeastShape s;
    private final ModelPart head, rightArm, leftArm, rightLeg, leftLeg;

    public static EntityModelLayer layer(BeastShape s) {
        return new EntityModelLayer(ByeBlack.id(s.name()), "main");
    }

    public BeastModel(ModelPart root, BeastShape shape) {
        super(root);
        this.s = shape;
        head = root.getChild("head");
        rightArm = root.getChild("right_arm");
        leftArm = root.getChild("left_arm");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
    }

    public static TexturedModelData create(BeastShape s) {
        ModelData md = new ModelData();
        ModelPartData root = md.getRoot();

        float legTop = 24f - s.legLen();
        float bodyTop = legTop - s.bodyH();
        float headBase = bodyTop - s.neck();
        float armX = s.bodyW() / 2f + s.armW() / 2f;
        float legX = s.bodyW() / 4f;

        root.addChild("body", ModelPartBuilder.create().uv(0, 16)
                        .cuboid(-s.bodyW() / 2f, 0, -s.bodyD() / 2f, s.bodyW(), s.bodyH(), s.bodyD()),
                ModelTransform.of(0, bodyTop, 0, 0, 0, 0));
        root.addChild("head", ModelPartBuilder.create().uv(0, 0)
                        .cuboid(-s.headW() / 2f, -s.headH(), -s.headD() / 2f, s.headW(), s.headH(), s.headD()),
                ModelTransform.of(0, headBase, 0, 0, 0, 0));

        ModelPartBuilder arm = ModelPartBuilder.create().uv(40, 16)
                .cuboid(-s.armW() / 2f, 0, -s.armW() / 2f, s.armW(), s.armLen(), s.armW());
        ModelPartBuilder armL = ModelPartBuilder.create().uv(40, 16).mirrored()
                .cuboid(-s.armW() / 2f, 0, -s.armW() / 2f, s.armW(), s.armLen(), s.armW());
        root.addChild("right_arm", arm, ModelTransform.of(-armX, bodyTop + 1, 0, 0, 0, 0));
        root.addChild("left_arm", armL, ModelTransform.of(armX, bodyTop + 1, 0, 0, 0, 0));

        ModelPartBuilder leg = ModelPartBuilder.create().uv(56, 16)
                .cuboid(-s.legW() / 2f, 0, -s.legW() / 2f, s.legW(), s.legLen(), s.legW());
        ModelPartBuilder legL = ModelPartBuilder.create().uv(56, 16).mirrored()
                .cuboid(-s.legW() / 2f, 0, -s.legW() / 2f, s.legW(), s.legLen(), s.legW());
        root.addChild("right_leg", leg, ModelTransform.of(-legX, legTop, 0, 0, 0, 0));
        root.addChild("left_leg", legL, ModelTransform.of(legX, legTop, 0, 0, 0, 0));

        return TexturedModelData.of(md, 64, 64);
    }

    @Override
    public void setAngles(LivingEntityRenderState state) {
        super.setAngles(state);
        float swing = state.limbSwingAnimationProgress * 0.6662f;
        float amp = state.limbSwingAmplitude * s.swing();
        float t = state.age;

        head.yaw = state.relativeHeadYaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = state.pitch * MathHelper.RADIANS_PER_DEGREE;

        rightLeg.pitch = MathHelper.cos(swing) * 1.1f * amp;
        leftLeg.pitch = MathHelper.cos(swing + MathHelper.PI) * 1.1f * amp;

        float base = s.armsForward() ? -1.45f : 0f;
        float idle = MathHelper.sin(t * 0.05f) * 0.04f;
        rightArm.pitch = base + MathHelper.cos(swing + MathHelper.PI) * 0.9f * amp + idle;
        leftArm.pitch = base + MathHelper.cos(swing) * 0.9f * amp - idle;
        rightArm.roll = 0.04f + MathHelper.sin(t * 0.09f) * 0.03f;
        leftArm.roll = -0.04f - MathHelper.sin(t * 0.09f) * 0.03f;
    }
}
