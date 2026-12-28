package com.github.alexmodguy.alexscaves.mixin;

import com.github.alexmodguy.alexscaves.server.entity.util.FallingBlockEntityAccessor;
import com.github.alexmodguy.alexscaves.server.entity.util.MagnetUtil;
import com.github.alexmodguy.alexscaves.server.entity.util.MagneticEntityAccessor;
import com.github.alexmodguy.alexscaves.server.misc.FallBlockTimeData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin extends Entity implements FallingBlockEntityAccessor {

    @Shadow
    public int time;
    @Shadow private BlockState blockState;

    public FallingBlockEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(
            method = {"tick()V"},
            remap = true,
            at = @At(value = "TAIL")
    )
    public void ac_tick(CallbackInfo ci) {
        if (!this.isNoGravity() && hasFallBlocking()) {
            time = 10;
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.04D, 0.0D));
        }
        int fallBlockTime = getData(FallBlockTimeData.TYPE);
        if (fallBlockTime > 0) {
            setData(FallBlockTimeData.TYPE, fallBlockTime - 1);
        }
        if (MagnetUtil.isPulledByMagnets(this)) {
            MagnetUtil.tickMagnetism(this);
            if (MagnetUtil.getEntityMagneticDelta(this) != Vec3.ZERO) {
                this.setFallBlockingTime();
            }
        }
        ((MagneticEntityAccessor) this).syncMagneticData(); // this entity does not call Entity#tick
    }

    public boolean hasFallBlocking() {
        return getData(FallBlockTimeData.TYPE) > 0;
    }

    public void setFallBlockingTime() {
        setData(FallBlockTimeData.TYPE, 10);
    }

    public void setBlockState(BlockState blockStateIn) {
        this.blockState = blockStateIn;
    }
}
