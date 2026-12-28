package com.github.alexmodguy.alexscaves.lib.server.world;

import com.github.alexmodguy.alexscaves.lib.server.tick.ServerTickRateTracker;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.SavedDataStorage;

public class LibServerData extends SavedData {

    private static final Identifier ID = Identifier.parse("alexscaves:lib_world_data");

    private final MinecraftServer server;

    private ServerTickRateTracker tickRateTracker = null;

    public LibServerData(MinecraftServer server) {
        super();
        this.server = server;
    }

    public LibServerData(MinecraftServer server, ServerTickRateTracker tickRateTracker) {
        this(server);
        this.tickRateTracker = tickRateTracker;
    }

    private static SavedDataType<LibServerData> type(MinecraftServer server) {
        return new SavedDataType<>(
            ID,
            () -> new LibServerData(server),
            codec(server)
        );
    }

    private static Codec<LibServerData> codec(MinecraftServer server) {
        return CompoundTag.CODEC.xmap(
            tag -> {
                CompoundTag trackerTag = tag.getCompoundOrEmpty("TickRateTracker");
                ServerTickRateTracker tracker = trackerTag.isEmpty()
                    ? new ServerTickRateTracker(server)
                    : new ServerTickRateTracker(server, trackerTag);
                return new LibServerData(server, tracker);
            },
            data -> {
                CompoundTag tag = new CompoundTag();
                if (data.tickRateTracker != null) {
                    tag.put("TickRateTracker", data.tickRateTracker.toTag());
                }
                return tag;
            }
        );
    }

    public static LibServerData get(MinecraftServer server) {
        SavedDataStorage storage = server.overworld().getDataStorage();
        LibServerData data = storage.computeIfAbsent(type(server));
        data.setDirty();
        return data;
    }

    public ServerTickRateTracker getOrCreateTickRateTracker() {
        if (tickRateTracker == null) {
            tickRateTracker = new ServerTickRateTracker(server);
        }
        return tickRateTracker;
    }
}
