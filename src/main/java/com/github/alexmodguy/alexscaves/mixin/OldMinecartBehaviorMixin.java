package com.github.alexmodguy.alexscaves.mixin;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.github.alexmodguy.alexscaves.server.block.MagneticLevitationRailBlock;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.misc.MagLevMinecart;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.entity.vehicle.minecart.MinecartBehavior;
import net.minecraft.world.entity.vehicle.minecart.OldMinecartBehavior;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(OldMinecartBehavior.class)
public abstract class OldMinecartBehaviorMixin extends MinecartBehavior {

    protected OldMinecartBehaviorMixin(AbstractMinecart minecart) {
        super(minecart);
    }

    @Inject(
            method = "getPos(DDD)Lnet/minecraft/world/phys/Vec3;",
            at = @At(value = "RETURN"),
            cancellable = true
    )
    public void ac_getPos(double x, double y, double z, CallbackInfoReturnable<Vec3> cir) {
        cir.setReturnValue(ac_liftOverRail(cir.getReturnValue()));
    }

    @Inject(
            method = "getPosOffs(DDDD)Lnet/minecraft/world/phys/Vec3;",
            at = @At(value = "RETURN"),
            cancellable = true
    )
    public void ac_getPosOffs(double x, double y, double z, double offset, CallbackInfoReturnable<Vec3> cir) {
        cir.setReturnValue(ac_liftOverRail(cir.getReturnValue()));
    }

    @ModifyReturnValue(method = "getMaxSpeed", at = @At("RETURN"))
    private double ac_getMaxSpeed(double original, ServerLevel level) {
        BlockPos pos = this.minecart.getCurrentBlockPosOrRailBelow();
        BlockState rail = level.getBlockState(pos);
        return rail.getBlock() instanceof MagneticLevitationRailBlock magneticRail ? magneticRail.getRailMaxSpeed(rail, level, pos, this.minecart) : original;
    }

    @Unique
    private Vec3 ac_liftOverRail(Vec3 prev) {
        float partialTicks = AlexsCaves.PROXY.getPartialTicks();
        double magLevAmount = ((MagLevMinecart) this.minecart).getMagLevProgress(partialTicks);
        if (magLevAmount >= 0.0F) {
            double yClientSide = this.minecart.yOld + (this.minecart.getY() - this.minecart.yOld) * partialTicks;
            return prev == null ? this.minecart.getPosition(partialTicks) : new Vec3(prev.x, prev.y + (yClientSide - prev.y) * magLevAmount, prev.z);
        }
        return prev;
    }
}
