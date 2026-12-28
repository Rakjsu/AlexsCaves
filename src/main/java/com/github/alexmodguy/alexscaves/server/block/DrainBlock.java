package com.github.alexmodguy.alexscaves.server.block;

import net.minecraft.world.level.redstone.Orientation;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.message.WorldEventMessage;
import com.github.alexmodguy.alexscaves.server.misc.ACMath;
import com.github.alexmodguy.alexscaves.server.misc.ACTagRegistry;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import com.mojang.datafixers.util.Pair;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.fluids.FluidType;

import java.util.List;
import java.util.Queue;
import java.util.Set;

public class DrainBlock extends TransparentBlock {
    public static final BooleanProperty OPEN = BooleanProperty.create("open");
    private static final int MAXIMUM_BLOCKS_DRAINED = 64;
    public static final int MAX_FLUID_SPREAD = 10;
    private static final Direction[] DRAIN_DIRECTIONS = ACMath.HORIZONTAL_DIRECTIONS;
    private static final Direction[] FIND_WATER_DIRECTIONS = new Direction[]{Direction.UP, Direction.EAST, Direction.NORTH, Direction.WEST, Direction.SOUTH};
    private static final Direction[] FILL_DIRECTIONS = new Direction[]{Direction.DOWN, Direction.EAST, Direction.NORTH, Direction.WEST, Direction.SOUTH};
    private static final int DRAIN_TIME = 20;

    public DrainBlock() {
        super(Properties.of().setId(ACBlockRegistry.registeringId).mapColor(MapColor.METAL).pushReaction(PushReaction.IGNORE_ENTITY).noOcclusion().requiresCorrectToolForDrops().strength(5F, 15.0F).sound(SoundType.METAL));
        this.registerDefaultState(this.defaultBlockState().setValue(OPEN, Boolean.valueOf(false)));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> blockStateBuilder) {
        blockStateBuilder.add(OPEN);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(OPEN, Boolean.valueOf(context.getLevel().hasNeighborSignal(context.getClickedPos())));
    }

    public void neighborChanged(BlockState state, Level worldIn, BlockPos pos, Block blockIn, @javax.annotation.Nullable Orientation fromPos, boolean isMoving) {
        if (!worldIn.isClientSide()) {
            this.updateState(state, worldIn, pos, blockIn);
        }
    }

    public void tick(BlockState state, ServerLevel worldIn, BlockPos pos, RandomSource rand) {
        if (!worldIn.isClientSide()) {
            this.updateState(state, worldIn, pos, state.getBlock());

            if (state.getValue(OPEN)) {
                drainLogic(state, worldIn, pos);
            }
        }
    }

    public void drainLogic(BlockState state, Level worldIn, BlockPos pos) {
        BlockPos above = pos.above();
        if (!worldIn.getFluidState(above).isEmpty() && (worldIn.isEmptyBlock(pos.below()) || !worldIn.getFluidState(pos.below()).isEmpty())) {
            BlockPos.MutableBlockPos highestWaterMutable = new BlockPos.MutableBlockPos();
            highestWaterMutable.set(pos);
            highestWaterMutable.move(0, 1, 0);
            while (!worldIn.getFluidState(highestWaterMutable).isEmpty() && highestWaterMutable.getY() < (worldIn.getMaxY() + 1)) {
                highestWaterMutable.move(0, 1, 0);
            }
            highestWaterMutable.move(0, -1, 0);
            BlockPos highestWater = findHighestWater(worldIn, highestWaterMutable.immutable());
            FluidState copyState = worldIn.getFluidState(highestWater);
            if (!copyState.isEmpty()) {
                int count = removeWaterBreadthFirstSearch(worldIn, highestWater);
                if(count > 0){
                    AlexsCaves.sendMSGToAll(new WorldEventMessage(3, pos.getX(), pos.getY(), pos.getZ()));
                }
                BlockPos.MutableBlockPos lowestAir = new BlockPos.MutableBlockPos();
                lowestAir.set(pos);
                lowestAir.move(0, -1, 0);
                while ((!worldIn.getFluidState(lowestAir).isEmpty() || worldIn.isEmptyBlock(lowestAir)) && lowestAir.getY() > worldIn.getMinY()) {
                    lowestAir.move(0, -1, 0);
                }
                lowestAir.move(0, 1, 0);
                BlockPos lowest = lowestAir.immutable();
                BlockState fullBlock = copyState.getType() instanceof FlowingFluid flowing ? flowing.getSource(false).createLegacyBlock() : copyState.createLegacyBlock();
                boolean flag = false;
                for (int i = 0; i < count; i++) {
                    List<BlockPos> ignoredPoses = Lists.newArrayList();
                    BlockPos setPos = getFirstEmptyNeighborPosition(worldIn, lowest, copyState.getFluidType(), 0, ignoredPoses);
                    if (setPos == null) {
                        lowest = lowest.above();
                        if (lowest.getY() >= pos.getY()) {
                            break;
                        }
                        i--;
                    } else {
                        worldIn.setBlockAndUpdate(setPos, fullBlock);
                        flag = true;
                    }
                }
                if(flag){
                    AlexsCaves.sendMSGToAll(new WorldEventMessage(4, pos.getX(), pos.getY(), pos.getZ()));
                }
            }
            worldIn.scheduleTick(pos, this, DRAIN_TIME);
        }
    }

    public void updateState(BlockState state, Level worldIn, BlockPos pos, Block blockIn) {
        boolean flag = state.getValue(OPEN);
        boolean flag1 = worldIn.hasNeighborSignal(pos);
        if (flag1 != flag) {
            worldIn.setBlock(pos, state.setValue(OPEN, Boolean.valueOf(flag1)), 3);
            worldIn.updateNeighborsAt(pos.below(), this);
            worldIn.scheduleTick(pos, this, DRAIN_TIME);
        }
    }

    private BlockPos findHighestWater(Level level, BlockPos pos) {
        BlockPos highest = pos;
        Queue<Pair<BlockPos, Integer>> queue = Lists.newLinkedList();
        queue.add(new Pair<>(pos, 0));
        int i = 0;
        int maxDist = 5;
        while (!queue.isEmpty()) {
            Pair<BlockPos, Integer> tuple = queue.poll();
            BlockPos blockpos = tuple.getFirst();
            if (blockpos.getY() > highest.getY()) {
                highest = blockpos;
            }
            int j = tuple.getSecond();
            for (Direction direction : FIND_WATER_DIRECTIONS) {
                BlockPos blockpos1 = blockpos.relative(direction);
                BlockState blockstate = level.getBlockState(blockpos1);
                if (!blockstate.getFluidState().isEmpty() && !(blockstate.getBlock() instanceof SimpleWaterloggedBlock)) {
                    ++i;
                    if (j < maxDist) {
                        queue.add(new Pair<>(blockpos1, j + 1));
                    }
                }
            }
            if (i > 10024) {
                break;
            }
        }
        return highest;
    }

    private BlockPos getFirstEmptyNeighborPosition(Level level, BlockPos pos, FluidType ourType, int tries, List<BlockPos> ignoredPoses) {
        if (tries < 20 && !ignoredPoses.contains(pos)) {
            ignoredPoses.add(pos);
            if (canMergeWith(level, pos)) {
                return pos;
            }
            for (Direction direction : FILL_DIRECTIONS) {
                BlockPos pos1 = pos.relative(direction);
                if (canMergeWith(level, pos1)) {
                    return pos1;
                } else if (level.getFluidState(pos1).getFluidType() == ourType) {
                    BlockPos pos2 = getFirstEmptyNeighborPosition(level, pos1, ourType, tries + 1, ignoredPoses);
                    if (pos2 != null) {
                        return pos2;
                    }
                }
                ignoredPoses.add(pos1);
            }
        }
        return null;
    }

    private boolean canMergeWith(Level level, BlockPos pos) {
        return level.getBlockState(pos).isAir() && level.getFluidState(pos).isEmpty() || !level.getFluidState(pos).isEmpty() && !level.getFluidState(pos).isSource();
    }

    // counts only the sources taken, since each one is placed back below as a source
    private int removeWaterBreadthFirstSearch(Level level, BlockPos pos) {
        Queue<Pair<BlockPos, Integer>> queue = Lists.newLinkedList();
        queue.add(new Pair<>(pos, 0));
        Set<BlockPos> visited = Sets.newHashSet(pos);
        int i = 0;
        int sources = 0;
        FluidType fluidType = level.getFluidState(pos).getFluidType();
        while (!queue.isEmpty()) {
            Pair<BlockPos, Integer> tuple = queue.poll();
            BlockPos blockpos = tuple.getFirst();
            BlockState state = level.getBlockState(blockpos);
            int j = tuple.getSecond();
            // only the start is still wet when polled, neighbors are emptied as they are found
            if (!state.getFluidState().isEmpty()) {
                sources += removeFluid(level, blockpos, state);
            }
            for (Direction direction : DRAIN_DIRECTIONS) {
                BlockPos blockpos1 = blockpos.relative(direction);
                BlockState blockstate = level.getBlockState(blockpos1);
                FluidState fluidstate = level.getFluidState(blockpos1);
                if (!fluidstate.isEmpty() && fluidstate.getFluidType() != fluidType) {
                    continue;
                }
                boolean breaks = blockstate.is(ACTagRegistry.DRAIN_BREAKS);
                if (!breaks && (fluidstate.isEmpty() || !(blockstate.getBlock() instanceof BucketPickup)) || !visited.add(blockpos1)) {
                    continue;
                }
                if (breaks) {
                    BlockEntity blockentity = blockstate.hasBlockEntity() ? level.getBlockEntity(blockpos1) : null;
                    dropResources(blockstate, level, blockpos1, blockentity);
                    if (fluidstate.isSource()) {
                        sources++;
                    }
                    level.setBlockAndUpdate(blockpos1, Blocks.AIR.defaultBlockState());
                } else {
                    sources += removeFluid(level, blockpos1, blockstate);
                }
                ++i;
                if (j < MAX_FLUID_SPREAD) {
                    queue.add(new Pair<>(blockpos1, j + 1));
                }
            }
            if (i > MAXIMUM_BLOCKS_DRAINED) {
                break;
            }
        }
        return sources;
    }

    private int removeFluid(Level level, BlockPos pos, BlockState state) {
        int source = state.getFluidState().isSource() ? 1 : 0;
        if (state.getBlock() instanceof SimpleWaterloggedBlock && state.hasProperty(BlockStateProperties.WATERLOGGED)) {
            level.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.WATERLOGGED, false));
        } else if (state.getBlock() instanceof BucketPickup bucketPickup && source == 1) {
            bucketPickup.pickupBlock(null, level, pos, state);
        } else {
            // flowing fluid cannot be picked up
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
        return source;
    }


    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

}
