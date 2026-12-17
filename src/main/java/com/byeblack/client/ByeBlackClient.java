package com.byeblack.client;

import com.byeblack.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.MobEntity;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class ByeBlackClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        setup(ModEntities.VOID_STALKER, BeastShape.STALKER);
        setup(ModEntities.PALE_WALKER, BeastShape.PALE_WALKER);
        setup(ModEntities.CRAWLER, BeastShape.CRAWLER);
        setup(ModEntities.HOLLOW_GIANT, BeastShape.HOLLOW_GIANT);
    }

    private static <T extends MobEntity> void setup(EntityType<T> type, BeastShape shape) {
        EntityModelLayerRegistry.registerModelLayer(BeastModel.layer(shape), () -> BeastModel.create(shape));
        EntityRendererRegistry.register(type, (EntityRendererFactory.Context ctx) -> new BeastRenderer<T>(ctx, shape));
    }
}
