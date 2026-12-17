package com.byeblack.client;

import com.byeblack.ByeBlack;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.Identifier;

public class BeastRenderer<T extends MobEntity> extends MobEntityRenderer<T, LivingEntityRenderState, BeastModel> {
    private final Identifier texture;

    public BeastRenderer(EntityRendererFactory.Context ctx, BeastShape shape) {
        super(ctx, new BeastModel(ctx.getPart(BeastModel.layer(shape)), shape), 0.45f);
        this.texture = ByeBlack.id("textures/entity/" + shape.name() + ".png");
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public Identifier getTexture(LivingEntityRenderState state) {
        return texture;
    }
}
