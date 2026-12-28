package com.github.alexmodguy.alexscaves.server.entity.item;

import net.minecraft.world.level.ServerExplosion;
import com.mojang.serialization.Codec;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.TremorzillaEggBlock;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.living.RaycatEntity;
import com.github.alexmodguy.alexscaves.server.entity.living.TremorzillaEntity;
import com.github.alexmodguy.alexscaves.server.misc.ACDamageTypes;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import com.github.alexmodguy.alexscaves.server.potion.ACEffectRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class NuclearExplosionEntity extends Entity {

    public static final TicketController TICKET_CONTROLLER = new TicketController(
            Identifier.fromNamespaceAndPath(AlexsCaves.MODID, "nuclear_explosion"), TransientChunkTickets::clearLegacyTickets);

    private static final int TREMORZILLA_EGG_HATCH_RADIUS = 36;
    private static final int REMOVE_FLUID_QUIETLY = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private boolean spawnedParticle = false;
    private boolean hatchedTremorzillaEggs = false;
    private boolean askedToExplode = false;
    private Stack<BlockPos> destroyingChunks = new Stack<>();
    // after the crater is carved, one more pass removes the liquid that ran back into it
    private boolean removingLeftoverFluid = false;
    private final List<BlockPos> shoreline = new ArrayList<>();
    private static final EntityDataAccessor<Float> SIZE = SynchedEntityData.defineId(NuclearExplosionEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> NO_GRIEFING = SynchedEntityData.defineId(NuclearExplosionEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> INTENTIONAL_GAME_DESIGN = SynchedEntityData.defineId(NuclearExplosionEntity.class, EntityDataSerializers.BOOLEAN);
    private final TransientChunkTickets chunkTickets = new TransientChunkTickets();

    private Explosion dummyExplosion;

    public NuclearExplosionEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public void tick() {
        super.tick();
        int chunksAffected = getChunksAffected();
        int radius = chunksAffected * 15;
        if (!spawnedParticle) {
            spawnedParticle = true;
            int particleY = (int) Math.ceil(this.getY());
            while (particleY > level().getMinY() && particleY > this.getY() - radius / 2F && isDestroyable(level().getBlockState(BlockPos.containing(this.getX(), particleY, this.getZ())))) {
                particleY--;
            }
            level().addAlwaysVisibleParticle(ACParticleRegistry.MUSHROOM_CLOUD.get(), true, this.getX(), particleY + 2, this.getZ(), this.getSize(), isIntentionalGameDesign() ? 1.0F : 0.0F, 0);
        }
        if (askedToExplode && !isNoGriefing() && AlexsCaves.COMMON_CONFIG.nukeMaxBlockExplosionResistance.get() > 0 && level() instanceof ServerLevel serverLevel) {
            holdFluids(serverLevel, chunksAffected);
        }
        if (removingLeftoverFluid) {
            for (int i = Math.min(destroyingChunks.size(), 3); i > 0; i--) {
                removeLeftoverFluid(radius);
            }
            if (destroyingChunks.isEmpty()) {
                for (BlockPos pos : shoreline) {
                    Fluid fluid = level().getFluidState(pos).getType();
                    level().scheduleTick(pos, fluid, fluid.getTickDelay(level()));
                }
                this.remove(RemovalReason.DISCARDED);
            } else if (level() instanceof ServerLevel serverLevel) {
                serverLevel.resetEmptyTime();
            }
        } else if (tickCount > 40 && destroyingChunks.isEmpty()) {
            if (!level().isClientSide() && !isNoGriefing() && AlexsCaves.COMMON_CONFIG.nukeMaxBlockExplosionResistance.get() > 0) {
                removingLeftoverFluid = true;
                queueChunks(chunksAffected);
            } else {
                this.remove(RemovalReason.DISCARDED);
            }
        } else {
            if (!level().isClientSide() && !askedToExplode) {
                askedToExplode = true;
                // land protection cancels explosions through this event
                if (!isNoGriefing() && EventHooks.onExplosionStart(level(), new ServerExplosion((ServerLevel) level(), this, null, null, this.position(), 10.0F, false, Explosion.BlockInteraction.DESTROY))) {
                    setNoGriefing(true);
                }
            }
            if (!level().isClientSide() && !isNoGriefing()) {
                if (chunkTickets.isEmpty() && !this.isRemoved() && level() instanceof ServerLevel serverLevel) {
                    loadChunksAround(serverLevel);
                }
                if (!hatchedTremorzillaEggs) {
                    hatchedTremorzillaEggs = true;
                    hatchNearbyTremorzillaEggs();
                }
                if (destroyingChunks.isEmpty()) {
                    queueChunks(chunksAffected);
                } else {
                    int tickChunkCount = Math.min(destroyingChunks.size(), 3);
                    for (int i = 0; i < tickChunkCount; i++) {
                        removeChunk(radius);
                    }
                }
                // transient tickets are not forced chunks, so an empty dimension would stop ticking mid-explosion
                if (!destroyingChunks.isEmpty() && level() instanceof ServerLevel serverLevel) {
                    serverLevel.resetEmptyTime();
                }
            }
            AABB killBox = this.getBoundingBox().inflate(radius + radius * 0.5F, radius * 0.6, radius + radius * 0.5F);
            float flingStrength = getSize() * 0.33F;
            float maximumDistance = radius + radius * 0.5F + 1;
            for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, killBox)) {
                float dist = entity.distanceTo(this);
                float damage = calculateDamage(dist, maximumDistance);
                Vec3 vec3 = entity.position().subtract(this.position()).add(0, 0.3, 0).normalize();
                float playerFling = entity instanceof Player ? 0.5F * flingStrength : flingStrength;
                if (damage > 0) {
                    if (entity instanceof RaycatEntity) {
                        damage = 0;
                    } else if (entity.is(ACTagRegistry.RESISTS_RADIATION)) {
                        damage *= 0.25F;
                        playerFling *= 0.1F;
                        if(entity instanceof TremorzillaEntity){
                            playerFling = 0;
                            damage = 0;
                        }
                    }
                    if(damage > 0){
                        entity.hurt(isIntentionalGameDesign() ? ACDamageTypes.causeIntentionalGameDesign(level().registryAccess()) : ACDamageTypes.causeNukeDamage(level().registryAccess()), damage);
                    }
                }
                entity.setDeltaMovement(vec3.scale(damage * 0.1F * playerFling));
                if(!this.isIntentionalGameDesign()){
                    entity.addEffect(new MobEffectInstance(ACEffectRegistry.IRRADIATED, 48000, getSize() <= 1.5F ? 1 : 2, false, false, true));
                }
            }
        }
    }

    @Override
    public void remove(Entity.RemovalReason removalReason) {
        if (level() instanceof ServerLevel serverLevel) {
            chunkTickets.release(serverLevel, getUUID());
        }
        super.remove(removalReason);
    }


    private int getChunksAffected() {
        return (int) Math.ceil(this.getSize());
    }

    private void loadChunksAround(ServerLevel serverLevel) {
        ChunkPos chunkPos = chunkPosition();
        int dist = Math.max(getChunksAffected(), serverLevel.getServer().getPlayerList().getViewDistance() / 2);
        for (int i = -dist; i <= dist; i++) {
            for (int j = -dist; j <= dist; j++) {
                chunkTickets.acquire(serverLevel, getUUID(), new ChunkPos(chunkPos.x() + i, chunkPos.z() + j));
            }
        }
    }

    private float calculateDamage(float dist, float max) {
        float revert = (max - dist) / max;
        float baseDmg = this.getSize() <= 1.5F ? 100 : 100 + (this.getSize() - 1.5F) * 400;
        return revert * baseDmg;
    }

    private void queueChunks(int chunks) {
        BlockPos center = this.blockPosition();
        for (int i = -chunks; i <= chunks; i++) {
            for (int j = -chunks; j <= chunks; j++) {
                for (int k = -chunks; k <= chunks; k++) {
                    destroyingChunks.push(center.offset(i * 16, j * 16, k * 16));
                }
            }
        }
        destroyingChunks.sort((blockPos1, blockPos2) -> Double.compare(blockPos2.distManhattan(this.blockPosition()), blockPos1.distManhattan(this.blockPosition())));
    }

    /** The crater takes many ticks to carve: until it is done, liquid must not run into the carved part. */
    private void holdFluids(ServerLevel serverLevel, int chunks) {
        BlockPos center = this.blockPosition();
        int reach = chunks * 16;
        serverLevel.getFluidTicks().clearArea(BoundingBox.fromCorners(center.offset(-reach, -reach, -reach), center.offset(reach + 15, reach + 15, reach + 15)));
    }

    private double getTargetRadiusSqr(BlockPos pos, int radius) {
        float widthSimplexNoise1 = (ACMath.sampleNoise3D(pos.getX(), pos.getY(), pos.getZ(), radius) - 0.5F) * 0.45F + 0.55F;
        double yDist = ACMath.smin(0.6F - Math.abs(this.blockPosition().getY() - pos.getY()) / (float) radius, 0.6F, 0.2F);
        return yDist * (radius + widthSimplexNoise1 * radius) * radius;
    }

    private double getDistanceToCenterSqr(BlockPos pos) {
        return pos.distToLowCornerSqr(this.blockPosition().getX(), pos.getY() - 1, this.blockPosition().getZ());
    }

    private void removeLeftoverFluid(int radius) {
        BlockPos chunkCorner = destroyingChunks.pop();
        BlockPos.MutableBlockPos carve = new BlockPos.MutableBlockPos();
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 15; y >= 0; y--) {
                    carve.set(chunkCorner.getX() + x, Math.clamp(chunkCorner.getY() + y, level().getMinY(), (level().getMaxY() + 1)), chunkCorner.getZ() + z);
                    double targetRadius = getTargetRadiusSqr(carve, radius);
                    double distToCenter = getDistanceToCenterSqr(carve);
                    if (distToCenter <= targetRadius) {
                        BlockState state = level().getBlockState(carve);
                        if (state.getBlock() instanceof LiquidBlock && isDestroyable(state)) {
                            level().setBlock(carve, Blocks.AIR.defaultBlockState(), REMOVE_FLUID_QUIETLY);
                        }
                    } else {
                        FluidState fluid = level().getFluidState(carve);
                        // woken once at the end, so the sea flows back in on its own and what was already running goes on
                        if (!fluid.isEmpty() && (!fluid.isSource() || distToCenter <= Mth.square(Math.sqrt(Math.max(targetRadius, 0)) + 2))) {
                            shoreline.add(carve.immutable());
                        }
                    }
                }
            }
        }
    }

    private void removeChunk(int radius) {
        BlockPos chunkCorner = destroyingChunks.pop();
        BlockPos.MutableBlockPos carve = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos carveBelow = new BlockPos.MutableBlockPos();
        carve.set(chunkCorner);
        carveBelow.set(chunkCorner);
        float itemDropModifier = 0.025F / Math.min(1, this.getSize());
        if (AlexsCaves.COMMON_CONFIG.nukeMaxBlockExplosionResistance.get() <= 0) {
            return;
        }
        if (dummyExplosion == null) {
            dummyExplosion = new ServerExplosion((ServerLevel) level(), null, null, null, this.position(), 10.0F, false, Explosion.BlockInteraction.KEEP);
        }
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                for (int y = 15; y >= 0; y--) {
                    boolean canSetToFire = false;
                    carve.set(chunkCorner.getX() + x, Math.clamp(chunkCorner.getY() + y, level().getMinY(), (level().getMaxY() + 1)), chunkCorner.getZ() + z);
                    if (getDistanceToCenterSqr(carve) <= getTargetRadiusSqr(carve, radius)) {
                        BlockState state = level().getBlockState(carve);
                        if ((!state.isAir() || !state.getFluidState().isEmpty()) && isDestroyable(state)) {
                            carveBelow.set(carve.getX(), carve.getY() - 1, carve.getZ());
                            canSetToFire = true;
                            if(state.is(ACBlockRegistry.TREMORZILLA_EGG.get()) && state.getBlock() instanceof TremorzillaEggBlock tremorzillaEggBlock){
                                tremorzillaEggBlock.spawnDinosaurs(level(), carve, state);
                            }else if (AlexsCaves.COMMON_CONFIG.nukesSpawnItemDrops.get() && random.nextFloat() < itemDropModifier && state.getFluidState().isEmpty()) {
                                level().destroyBlock(carve, true);
                            } else if (state.getBlock() instanceof LiquidBlock) {
                                // telling the neighbors would make the liquid around run into what is already carved
                                level().setBlock(carve, Blocks.AIR.defaultBlockState(), REMOVE_FLUID_QUIETLY);
                            } else {
                                state.onBlockExploded((ServerLevel) level(), carve, dummyExplosion);
                            }
                        }
                    }
                    if (canSetToFire && random.nextFloat() < 0.15 && !level().getBlockState(carveBelow).isAir() && level().getFluidState(carveBelow).isEmpty()) {
                        level().setBlockAndUpdate(carveBelow.above(), Blocks.FIRE.defaultBlockState());
                    }
                }
            }
        }
    }

    private boolean isDestroyable(BlockState state) {
        return (!state.is(ACTagRegistry.NUKE_PROOF) && state.getBlock().getExplosionResistance() < AlexsCaves.COMMON_CONFIG.nukeMaxBlockExplosionResistance.get()) || state.is(ACBlockRegistry.TREMORZILLA_EGG.get());
    }

    private void hatchNearbyTremorzillaEggs() {
        BlockPos center = this.blockPosition();
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        for (int x = -TREMORZILLA_EGG_HATCH_RADIUS; x <= TREMORZILLA_EGG_HATCH_RADIUS; x++) {
            for (int y = -TREMORZILLA_EGG_HATCH_RADIUS; y <= TREMORZILLA_EGG_HATCH_RADIUS; y++) {
                for (int z = -TREMORZILLA_EGG_HATCH_RADIUS; z <= TREMORZILLA_EGG_HATCH_RADIUS; z++) {
                    mutablePos.set(center.getX() + x, center.getY() + y, center.getZ() + z);
                    if (mutablePos.distSqr(center) <= TREMORZILLA_EGG_HATCH_RADIUS * TREMORZILLA_EGG_HATCH_RADIUS) {
                        BlockState state = level().getBlockState(mutablePos);
                        if (state.is(ACBlockRegistry.TREMORZILLA_EGG.get()) && state.getBlock() instanceof TremorzillaEggBlock tremorzillaEggBlock) {
                            tremorzillaEggBlock.spawnDinosaurs(level(), mutablePos.immutable(), state);
                            level().removeBlock(mutablePos, false);
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(SIZE, 1.0F);
        builder.define(NO_GRIEFING, false);
        builder.define(INTENTIONAL_GAME_DESIGN, false);
    }

    public float getSize() {
        return this.entityData.get(SIZE);
    }

    public void setSize(float f) {
        this.entityData.set(SIZE, f);
    }

    public boolean isNoGriefing() {
        return this.entityData.get(NO_GRIEFING);
    }

    public void setNoGriefing(boolean noGriefing) {
        this.entityData.set(NO_GRIEFING, noGriefing);
    }

    public boolean isIntentionalGameDesign() {
        return this.entityData.get(INTENTIONAL_GAME_DESIGN);
    }

    public void setIntentionalGameDesign(boolean intentionalGameDesign) {
        this.entityData.set(INTENTIONAL_GAME_DESIGN, intentionalGameDesign);
    }


    @Override
    protected void readAdditionalSaveData(ValueInput compoundTag) {
        // A restored explosion acquires its own tickets on its first tick.
        if (compoundTag.read("Size", Codec.FLOAT).isPresent()) {
            this.entityData.set(SIZE, compoundTag.getFloatOr("Size", 0.0F));
        }
        this.entityData.set(NO_GRIEFING, compoundTag.getBooleanOr("NoGriefing", false));
        this.entityData.set(INTENTIONAL_GAME_DESIGN, compoundTag.getBooleanOr("IntentionalGameDesign", false));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compoundTag) {
        compoundTag.putFloat("Size", this.entityData.get(SIZE));
        compoundTag.putBoolean("NoGriefing", this.entityData.get(NO_GRIEFING));
        compoundTag.putBoolean("IntentionalGameDesign", this.entityData.get(INTENTIONAL_GAME_DESIGN));
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isInvulnerableToBase(source)) {
            this.markHurt();
        }
        return false;
    }
}
