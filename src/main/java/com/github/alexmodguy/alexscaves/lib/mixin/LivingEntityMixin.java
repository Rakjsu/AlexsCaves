package com.github.alexmodguy.alexscaves.lib.mixin;

import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.util.ProblemReporter;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.level.storage.ValueInput;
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

    /** In 1.21.1 this was saved by Citadel, with this name, straight in the entity. */
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void cavelib$readFromCitadel(ValueInput input, CallbackInfo ci) {
        CompoundTag current = getExistingDataOrNull(LibEntityData.LIB_DATA);
        if (current == null || current.isEmpty()) {
            input.read("CitadelData", CompoundTag.CODEC).filter(tag -> !tag.isEmpty()).ifPresent(tag -> {
                // through the attachment reader, because setData would send a packet to a player who is still joining
                CompoundTag data = new CompoundTag();
                data.put("LibData", tag);
                CompoundTag attachments = new CompoundTag();
                attachments.put(LibEntityData.LIB_DATA.getId().toString(), data);
                deserializeAttachments(TagValueInput.create(ProblemReporter.DISCARDING, registryAccess(), attachments));
            });
        }
    }

    public CompoundTag getLibEntityData() {
        return getData(LibEntityData.LIB_DATA);
    }

    public void setLibEntityData(CompoundTag nbt) {
        setData(LibEntityData.LIB_DATA, nbt);
    }
}
