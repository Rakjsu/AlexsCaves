package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Mob;

public abstract class MobRenderer<T extends Mob, M extends BasicEntityModel<T>> extends LivingEntityRenderer<T, M> {

    public MobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    @Override
    protected boolean shouldShowName(T entity, double distanceToCameraSq) {
        return super.shouldShowName(entity, distanceToCameraSq) && (entity.shouldShowName() || entity.hasCustomName() && entity == this.entityRenderDispatcher.crosshairPickEntity);
    }

    @Override
    protected float getShadowRadius(T entity) {
        return super.getShadowRadius(entity) * entity.getAgeScale();
    }
}
