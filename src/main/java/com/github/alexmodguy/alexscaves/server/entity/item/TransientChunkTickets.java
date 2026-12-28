package com.github.alexmodguy.alexscaves.server.entity.item;

import com.github.alexmodguy.alexscaves.AlexsCaves;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

/** Keeps the exact set of ticking chunks held by a single temporary entity. */
@EventBusSubscriber(modid = AlexsCaves.MODID)
public final class TransientChunkTickets {
    // not persisted; loads, simulates and forces natural ticking, like NeoForge's old ticking region tickets
    private static final int FLAGS = TicketType.FLAG_LOADING | TicketType.FLAG_SIMULATION;
    private static final TicketType TYPE = new TicketType(TicketType.NO_TIMEOUT, FLAGS, true);
    private static final int DISTANCE = 2; // Matches NeoForge's persistent forced tickets.

    private static final TicketType REMOTE_USE = new TicketType(NuclearBombEntity.MAX_TIME + 100, FLAGS, true);

    // tickets no longer carry an owner, the game keeps only one per chunk: count the holders here
    private static final Map<ServerLevel, Map<ChunkPos, Set<UUID>>> HOLDERS = new WeakHashMap<>();

    private final Set<ChunkPos> chunks = new HashSet<>();

    @SubscribeEvent
    public static void registerTicketTypes(RegisterEvent event) {
        event.register(Registries.TICKET_TYPE, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "transient_entity"), () -> TYPE);
        event.register(Registries.TICKET_TYPE, Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "remote_use"), () -> REMOTE_USE);
    }

    void acquire(ServerLevel level, UUID owner, ChunkPos chunk) {
        if (chunks.add(chunk)) {
            level.getChunk(chunk.x(), chunk.z());
            HOLDERS.computeIfAbsent(level, key -> new HashMap<>()).computeIfAbsent(chunk, key -> new HashSet<>()).add(owner);
            level.getChunkSource().addTicketWithRadius(TYPE, chunk, DISTANCE);
        }
    }

    boolean isEmpty() {
        return chunks.isEmpty();
    }

    void release(ServerLevel level, UUID owner) {
        Map<ChunkPos, Set<UUID>> held = HOLDERS.get(level);
        for (ChunkPos chunk : chunks) {
            Set<UUID> owners = held == null ? null : held.get(chunk);
            if (owners != null && owners.remove(owner) && owners.isEmpty()) {
                held.remove(chunk);
                level.getChunkSource().removeTicketWithRadius(TYPE, chunk, DISTANCE);
            }
        }
        chunks.clear();
    }

    /** Keeps the chunks around a remotely used block ticking just long enough for a nuclear bomb fuse to burn. */
    public static void loadForRemoteUse(ServerLevel level, BlockPos center) {
        ChunkPos chunkPos = ChunkPos.containing(center);
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                level.getChunkSource().addTicketWithRadius(REMOTE_USE, new ChunkPos(chunkPos.x() + i, chunkPos.z() + j), DISTANCE);
            }
        }
        level.resetEmptyTime();
    }

    /** Older versions kept these chunks loaded forever after every use. */
    public static void clearLegacyBlockTickets(ServerLevel level, TicketHelper tickets) {
        tickets.getBlockTickets().keySet().forEach(tickets::removeAllTickets);
    }

    /** These controllers persisted temporary entity tickets in older saves. */
    static void clearLegacyTickets(ServerLevel level, TicketHelper tickets) {
        tickets.getEntityTickets().keySet().forEach(tickets::removeAllTickets);
    }
}
