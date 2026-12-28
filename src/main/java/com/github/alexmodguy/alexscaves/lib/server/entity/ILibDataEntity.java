package com.github.alexmodguy.alexscaves.lib.server.entity;

import net.minecraft.nbt.CompoundTag;
/**
 * @author Alexthe666
 * @since 1.7.0
 */
public interface ILibDataEntity {

    CompoundTag getLibEntityData();

    void setLibEntityData(CompoundTag nbt);
}
