package com.github.alexmodguy.alexscaves.server.entity.item;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;

import java.util.Comparator;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Keeps the exact set of ticking chunks held by a single temporary entity. */
final class TransientChunkTickets {
    private static final TicketType<UUID> TYPE = TicketType.create("alexscaves:transient_entity", Comparator.<UUID>naturalOrder());
    private static final int DISTANCE = 2; // Matches NeoForge's persistent forced tickets.

    private final Set<ChunkPos> chunks = new HashSet<>();

    void acquire(ServerLevel level, UUID owner, ChunkPos chunk) {
        if (chunks.add(chunk)) {
            level.getChunk(chunk.x, chunk.z);
            level.getChunkSource().addRegionTicket(TYPE, chunk, DISTANCE, owner, true);
        }
    }

    boolean isEmpty() {
        return chunks.isEmpty();
    }

    void release(ServerLevel level, UUID owner) {
        for (ChunkPos chunk : chunks) {
            level.getChunkSource().removeRegionTicket(TYPE, chunk, DISTANCE, owner, true);
        }
        chunks.clear();
    }

    /** These controllers persisted temporary entity tickets in older saves. */
    static void clearLegacyTickets(ServerLevel level, TicketHelper tickets) {
        tickets.getEntityTickets().keySet().forEach(tickets::removeAllTickets);
    }
}
