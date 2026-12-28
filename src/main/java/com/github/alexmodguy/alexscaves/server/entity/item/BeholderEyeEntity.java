package com.github.alexmodguy.alexscaves.server.entity.item;

import net.minecraft.core.UUIDUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.github.alexmodguy.alexscaves.lib.server.entity.LibSerializers;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.util.PossessesCamera;
import com.github.alexmodguy.alexscaves.server.message.BeholderSyncMessage;
import com.github.alexmodguy.alexscaves.server.message.PossessionKeyMessage;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.world.chunk.TicketController;

import java.util.BitSet;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class BeholderEyeEntity extends Entity implements PossessesCamera {

    public static final TicketController TICKET_CONTROLLER = new TicketController(
            Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "beholder_eye"), TransientChunkTickets::clearLegacyTickets);

    private static final int LOAD_CHUNK_DISTANCE = 2;
    private static final EntityDataAccessor<Optional<UUID>> USING_PLAYER_ID = SynchedEntityData.defineId(BeholderEyeEntity.class, LibSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> Y_ROT = SynchedEntityData.defineId(BeholderEyeEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> X_ROT = SynchedEntityData.defineId(BeholderEyeEntity.class, EntityDataSerializers.FLOAT);

    /** What each player looking through an eye sees, by the entity id of the player. */
    private static final Map<Integer, WatchedArea> WATCHED_AREAS = new ConcurrentHashMap<>();

    private final TransientChunkTickets chunkTickets = new TransientChunkTickets();
    private boolean stopPossession;
    private boolean prevStopPossession = true;
    private ServerPlayer watcher;

    private float prevEyeXRot;
    private float prevEyeYRot;

    public boolean hasTakenFullControlOfCamera;

    public BeholderEyeEntity(EntityType entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(USING_PLAYER_ID, Optional.empty());
        builder.define(X_ROT, 0F);
        builder.define(Y_ROT, 0F);
    }

    public void tick() {
        super.tick();
        Entity usingPlayer = getUsingPlayer();
        if (usingPlayer == null) {
            if (level() instanceof ServerLevel serverLevel) {
                chunkTickets.release(serverLevel, getUUID());
            }
            if (this.tickCount > 3) {
                this.discard();
            }
        } else {
            if (hasTakenFullControlOfCamera && chunkTickets.isEmpty()
                    && level() instanceof ServerLevel serverLevel && usingPlayer instanceof ServerPlayer serverPlayer) {
                loadChunksAround(serverLevel, serverPlayer);
            }
            if (usingPlayer instanceof LivingEntity living) {
                living.zza = 0;
                living.yya = 0;
                living.xxa = 0;
            }
            if (level().isClientSide()) {
                Player clientSidePlayer = AlexsCaves.PROXY.getClientSidePlayer();
                if (usingPlayer == clientSidePlayer) {
                    if (AlexsCaves.PROXY.isKeyDown(4)) {
                        AlexsCaves.sendMSGToServer(new PossessionKeyMessage(this.getId(), usingPlayer.getId(), 0));
                    }
                }

            } else {
                // a player that respawned keeps its id and uuid, but no longer looks through the eye
                if (!usingPlayer.isAlive() || usingPlayer.level() != this.level() || watcher != null && watcher != usingPlayer) {
                    stopPossession = true;
                }
                if (prevStopPossession != stopPossession) {
                    handleCameraServerSide(usingPlayer, !stopPossession);
                    prevStopPossession = stopPossession;
                }
                if (stopPossession) {
                    this.setUsingPlayerUUID(null);
                }
                if (usingPlayer.isShiftKeyDown()) {
                    stopPossession = true;
                }
            }
        }
    }

    public Vec3 getDeltaMovement() {
        return Vec3.ZERO;
    }

    public void setDeltaMovement(Vec3 vec3) {
    }

    public void handleCameraServerSide(Entity usingPlayer, boolean turnOn) {
        if (usingPlayer.level().equals(this.level())) {
            // Include entity spawn data so client can create the entity if it doesn't exist
            // This is necessary when viewing from far away (unloaded chunks)
            AlexsCaves.sendMSGToAll(new BeholderSyncMessage(
                this.getId(), 
                turnOn,
                this.getX(),
                this.getY(), 
                this.getZ(),
                this.getYRot(),
                this.getXRot(),
                this.getUsingPlayerUUID()
            ));
            if (turnOn) {
                this.level().broadcastEntityEvent(this, (byte) 77);
            } else {
                this.level().broadcastEntityEvent(this, (byte) 78);
                stopShowingEntities();
                if (usingPlayer instanceof ServerPlayer serverPlayer) {
                    resendChunksAround(serverPlayer);
                }
            }
            if(turnOn){
                hasTakenFullControlOfCamera = true;
            }
        } else {
            this.discard();
        }
    }

    public void remove(Entity.RemovalReason removalReason) {
        if (level() instanceof ServerLevel serverLevel) {
            chunkTickets.release(serverLevel, getUUID());
            stopShowingEntities();
        }
        this.level().broadcastEntityEvent(this, (byte) 78);
        super.remove(removalReason);
    }

    public void handleEntityEvent(byte b) {
        if (b == 77 || b == 78) {
            Entity usingPlayer = getUsingPlayer();
            if (usingPlayer instanceof Player player) {
                if (b == 77) {
                    player.playSound(ACSoundRegistry.BEHOLDER_ENTER.get());
                    AlexsCaves.PROXY.setRenderViewEntity(player, this);
                } else {
                    player.playSound(ACSoundRegistry.BEHOLDER_EXIT.get());
                    AlexsCaves.PROXY.resetRenderViewEntity(player);
                }
            }
        } else {
            super.handleEntityEvent(b);
        }
    }

    @Override
    protected void readAdditionalSaveData(ValueInput tag) {
        if (tag.read("UsingPlayerUUID", UUIDUtil.CODEC).isPresent()) {
            this.setUsingPlayerUUID(tag.read("UsingPlayerUUID", UUIDUtil.CODEC).orElseThrow());
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput tag) {
        UUID uuid1 = getUsingPlayerUUID();
        if (uuid1 != null) {
            tag.store("UsingPlayerUUID", UUIDUtil.CODEC, uuid1);
        }
    }

    public void setUsingPlayerUUID(UUID uuid) {
        this.entityData.set(USING_PLAYER_ID, Optional.ofNullable(uuid));
    }

    public UUID getUsingPlayerUUID() {
        return this.entityData.get(USING_PLAYER_ID).orElse(null);
    }

    public Entity getUsingPlayer() {
        UUID id = getUsingPlayerUUID();
        if (id == null) {
            return null;
        } else {
            if (level().isClientSide()) {
                return level().getPlayerByUUID(id);
            } else {
                return level().getServer().getPlayerList().getPlayer(id);
            }
        }
    }

    public float getYRot() {
        return this.entityData.get(Y_ROT);
    }

    public float getXRot() {
        return this.entityData.get(X_ROT);
    }

    public float getViewXRot(float f) {
        return f == 1.0F ? this.getXRot() : Mth.lerp(f, this.prevEyeXRot, this.getXRot());
    }

    public float getViewYRot(float f) {
        return f == 1.0F ? this.getYRot() : Mth.lerp(f, this.prevEyeYRot, this.getYRot());
    }

    public void setEyeYRot(float f) {
        this.entityData.set(Y_ROT, f);
    }

    public void setEyeXRot(float f) {
        this.entityData.set(X_ROT, f);
    }

    public void onPossessionKeyPacket(Entity keyPresser, int type) {
        Entity possessed = this.getUsingPlayer();
        if (possessed != null && possessed.equals(keyPresser)) {
            stopPossession = true;
        }
    }

    /** The chunks shown through the eye took the place of some of the chunks around the player. */
    private static void resendChunksAround(ServerPlayer player) {
        player.getChunkTrackingView().forEach(chunkPos -> {
            LevelChunk chunk = player.level().getChunkSource().getChunkNow(chunkPos.x(), chunkPos.z());
            if (chunk != null) {
                player.connection.chunkSender.markChunkPendingToSend(chunk);
            }
        });
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    private void loadChunksAround(ServerLevel level, ServerPlayer player) {
        chunkTickets.acquire(level, getUUID(), player.chunkPosition());
        ChunkPos chunkPos = chunkPosition();
        int dist = Math.max(LOAD_CHUNK_DISTANCE, level.getServer().getPlayerList().getViewDistance() / 2);
        for (int i = -dist; i <= dist; i++) {
            for (int j = -dist; j <= dist; j++) {
                ChunkPos chunk = new ChunkPos(chunkPos.x() + i, chunkPos.z() + j);
                chunkTickets.acquire(level, getUUID(), chunk);
                player.connection.send(new ClientboundLevelChunkWithLightPacket(
                        level.getChunk(chunk.x(), chunk.z()), level.getLightEngine(), null, null));
            }
        }
        watcher = player;
        WATCHED_AREAS.put(player.getId(), new WatchedArea(level.dimension(), chunkPos, dist));
        level.getChunkSource().move(player);
    }

    private void stopShowingEntities() {
        if (watcher != null) {
            WATCHED_AREAS.remove(watcher.getId());
            watcher = null;
            if (getUsingPlayer() instanceof ServerPlayer player && player.level() instanceof ServerLevel playerLevel) {
                playerLevel.getChunkSource().move(player);
            }
        }
    }

    /** Entities are tracked around the body of the player, this adds the ones around the eye it looks through. */
    public static boolean isShowingEntity(ServerPlayer player, Entity entity) {
        // the eye itself is created on the client by BeholderSyncMessage
        if (WATCHED_AREAS.isEmpty() || entity instanceof BeholderEyeEntity) {
            return false;
        }
        WatchedArea area = WATCHED_AREAS.get(player.getId());
        return area != null && area.contains(entity) && entity.broadcastToPlayer(player);
    }

    private record WatchedArea(ResourceKey<Level> dimension, ChunkPos center, int distance) {
        private boolean contains(Entity entity) {
            return entity.level().dimension() == dimension && center.getChessboardDistance(entity.chunkPosition()) <= distance;
        }
    }

    @Override
    public float getPossessionStrength(float partialTicks) {
        float age = tickCount + partialTicks;
        if (age > 10) {
            return 0.0F;
        } else {
            float j = age / 10F;
            return 1F - j;
        }
    }

    @Override
    public boolean instant() {
        return true;
    }

    @Override
    public boolean isPossessionBreakable() {
        return true;
    }

    public void setOldRots() {
        prevEyeYRot = getYRot();
        prevEyeXRot = getXRot();
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isInvulnerableToBase(source)) {
            this.markHurt();
        }
        return false;
    }
}
