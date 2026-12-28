package com.github.alexmodguy.alexscaves.lib.client.render.classic;

import com.github.alexmodguy.alexscaves.lib.client.model.basic.BasicEntityModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;

public interface RenderLayerParent<T extends Entity, M extends BasicEntityModel<T>> {
    M getModel();

    Identifier getTextureLocation(T entity);
}
