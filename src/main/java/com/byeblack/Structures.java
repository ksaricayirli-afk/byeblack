package com.byeblack;

import net.minecraft.block.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.Heightmap;

import java.util.Random;

/** Overworld'deki yapilar (Koridor kapisi) ve End'deki gizli oda (Void kapisi). */
final class Structures {
    // Overworld: Koridor evi, kapi (30, ?, -33)
    static final int OW_DOOR_X = 30, OW_DOOR_Z = -33;
    // End: gizli oda, kapi (25, 31, -21)
    static final int END_DOOR_X = 25, END_DOOR_Z = -21;

    private Structures() {}

    private static void fill(ServerWorld w, int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    DimensionManager.set(w, x, y, z, s);
    }

    private static BlockState air() {
        return Blocks.AIR.getDefaultState();
    }

    private static int ground(ServerWorld w, int x, int z) {
        return w.getTopY(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, x, z);
    }

    // ------------------------------------------------------------ Overworld
    static boolean overworldBuilt(ServerWorld w) {
        for (int y = 30; y < 140; y++) {
            if (w.getBlockState(new BlockPos(OW_DOOR_X, y, OW_DOOR_Z)).getBlock() instanceof DoorBlock) return true;
        }
        return false;
    }

    static void ensureOverworld(ServerWorld w) {
        if (overworldBuilt(w)) return;
        buildCorridorHouse(w);
        buildWatchtower(w);
        buildStoneCircle(w);
        buildCabin(w);
    }

    private static void buildCorridorHouse(ServerWorld w) {
        int cx = 30, cz = -30;
        int f = ground(w, cx, cz) - 1;
        Random r = new Random(11);
        fill(w, cx - 4, f - 6, cz - 4, cx + 4, f - 1, cz + 4, Blocks.COBBLED_DEEPSLATE.getDefaultState());
        fill(w, cx - 4, f + 1, cz - 4, cx + 4, f + 8, cz + 4, air());
        fill(w, cx - 4, f, cz - 4, cx + 4, f + 5, cz + 4, Blocks.DEEPSLATE_BRICKS.getDefaultState());
        fill(w, cx - 3, f + 1, cz - 3, cx + 3, f + 4, cz + 3, air());
        // catlak duvarlar
        for (int x = cx - 4; x <= cx + 4; x++)
            for (int z = cz - 4; z <= cz + 4; z++)
                for (int y = f + 1; y <= f + 5; y++) {
                    BlockPos p = new BlockPos(x, y, z);
                    if (w.getBlockState(p).isOf(Blocks.DEEPSLATE_BRICKS) && r.nextInt(100) < 18)
                        w.setBlockState(p, Blocks.CRACKED_DEEPSLATE_BRICKS.getDefaultState(), Block.NOTIFY_LISTENERS);
                }
        fill(w, cx - 4, f + 5, cz - 4, cx + 4, f + 5, cz + 4, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState());
        // giris (guney)
        fill(w, cx - 1, f + 1, cz + 4, cx + 1, f + 3, cz + 4, air());
        // kapi: kuzey duvarinin onunde
        DimensionManager.placeDoor(w, Blocks.CRIMSON_DOOR, cx, f + 1, cz - 3, Direction.SOUTH);
        // isik
        BlockState sl = Blocks.SOUL_LANTERN.getDefaultState();
        DimensionManager.set(w, cx - 3, f + 1, cz - 3, sl);
        DimensionManager.set(w, cx + 3, f + 1, cz - 3, sl);
        DimensionManager.set(w, cx - 3, f + 1, cz + 3, sl);
        DimensionManager.set(w, cx + 3, f + 1, cz + 3, sl);
        DimensionManager.set(w, cx, f + 4, cz, Blocks.SOUL_LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
    }

    private static void buildWatchtower(ServerWorld w) {
        int cx = -30, cz = 24;
        int f = ground(w, cx, cz) - 1;
        Random r = new Random(22);
        fill(w, cx - 3, f - 6, cz - 3, cx + 3, f - 1, cz + 3, Blocks.COBBLESTONE.getDefaultState());
        fill(w, cx - 3, f + 1, cz - 3, cx + 3, f + 16, cz + 3, air());
        for (int x = cx - 2; x <= cx + 2; x++)
            for (int z = cz - 2; z <= cz + 2; z++) {
                boolean edge = x == cx - 2 || x == cx + 2 || z == cz - 2 || z == cz + 2;
                DimensionManager.set(w, x, f, z, Blocks.COBBLESTONE.getDefaultState());
                if (!edge) continue;
                int h = 12 - (r.nextInt(100) < 35 ? r.nextInt(4) : 0);
                for (int y = f + 1; y <= f + h; y++) {
                    Block b = r.nextBoolean() ? Blocks.COBBLESTONE : Blocks.MOSSY_COBBLESTONE;
                    DimensionManager.set(w, x, y, z, b.getDefaultState());
                }
            }
        fill(w, cx, f + 1, cz + 2, cx, f + 2, cz + 2, air()); // kapi acikligi
        for (int y = f + 1; y <= f + 11; y++)
            DimensionManager.set(w, cx, y, cz - 1, Blocks.LADDER.getDefaultState().with(HorizontalFacingBlock.FACING, Direction.SOUTH));
    }

    private static void buildStoneCircle(ServerWorld w) {
        int cx = -24, cz = -20;
        Random r = new Random(33);
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            int px = cx + (int) Math.round(Math.cos(a) * 6), pz = cz + (int) Math.round(Math.sin(a) * 6);
            int y = ground(w, px, pz);
            int h = 3 + r.nextInt(3);
            fill(w, px, y - 2, pz, px, y + h - 1, pz, Blocks.POLISHED_BLACKSTONE.getDefaultState());
            DimensionManager.set(w, px, y + h, pz, Blocks.CHISELED_POLISHED_BLACKSTONE.getDefaultState());
        }
        int y = ground(w, cx, cz);
        DimensionManager.set(w, cx, y - 1, cz, Blocks.SOUL_SOIL.getDefaultState());
        DimensionManager.set(w, cx, y, cz, Blocks.SOUL_CAMPFIRE.getDefaultState());
    }

    private static void buildCabin(ServerWorld w) {
        int cx = 20, cz = 30;
        int f = ground(w, cx, cz) - 1;
        Random r = new Random(44);
        fill(w, cx - 4, f - 4, cz - 3, cx + 4, f - 1, cz + 3, Blocks.COBBLESTONE.getDefaultState());
        fill(w, cx - 4, f + 1, cz - 3, cx + 4, f + 6, cz + 3, air());
        fill(w, cx - 3, f, cz - 2, cx + 3, f, cz + 2, Blocks.DARK_OAK_PLANKS.getDefaultState());
        for (int x = cx - 3; x <= cx + 3; x++)
            for (int z = cz - 2; z <= cz + 2; z++) {
                boolean edge = x == cx - 3 || x == cx + 3 || z == cz - 2 || z == cz + 2;
                if (edge) {
                    boolean corner = (x == cx - 3 || x == cx + 3) && (z == cz - 2 || z == cz + 2);
                    for (int y = f + 1; y <= f + 3; y++)
                        DimensionManager.set(w, x, y, z, (corner ? Blocks.DARK_OAK_LOG : Blocks.SPRUCE_PLANKS).getDefaultState());
                } else {
                    if (r.nextInt(100) < 55) DimensionManager.set(w, x, f + 4, z, Blocks.SPRUCE_PLANKS.getDefaultState());
                    if (r.nextInt(100) < 15) DimensionManager.set(w, x, f + 1, z, Blocks.COBWEB.getDefaultState());
                }
            }
        fill(w, cx, f + 1, cz + 2, cx, f + 2, cz + 2, air());   // kapi acikligi
        fill(w, cx - 3, f + 2, cz, cx - 3, f + 2, cz, air());  // pencere
        fill(w, cx + 3, f + 2, cz, cx + 3, f + 2, cz, air());
    }

    // ------------------------------------------------------------ End
    static boolean endBuilt(ServerWorld w) {
        return w.getBlockState(new BlockPos(END_DOOR_X, 31, END_DOOR_Z)).getBlock() instanceof DoorBlock;
    }

    /** Ana adanin altinda, bosluktaki kapali gizli oda. Dis: x20..30, y29..35, z-22..-12 */
    static void buildEndRoom(ServerWorld w) {
        if (endBuilt(w)) return;
        fill(w, 20, 29, -22, 30, 35, -12, Blocks.BLACKSTONE.getDefaultState());
        fill(w, 20, 29, -22, 30, 29, -12, Blocks.OBSIDIAN.getDefaultState());
        fill(w, 22, 31, -20, 28, 33, -14, air());
        DimensionManager.placeDoor(w, Blocks.DARK_OAK_DOOR, END_DOOR_X, 31, END_DOOR_Z, Direction.SOUTH);
        DimensionManager.set(w, 25, 33, -17, Blocks.SOUL_LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
    }
}
