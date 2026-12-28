package com.github.alexmodguy.alexscaves.server.entity.item;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.util.AlexsCavesBoat;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

public class AlexsCavesChestBoatEntity extends ChestBoat implements AlexsCavesBoat {

    private static final EntityDataAccessor<Integer> DATA_ID_AC_BOAT_TYPE = SynchedEntityData.defineId(AlexsCavesChestBoatEntity.class, EntityDataSerializers.INT);
    private double lastYd;

    public AlexsCavesChestBoatEntity(EntityType type, Level level) {
        this(type, level, new DropItem());
    }

    private AlexsCavesChestBoatEntity(EntityType type, Level level, DropItem dropItem) {
        super(type, level, dropItem);
        dropItem.boat = this;
        this.blocksBuilding = true;
    }

    // the drop item depends on synched data, and the super constructor cannot capture "this"
    private static class DropItem implements Supplier<Item> {
        private AlexsCavesChestBoatEntity boat;

        @Override
        public Item get() {
            return boat.getACBoatType().getChestDropSupplier().get();
        }
    }

    public AlexsCavesChestBoatEntity(Level level, double x, double y, double z) {
        this(ACEntityRegistry.CHEST_BOAT.get(), level);
        this.setPos(x, y, z);
        this.xo = x;
        this.yo = y;
        this.zo = z;
    }

    public AlexsCavesChestBoatEntity(Level level, Vec3 location, AlexsCavesBoat.Type type) {
        this(level, location.x, location.y, location.z);
        this.setACBoatType(type);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ID_AC_BOAT_TYPE, 0);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putString("ACBoatType", getACBoatType().getName());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput nbt) {
        super.readAdditionalSaveData(nbt);
        nbt.getString("ACBoatType").ifPresent(name -> this.entityData.set(DATA_ID_AC_BOAT_TYPE, AlexsCavesBoat.Type.byName(name).ordinal()));
    }

    @Override
    protected void checkFallDamage(double y, boolean onGroundIn, BlockState state, BlockPos pos) {
        this.lastYd = this.getDeltaMovement().y;
        if (!this.isPassenger()) {
            if (onGroundIn) {
                if (this.fallDistance > 3.0D) {
                    if (!this.onGround()) {
                        this.resetFallDistance();
                        return;
                    }

                    this.causeFallDamage(this.fallDistance, 1.0F, this.damageSources().fall());
                    if (!this.level().isClientSide() && !this.isRemoved()) {
                        ServerLevel serverLevel = (ServerLevel) this.level();
                        this.kill(serverLevel);
                        if (serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)) {
                            for (int i = 0; i < 3; ++i) {
                                this.spawnAtLocation(serverLevel, this.getACBoatType().getPlankSupplier().get());
                            }

                            for (int j = 0; j < 2; ++j) {
                                this.spawnAtLocation(serverLevel, Items.STICK);
                            }
                        }
                    }
                }

                this.resetFallDistance();
            }
        }
    }

    public void setACBoatType(AlexsCavesBoat.Type type) {
        this.entityData.set(DATA_ID_AC_BOAT_TYPE, type.ordinal());
    }

    public AlexsCavesBoat.Type getACBoatType() {
        return AlexsCavesBoat.Type.byId(this.entityData.get(DATA_ID_AC_BOAT_TYPE));
    }

}
