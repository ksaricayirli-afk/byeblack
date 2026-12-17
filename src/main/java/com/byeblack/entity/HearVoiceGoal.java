package com.byeblack.entity;

import com.byeblack.VoiceHearing;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Vec3d;

import java.util.EnumSet;

/** Voice chat'te bir ses duyarsa o noktaya dogru yuru. */
public class HearVoiceGoal extends Goal {
    private final MobEntity mob;
    private final double range;
    private final double speed;
    private Vec3d dest;
    private int ticks;

    public HearVoiceGoal(MobEntity mob, double range, double speed) {
        this.mob = mob;
        this.range = range;
        this.speed = speed;
        setControls(EnumSet.of(Control.MOVE));
    }

    @Override
    public boolean canStart() {
        if (mob.getTarget() != null) return false;
        dest = VoiceHearing.find(mob, range);
        return dest != null;
    }

    @Override
    public void start() {
        ticks = 0;
        mob.getNavigation().startMovingTo(dest.x, dest.y, dest.z, speed);
    }

    @Override
    public boolean shouldContinue() {
        return mob.getTarget() == null && !mob.getNavigation().isIdle();
    }

    @Override
    public void tick() {
        if (++ticks % 10 == 0) {
            Vec3d d = VoiceHearing.find(mob, range);
            if (d != null) {
                dest = d;
                mob.getNavigation().startMovingTo(d.x, d.y, d.z, speed);
            }
        }
    }
}
