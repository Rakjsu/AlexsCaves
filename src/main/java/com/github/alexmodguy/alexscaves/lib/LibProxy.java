package com.github.alexmodguy.alexscaves.lib;

import com.github.alexmodguy.alexscaves.lib.server.entity.IDancesToJukebox;
import com.github.alexmodguy.alexscaves.lib.server.event.EventChangeEntityTickRate;
import com.github.alexmodguy.alexscaves.lib.server.tick.ServerTickRateTracker;
import com.github.alexmodguy.alexscaves.lib.server.tick.TickRateTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/** What the library does differently on the client; this base class is the dedicated server side. */
public class LibProxy {

    public void init(IEventBus modBus) {
    }

    public void handleAnimationPacket(int entityId, int index) {
    }

    public void handlePropertiesPacket(String propertyID, CompoundTag compound, int entityID) {
    }

    public void handleClientTickRatePacket(CompoundTag compound) {
    }

    public void handleJukeboxPacket(Level level, int entityId, BlockPos jukeBox, boolean dancing) {
        Entity entity = level.getEntity(entityId);
        if (entity instanceof IDancesToJukebox dancer) {
            dancer.setDancing(dancing);
            dancer.setJukeboxPos(dancing ? jukeBox : null);
        }
    }

    public boolean canEntityTickClient(Level level, Entity entity) {
        return true;
    }

    public boolean canEntityTickServer(Level level, Entity entity) {
        return !(level instanceof ServerLevel serverLevel) || canEntityTick(ServerTickRateTracker.getForServer(serverLevel.getServer()), entity);
    }

    protected static boolean canEntityTick(TickRateTracker tracker, Entity entity) {
        if (tracker.isTickingHandled(entity)) {
            return false;
        }
        if (!tracker.hasNormalTickRate(entity)) {
            EventChangeEntityTickRate event = new EventChangeEntityTickRate(entity, tracker.getEntityTickLengthModifier(entity));
            NeoForge.EVENT_BUS.post(event);
            if (event.isCanceled()) {
                return true;
            }
            tracker.addTickBlockedEntity(entity);
            return false;
        }
        return true;
    }

    public Player getClientSidePlayer() {
        return null;
    }
}
