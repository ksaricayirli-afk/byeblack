package com.byeblack;

import net.minecraft.entity.mob.MobEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.registry.RegistryKey;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Oyuncularin voice chat'te en son nerede konustugunu tutar. */
public final class VoiceHearing {
    private record Heard(RegistryKey<World> dim, double x, double y, double z, long timeMs) {}

    private static final Map<UUID, Heard> HEARD = new ConcurrentHashMap<>();
    private static final long MEMORY_MS = 3000;

    private VoiceHearing() {}

    public static void record(ServerPlayerEntity p) {
        HEARD.put(p.getUuid(), new Heard(p.getEntityWorld().getRegistryKey(), p.getX(), p.getY(), p.getZ(), System.currentTimeMillis()));
    }

    /** Yaratigin duyabilecegi en yakin sesin konumu, yoksa null. */
    public static Vec3d find(MobEntity mob, double range) {
        long now = System.currentTimeMillis();
        RegistryKey<World> dim = mob.getEntityWorld().getRegistryKey();
        Vec3d best = null;
        double bestDist = range * range;
        for (Heard h : HEARD.values()) {
            if (now - h.timeMs() > MEMORY_MS || !h.dim().equals(dim)) continue;
            double d = mob.squaredDistanceTo(h.x(), h.y(), h.z());
            if (d < bestDist) {
                bestDist = d;
                best = new Vec3d(h.x(), h.y(), h.z());
            }
        }
        return best;
    }
}
