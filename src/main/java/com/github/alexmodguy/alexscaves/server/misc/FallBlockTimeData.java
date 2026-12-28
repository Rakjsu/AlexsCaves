package com.github.alexmodguy.alexscaves.server.misc;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/** For how many ticks a falling block held by a magnet may not land. Mods can not add synced data to entities of the game. */
public class FallBlockTimeData {

    public static final DeferredRegister<AttachmentType<?>> DEF_REG = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, AlexsCaves.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> TYPE = DEF_REG.register("fall_block_time", () -> AttachmentType.builder(() -> 0).sync(ByteBufCodecs.VAR_INT).build());
}
