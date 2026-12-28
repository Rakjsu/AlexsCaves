package com.github.alexmodguy.alexscaves.server.entity.util;

import javax.annotation.Nullable;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import com.github.alexmodguy.alexscaves.AlexsCaves;
import com.github.alexmodguy.alexscaves.server.message.MultipartEntityMessage;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.entity.PartEntity;

public abstract class ACMultipartEntity<T extends Entity> extends PartEntity<T> {

    public ACMultipartEntity(T parent) {
        super(parent);
        assignClientId(this);
        this.blocksBuilding = true;
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand, Vec3 location) {
        Entity parent = this.getParent();
        if (parent == null) {
            return InteractionResult.PASS;
        } else {
            if (player.level().isClientSide()) {
                AlexsCaves.sendMSGToServer(new MultipartEntityMessage(parent.getId(), player.getId(), 0));
            }
            return parent.interact(player, hand, location);
        }
    }

    @Override
    public boolean save(ValueOutput output) {
        return false;
    }


    @Override
    public boolean canBeCollidedWith(@Nullable Entity other) {
        Entity parent = this.getParent();
        return parent != null && parent.canBeCollidedWith(other);
    }


    @Override
    public boolean isPickable() {
        Entity parent = this.getParent();
        return parent != null && parent.isPickable();
    }


    @Override
    public boolean hurtClient(DamageSource source) {
        Entity parent = this.getParent();
        if (!this.isInvulnerableToBase(source) && parent != null) {
            Entity attacker = source.getEntity();
            if (attacker != null && attacker.level().isClientSide()) {
                // Client-side: send packet to server to handle the attack
                AlexsCaves.sendMSGToServer(new MultipartEntityMessage(parent.getId(), attacker.getId(), 1));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        Entity parent = this.getParent();
        // Server-side: directly apply damage to parent
        return !this.isInvulnerableToBase(source) && parent != null && parent.hurtServer(level, source, amount);
    }

    private static int lastClientId = -1000000;

    /**
     * Parts, and entities made only to be drawn, are never sent to the client: the game leaves them without an id and fails
     * when it asks for it. Negative ones never match an entity of the server.
     */
    public static void assignClientId(@Nullable Entity entity) {
        if (entity != null && entity.level().isClientSide()) {
            entity.setId(--lastClientId);
        }
    }

    /** Stands in for the old Entity.is(Entity), which was also true for the parent of a part. */
    public static boolean isSameOrPartOf(Entity entity, Entity other) {
        return entity == other || entity instanceof PartEntity<?> part && part.getParent() == other;
    }

    public boolean is(Entity entityIn) {
        return this == entityIn || this.getParent() == entityIn;
    }

    @Override
    public Entity getGraphRoot() {
        return this.getParent() == null ? this : this.getParent().getGraphRoot();
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        throw new UnsupportedOperationException();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {

    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound) {

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compound) {

    }

    public boolean shouldBeSaved() {
        return false;
    }
}
