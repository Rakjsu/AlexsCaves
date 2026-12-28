package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.entity.item.BeholderEyeEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
public abstract class ChunkMapTrackedEntityMixin {

    @Shadow
    @Final
    Entity entity;

    // optional: with a mod that replaces the entity tracker, a distant beholder just shows no mobs
    @ModifyVariable(
            method = "updatePlayer(Lnet/minecraft/server/level/ServerPlayer;)V",
            at = @At("STORE"),
            ordinal = 0,
            require = 0
    )
    private boolean ac_updatePlayer(boolean tracked, ServerPlayer player) {
        return tracked || BeholderEyeEntity.isShowingEntity(player, this.entity);
    }
}
