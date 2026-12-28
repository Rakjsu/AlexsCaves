package com.github.alexmodguy.alexscaves.server.entity.ai;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class MobTargetClosePlayers extends NearestAttackableTargetGoal<Player> {

    private Mob mob;
    private float range;
    private final TargetingConditions closeConditions;

    public MobTargetClosePlayers(Mob mob, int chance, float range) {
        super(mob, Player.class, chance, true, true, null);
        this.mob = mob;
        this.range = range;
        // super() built these from getFollowDistance() before range was set, leaving them unlimited
        this.closeConditions = TargetingConditions.forCombat().range(range);
    }

    // the inherited conditions are final and have their range overwritten with the follow distance
    @Override
    protected void findTarget() {
        this.target = getServerLevel(this.mob).getNearestPlayer(this.closeConditions, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
    }

    public boolean canUse() {
        if (mob.isBaby() || mob instanceof TamableAnimal && ((TamableAnimal) mob).isTame()) {
            return false;
        } else {
            return super.canUse();
        }
    }

    protected double getFollowDistance() {
        return this.range;
    }

    protected AABB getTargetSearchArea(double rangeIn) {
        return this.mob.getBoundingBox().inflate(this.range, this.range, this.range);
    }
}
