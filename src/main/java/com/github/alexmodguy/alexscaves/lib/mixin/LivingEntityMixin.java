package com.github.alexmodguy.alexscaves.lib.mixin;

import com.github.alexmodguy.alexscaves.lib.server.entity.LibEntityData;
import com.github.alexmodguy.alexscaves.lib.server.entity.ILibDataEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements ILibDataEntity {

    protected LivingEntityMixin(EntityType<? extends Entity> entityType, Level world) {
        super(entityType, world);
    }

    public CompoundTag getLibEntityData() {
        return getData(LibEntityData.CITADEL_DATA);
    }

    public void setLibEntityData(CompoundTag nbt) {
        setData(LibEntityData.CITADEL_DATA, nbt);
    }
}
