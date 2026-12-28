package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.lib.server.entity.pathfinding.raycoms.MNode;
import com.github.alexmodguy.alexscaves.lib.server.entity.pathfinding.raycoms.PathResult;
import com.github.alexmodguy.alexscaves.lib.server.entity.pathfinding.raycoms.pathjobs.AbstractPathJob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.lang.ref.WeakReference;

/**
 * Tall walkers treat ground a few blocks below as level, to walk over gaps. On the way down their path hovered over every
 * smaller step instead, could never end there, and they stopped at the edge.
 * <p>
 * Going straight down has no direction, so the width of the mob was always checked along the x axis, where it runs into
 * the very step it is leaving. Wide mobs could not plan a way down to the east or west.
 */
@Mixin(value = AbstractPathJob.class, remap = false)
public abstract class AbstractPathJobMixin {

    @Shadow
    protected WeakReference<LivingEntity> entity;

    @Shadow
    private int entitySizeY;

    @Shadow
    private int maxNavigableGroundDist;

    @Inject(method = "<init>(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;ILcom/github/alexmodguy/alexscaves/lib/server/entity/pathfinding/raycoms/PathResult;Lnet/minecraft/world/entity/LivingEntity;)V", at = @At("TAIL"))
    private void ac_init(Level world, BlockPos start, BlockPos end, int range, PathResult<?> result, LivingEntity mob, CallbackInfo ci) {
        if (end.getY() < start.getY() && ac_isOurs(mob)) {
            maxNavigableGroundDist = 1;
        }
    }

    @Unique
    private static boolean ac_isOurs(LivingEntity mob) {
        return mob != null && BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals(AlexsCaves.MODID);
    }

    @Shadow
    protected abstract boolean isPassable(BlockPos pos, MNode parent);

    @Inject(method = "isPassableBB(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/BlockPos;Lcom/github/alexmodguy/alexscaves/lib/server/entity/pathfinding/raycoms/MNode;)Z", at = @At("HEAD"), cancellable = true)
    private void ac_isPassableBB(BlockPos parentPos, BlockPos pos, MNode parent, CallbackInfoReturnable<Boolean> cir) {
        if (parentPos.getX() != pos.getX() || parentPos.getZ() != pos.getZ()) {
            return;
        }
        if (!ac_isOurs(entity.get())) {
            return;
        }
        for (int i = 0; i < entitySizeY; i++) {
            if (!isPassable(pos.above(i), parent)) {
                cir.setReturnValue(false);
                return;
            }
        }
        cir.setReturnValue(true);
    }
}
