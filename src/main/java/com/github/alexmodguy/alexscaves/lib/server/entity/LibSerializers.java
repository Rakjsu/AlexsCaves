package com.github.alexmodguy.alexscaves.lib.server.entity;

import com.github.alexmodguy.alexscaves.lib.CaveLib;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;
import java.util.UUID;

/** Synced entity data types the game does not have. */
public final class LibSerializers {

    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID = EntityDataSerializer.forValueType(ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC));

    public static final DeferredRegister<EntityDataSerializer<?>> DEF_REG = DeferredRegister.create(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, CaveLib.MOD_ID);

    static {
        DEF_REG.register("optional_uuid", () -> OPTIONAL_UUID);
    }

    private LibSerializers() {
    }
}
