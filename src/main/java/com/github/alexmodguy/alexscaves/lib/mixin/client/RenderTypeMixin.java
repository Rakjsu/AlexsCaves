package com.github.alexmodguy.alexscaves.lib.mixin.client;

import com.github.alexmodguy.alexscaves.lib.client.shader.PostEffectRegistry;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.MeshData;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderType.class)
public class RenderTypeMixin {

    @WrapMethod(method = "draw")
    private void cavelib$drawIntoEffect(MeshData mesh, Operation<Void> original) {
        RenderType self = (RenderType) (Object) this;
        if (!PostEffectRegistry.isEffect(self)) {
            original.call(mesh);
        } else if (!PostEffectRegistry.drawIntoEffect(self, () -> original.call(mesh))) {
            mesh.close();
        }
    }
}
