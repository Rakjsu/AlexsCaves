package com.github.alexmodguy.alexscaves.server.entity.item;

import com.github.alexmodguy.alexscaves.server.entity.ACEntityDataRegistry;
import javax.annotation.Nullable;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.entity.util.MovingBlockData;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.ArrayList;
import java.util.List;

public abstract class AbstractMovingBlockEntity extends Entity {
    private static final EntityDataAccessor<CompoundTag> BLOCK_DATA_TAG = SynchedEntityData.defineId(AbstractMovingBlockEntity.class, ACEntityDataRegistry.COMPOUND_TAG);
    private List<MovingBlockData> data;
    private VoxelShape relativeShape = null;
    private int failedPlacements = 0;
    private static final int MAX_FAILED_PLACEMENTS = 20;
    private int placementCooldown = 40;
    private static boolean destroyErrorMessage;

    public AbstractMovingBlockEntity(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    public void onSyncedDataUpdated(EntityDataAccessor<?> entityDataAccessor) {
        super.onSyncedDataUpdated(entityDataAccessor);
        if (BLOCK_DATA_TAG.equals(entityDataAccessor)) {
            data = buildDataFromTrackerTag();
            relativeShape = null;
            this.setBoundingBox(this.makeBoundingBox());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BLOCK_DATA_TAG, new CompoundTag());
    }

    public void tick() {
        super.tick();
        if (this.movesEntities() && this.getDeltaMovement().length() > 0) {
            moveEntitiesOnTop();
        }
        this.move(MoverType.SELF, this.getDeltaMovement());
        if (!level().isClientSide() && canBePlaced()) {
            if (placementCooldown > 0) {
                placementCooldown--;
            } else {
                boolean clearance = true;
                BlockPos pos = BlockPos.containing(this.getX(), this.getY(), this.getZ());
                for (MovingBlockData dataBlock : this.getData()) {
                    BlockPos set = pos.offset(dataBlock.getOffset());
                    BlockState at = level().getBlockState(set);
                    if (at.isAir()) {
                        continue;
                    } else if (at.canBeReplaced()) {
                        level().destroyBlock(set, true);
                        continue;
                    }
                    clearance = false;
                }
                List<BlockPos> targets = clearance ? null : ++failedPlacements > MAX_FAILED_PLACEMENTS ? findFreeSpots(pos) : null;
                if (clearance || targets != null) {
                    for (int i = 0; i < this.getData().size(); i++) {
                        MovingBlockData dataBlock = this.getData().get(i);
                        BlockPos set = clearance ? pos.offset(dataBlock.getOffset()) : targets.get(i);
                        level().setBlockAndUpdate(set, dataBlock.getState());
                        if (dataBlock.blockData != null && dataBlock.getState().hasBlockEntity()) {
                            BlockEntity blockentity = this.level().getBlockEntity(set);
                            if (blockentity != null) {
                                CompoundTag compoundtag = blockentity.saveWithoutMetadata(level().registryAccess());
                                for (String s : dataBlock.blockData.keySet()) {
                                    compoundtag.put(s, dataBlock.blockData.get(s).copy());
                                }
                                try {
                                    blockentity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level().registryAccess(), compoundtag));
                                } catch (Exception exception) {
                                }
                                blockentity.setChanged();
                            }
                        }
                    }
                    updatePlacedShapes(pos, targets);
                    // block changes are only sent next tick, without this the blocks vanish for a moment
                    for (int i = 0; i < this.getData().size(); i++) {
                        BlockPos set = targets == null ? pos.offset(this.getData().get(i).getOffset()) : targets.get(i);
                        ((ServerLevel) level()).getChunkSource().sendToTrackingPlayers(this, new ClientboundBlockUpdatePacket(level(), set));
                    }
                    this.remove(RemovalReason.KILLED);

                } else {
                    placementCooldown = 5 + random.nextInt(10);
                }
            }
        }
        this.setDeltaMovement(this.getDeltaMovement().scale(0.98D));
    }

    /** The states are the ones saved when lifted: recalculate connections, support and redstone power once all blocks are in. */
    private void updatePlacedShapes(BlockPos pos, List<BlockPos> targets) {
        for (int i = 0; i < this.getData().size(); i++) {
            BlockPos set = targets == null ? pos.offset(this.getData().get(i).getOffset()) : targets.get(i);
            BlockState state = level().getBlockState(set);
            Block.updateOrDestroy(state, Block.updateFromNeighbourShapes(state, level(), set), level(), set, 3);
            level().neighborChanged(set, level().getBlockState(set).getBlock(), null);
        }
    }

    /** Something occupies the spot where a block should settle: use the closest free one so it does not float around as a ghost forever. */
    private List<BlockPos> findFreeSpots(BlockPos pos) {
        List<BlockPos> spots = new ArrayList<>();
        for (MovingBlockData dataBlock : this.getData()) {
            BlockPos wanted = pos.offset(dataBlock.getOffset());
            BlockPos free = null;
            for (BlockPos check : BlockPos.withinBoxByManhattanDistance(wanted, 8, 8, 8)) {
                if (!spots.contains(check) && level().isInWorldBounds(check) && level().getBlockState(check).isAir()) {
                    free = check.immutable();
                    break;
                }
            }
            if (free == null) {
                return null;
            }
            spots.add(free);
        }
        return spots;
    }

    public boolean canBePlaced() {
        return true;
    }

    public abstract boolean movesEntities();

    public void moveEntitiesOnTop() {
        for (Entity entity : this.level().getEntities(this, this.getBoundingBox().inflate(0F, 0.01F, 0F), EntitySelector.NO_SPECTATORS.and((entity) -> {
            return !entity.isPassengerOfSameVehicle(this);
        }))) {
            if (!entity.noPhysics && !(entity instanceof MovingMetalBlockEntity)) {
                double gravity = entity.isNoGravity() ? 0 : 0.08D;
                if (entity instanceof LivingEntity living) {
                    AttributeInstance attribute = living.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY);
                    if (attribute != null) {
                        gravity = attribute.getValue();
                    }
                }
                float f2 = 1.0F;
                entity.move(MoverType.SHULKER, new Vec3((double) (f2 * (float) this.getDeltaMovement().x), (double) (f2 * (float) this.getDeltaMovement().y), (double) (f2 * (float) this.getDeltaMovement().z)));
                if(this.getDeltaMovement().y >= 0){
                    entity.setDeltaMovement(entity.getDeltaMovement().add(0, gravity, 0));
                }
            }
        }
    }

    protected void createBlockDropAt(BlockPos crushPos, BlockState state, CompoundTag blockData) {
        if(this.level() instanceof ServerLevel serverLevel){
            LootParams.Builder lootparams$builder = (new LootParams.Builder(serverLevel)).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(crushPos)).withParameter(LootContextParams.TOOL, ItemStack.EMPTY);
            try{
                List<ItemStack> drops = state.getDrops(lootparams$builder);
                for(ItemStack drop : drops){
                    Block.popResource(serverLevel, crushPos, drop);
                }
                state.spawnAfterBreak(serverLevel, crushPos, ItemStack.EMPTY, true, null);
            }catch (Exception e){
                if(!destroyErrorMessage){
                    destroyErrorMessage = true;
                    AlexsCaves.LOGGER.warn("Stopped crash when trying to destroy fake block entity for {}", state.getBlock());
                }
            }
        }
    }


    protected Entity.MovementEmission getMovementEmission() {
        return Entity.MovementEmission.NONE;
    }

    public boolean isAttackable() {
        return false;
    }

    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound) {
        compound.read("BlockDataContainer", CompoundTag.CODEC).ifPresent(this::setAllBlockData);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compound) {
        if (this.getAllBlockData() != null) {
            compound.store("BlockDataContainer", CompoundTag.CODEC, this.getAllBlockData());
        }
    }

    private List<MovingBlockData> buildDataFromTrackerTag() {
        List<MovingBlockData> list = new ArrayList<>();
        CompoundTag data = getAllBlockData();
        if (data.contains("BlockData")) {
            ListTag listTag = data.getListOrEmpty("BlockData");
            for (int i = 0; i < listTag.size(); ++i) {
                CompoundTag innerTag = listTag.getCompoundOrEmpty(i);
                list.add(new MovingBlockData(level(), innerTag));
            }
        }
        return list;
    }


    public void setPlacementCooldown(int cooldown) {
        placementCooldown = cooldown;
        failedPlacements = 0;
    }

    public CompoundTag getAllBlockData() {
        return this.entityData.get(BLOCK_DATA_TAG);
    }

    public void setAllBlockData(CompoundTag tag) {
        this.entityData.set(BLOCK_DATA_TAG, tag);
    }

    public List<MovingBlockData> getData() {
        if (data == null) {
            data = buildDataFromTrackerTag();
            relativeShape = null;
        }
        return data;
    }

    public VoxelShape getShape() {
        return getShapeAt(this.position());
    }

    private VoxelShape getShapeAt(Vec3 position) {
        if (relativeShape == null) {
            VoxelShape building = Shapes.block();
            if (data != null) {
                for (MovingBlockData data : this.data) {
                    building = Shapes.joinUnoptimized(building, data.getShape().move(data.getOffset().getX(), data.getOffset().getY(), data.getOffset().getZ()), BooleanOp.OR);
                }
            }
            // optimizing once at the end: doing it on every join is close to cubic for a whole tree
            relativeShape = building.optimize();
        }
        return relativeShape.move(position.x - 0.5F, position.y - 0.5F, position.z - 0.5F);
    }

    @Override
    protected AABB makeBoundingBox(Vec3 position) {
        List<AABB> aabbs = getShapeAt(position).toAabbs();
        AABB minMax = new AABB(position.x - 0.5F, position.y - 0.5F, position.z - 0.5F, position.x + 0.5F, position.y + 0.5F, position.z + 0.5F);
        for (AABB aabb : aabbs) {
            minMax = minMax.minmax(aabb);
        }
        return minMax;
    }

    @Override
    public Vec3 getLightProbePosition(float f) {
        return this.getPosition(f);
    }


    public static CompoundTag createTagFromData(List<MovingBlockData> blocks) {
        CompoundTag tag = new CompoundTag();
        ListTag listTag = new ListTag();
        for (MovingBlockData data : blocks) {
            listTag.add(data.toTag());
        }
        tag.put("BlockData", listTag);
        return tag;
    }

    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (!this.isInvulnerableToBase(source)) {
            this.markHurt();
        }
        return false;
    }
}
