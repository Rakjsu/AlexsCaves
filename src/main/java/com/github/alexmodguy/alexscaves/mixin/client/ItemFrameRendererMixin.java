package com.github.alexmodguy.alexscaves.mixin.client;

import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexmodguy.alexscaves.server.item.CaveMapItem;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Frames with a cave map look like the ones with a map. The map is drawn in ClientEvents. */
@Mixin(ItemFrameRenderer.class)
public abstract class ItemFrameRendererMixin {

    @Shadow
    @Final
    private BlockModelResolver blockModelResolver;

    @Inject(
            method = {"Lnet/minecraft/client/renderer/entity/ItemFrameRenderer;extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V"},
            remap = true,
            at = @At(value = "TAIL")
    )
    private void ac_extractRenderState(ItemFrame entity, ItemFrameRenderState state, float partialTicks, CallbackInfo ci) {
        ItemStack itemstack = entity.getItem();
        if (!state.isInvisible && itemstack.is(ACItemRegistry.CAVE_MAP.get()) && CaveMapItem.isFilled(itemstack)) {
            this.blockModelResolver.updateForItemFrame(state.frameModel, state.isGlowFrame, true);
        }
    }
}
