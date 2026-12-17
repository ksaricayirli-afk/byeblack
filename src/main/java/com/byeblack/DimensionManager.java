package com.byeblack;

import com.mojang.brigadier.CommandDispatcher;
import com.byeblack.entity.MazeBeastEntity;
import com.byeblack.entity.VoidStalkerEntity;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.block.*;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.world.Heightmap;
import net.minecraft.world.World;

import java.util.*;

public class DimensionManager {
    public static final RegistryKey<World> VOID = RegistryKey.of(RegistryKeys.WORLD, ByeBlack.id("void"));
    public static final RegistryKey<World> CORRIDOR = RegistryKey.of(RegistryKeys.WORLD, ByeBlack.id("corridor"));

    // Koridor: x 0..42, z -3..3, zemin y=64, ic y=65..68, tavan y=69
    private static final int CORRIDOR_LEN = 42;
    private static final int[] DOOR_X = {8, 16, 24};   // z=3 duvarinda labirent kapilari
    private static final int EXIT_X = CORRIDOR_LEN;    // x=42 duvarinda cikis (demir kapi)

    // Labirentler: ayni boyutta, x = 1000*(i+1) konumunda
    private static final int CELLS = 12;
    private static final int MAZE_SIZE = 2 * CELLS + 1; // 25
    private static final int Y0 = 64;
    private static final int HEIGHT = 5;

    private record Palette(Block wall, Block floor, Block light) {}
    private static final Palette[] PALETTES = {
            new Palette(Blocks.MOSSY_STONE_BRICKS, Blocks.COBBLESTONE, Blocks.SHROOMLIGHT),
            new Palette(Blocks.RED_NETHER_BRICKS, Blocks.NETHERRACK, Blocks.GLOWSTONE),
            new Palette(Blocks.QUARTZ_BRICKS, Blocks.SMOOTH_QUARTZ, Blocks.SEA_LANTERN),
    };
    private static final String[] MAZE_NAMES = {"Yosunlu Labirent", "Kanlı Labirent", "Kemik Labirenti"};

    private record Origin(RegistryKey<World> dim, Vec3d pos) {}
    private static final Map<UUID, Origin> ORIGINS = new HashMap<>();

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, env) -> registerCommands(dispatcher));
        UseBlockCallback.EVENT.register(DimensionManager::onUseBlock);
        ServerTickEvents.END_WORLD_TICK.register(DimensionManager::onWorldTick);
        // oyuna girince overworld'e yapilari kur
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> Structures.ensureOverworld(server.getOverworld()));
        // End'e ilk giren oyuncu icin gizli odayi kur
        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            if (destination.getRegistryKey().equals(World.END)) Structures.buildEndRoom(destination);
        });
    }

    // ------------------------------------------------------------------ komutlar
    private static void registerCommands(CommandDispatcher<ServerCommandSource> d) {
        d.register(CommandManager.literal("byeblack")
                .then(CommandManager.literal("void").executes(c -> {
                    enterVoid(c.getSource().getPlayerOrThrow());
                    return 1;
                }))
                .then(CommandManager.literal("corridor").executes(c -> {
                    enterCorridor(c.getSource().getPlayerOrThrow());
                    return 1;
                }))
                .then(CommandManager.literal("home").executes(c -> {
                    goHome(c.getSource().getPlayerOrThrow());
                    return 1;
                })));
    }

    // ------------------------------------------------------------------ isinlanma
    private static MinecraftServer server(ServerPlayerEntity p) {
        return p.getEntityWorld().getServer();
    }

    private static void tp(ServerPlayerEntity p, ServerWorld w, double x, double y, double z) {
        p.teleport(w, x, y, z, Set.of(), p.getYaw(), p.getPitch(), false);
    }

    private static void rememberOrigin(ServerPlayerEntity p) {
        RegistryKey<World> cur = p.getEntityWorld().getRegistryKey();
        if (!cur.equals(VOID) && !cur.equals(CORRIDOR)) {
            ORIGINS.put(p.getUuid(), new Origin(cur, new Vec3d(p.getX(), p.getY(), p.getZ())));
        }
    }

    public static void enterVoid(ServerPlayerEntity p) {
        ServerWorld w = server(p).getWorld(VOID);
        if (w == null) {
            p.sendMessage(Text.literal("Void boyutu bulunamadı (datapack yüklenmemiş)."), false);
            return;
        }
        rememberOrigin(p);
        buildPillars(w);
        tp(p, w, 0.5, 4, 0.5);
        p.sendMessage(Text.literal("Sessiz ol... Seni duyabilir."), true);
    }

    public static void enterCorridor(ServerPlayerEntity p) {
        ServerWorld w = server(p).getWorld(CORRIDOR);
        if (w == null) {
            p.sendMessage(Text.literal("Koridor boyutu bulunamadı (datapack yüklenmemiş)."), false);
            return;
        }
        rememberOrigin(p);
        buildCorridor(w);
        tp(p, w, 2.5, 65, 0.5);
        p.sendMessage(Text.literal("Kapılardan birini seç."), true);
    }

    public static void goHome(ServerPlayerEntity p) {
        MinecraftServer s = server(p);
        Origin o = ORIGINS.get(p.getUuid());
        ServerWorld w = o == null ? s.getOverworld() : s.getWorld(o.dim());
        if (w == null) w = s.getOverworld();
        if (o != null) {
            tp(p, w, o.pos().x, o.pos().y, o.pos().z);
        } else {
            int y = w.getTopY(Heightmap.Type.MOTION_BLOCKING, 0, 0);
            tp(p, w, 0.5, y + 1, 0.5);
        }
    }

    // ------------------------------------------------------------------ kapilar
    private static ActionResult onUseBlock(net.minecraft.entity.player.PlayerEntity player, World world, Hand hand,
                                           net.minecraft.util.hit.BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        BlockPos pos = hit.getBlockPos();
        BlockState st = world.getBlockState(pos);
        if (!(st.getBlock() instanceof DoorBlock)) return ActionResult.PASS;
        if (st.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) pos = pos.down();
        RegistryKey<World> key = world.getRegistryKey();

        // Overworld'deki evin kapisi -> Koridor
        if (key.equals(World.OVERWORLD) && pos.getX() == Structures.OW_DOOR_X && pos.getZ() == Structures.OW_DOOR_Z) {
            if (!world.isClient()) enterCorridor((ServerPlayerEntity) player);
            return ActionResult.SUCCESS;
        }
        // End'deki gizli oda kapisi -> Void
        if (key.equals(World.END) && pos.getX() == Structures.END_DOOR_X && pos.getZ() == Structures.END_DOOR_Z) {
            if (!world.isClient()) enterVoid((ServerPlayerEntity) player);
            return ActionResult.SUCCESS;
        }
        if (!key.equals(CORRIDOR)) return ActionResult.PASS;
        if (world.isClient()) return ActionResult.SUCCESS; // kapi acilmasin

        ServerPlayerEntity sp = (ServerPlayerEntity) player;
        ServerWorld sw = (ServerWorld) world;
        int x = pos.getX(), z = pos.getZ();

        // koridordaki kapilar
        if (z == 3) {
            for (int i = 0; i < DOOR_X.length; i++) {
                if (x == DOOR_X[i]) {
                    enterMaze(sp, sw, i);
                    return ActionResult.SUCCESS;
                }
            }
        }
        if (x == EXIT_X && z == 0) {
            goHome(sp);
            return ActionResult.SUCCESS;
        }
        // labirent cikis kapilari
        for (int i = 0; i < DOOR_X.length; i++) {
            int ox = mazeOriginX(i);
            if (x == ox + MAZE_SIZE - 1 && z == 2 * (CELLS - 1) + 1) {
                tp(sp, sw, DOOR_X[i] + 0.5, 65, 1.5);
                sp.sendMessage(Text.literal("Kaçmayı başardın... şimdilik."), true);
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
    }

    private static int mazeOriginX(int i) {
        return 1000 * (i + 1);
    }

    private static void enterMaze(ServerPlayerEntity p, ServerWorld w, int i) {
        buildMaze(w, i);
        ensureBeasts(w, i);
        int ox = mazeOriginX(i);
        tp(p, w, ox + 1.5, Y0 + 1, 1.5);
        p.sendMessage(Text.literal(MAZE_NAMES[i] + " — çıkış doğu köşesindeki kapı."), true);
    }

    // ------------------------------------------------------------------ koridor insasi
    static void set(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, Block.NOTIFY_LISTENERS);
    }

    static void placeDoor(ServerWorld w, Block door, int x, int y, int z, Direction facing) {
        BlockState base = door.getDefaultState().with(HorizontalFacingBlock.FACING, facing);
        set(w, x, y, z, base.with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.LOWER));
        set(w, x, y + 1, z, base.with(Properties.DOUBLE_BLOCK_HALF, DoubleBlockHalf.UPPER));
    }

    private static void buildCorridor(ServerWorld w) {
        if (w.getBlockState(new BlockPos(0, 64, 0)).isOf(Blocks.DARK_OAK_PLANKS)) return;
        BlockState air = Blocks.AIR.getDefaultState();
        for (int x = 0; x <= CORRIDOR_LEN; x++) {
            for (int z = -3; z <= 3; z++) {
                for (int y = 64; y <= 69; y++) {
                    boolean wall = x == 0 || x == CORRIDOR_LEN || z == -3 || z == 3;
                    BlockState s;
                    if (y == 64) s = Blocks.DARK_OAK_PLANKS.getDefaultState();
                    else if (y == 69) s = Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState();
                    else if (wall) s = Blocks.STRIPPED_DARK_OAK_LOG.getDefaultState();
                    else s = air;
                    set(w, x, y, z, s);
                }
            }
        }
        // isik: asili fenerler
        BlockState lantern = Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true);
        for (int x = 4; x < CORRIDOR_LEN; x += 6) set(w, x, 68, 0, lantern);

        placeDoor(w, Blocks.SPRUCE_DOOR, DOOR_X[0], 65, 3, Direction.NORTH);
        placeDoor(w, Blocks.CRIMSON_DOOR, DOOR_X[1], 65, 3, Direction.NORTH);
        placeDoor(w, Blocks.WARPED_DOOR, DOOR_X[2], 65, 3, Direction.NORTH);
        placeDoor(w, Blocks.IRON_DOOR, EXIT_X, 65, 0, Direction.WEST);
    }

    // ------------------------------------------------------------------ labirent insasi
    private static void buildMaze(ServerWorld w, int i) {
        Palette pal = PALETTES[i];
        int ox = mazeOriginX(i), oz = 0;
        if (w.getBlockState(new BlockPos(ox, Y0, oz)).isOf(pal.floor())) return;

        BlockState wall = pal.wall().getDefaultState();
        BlockState air = Blocks.AIR.getDefaultState();
        // her sey duvar
        for (int x = 0; x < MAZE_SIZE; x++) {
            for (int z = 0; z < MAZE_SIZE; z++) {
                set(w, ox + x, Y0, oz + z, pal.floor().getDefaultState());
                for (int y = 1; y <= HEIGHT; y++) set(w, ox + x, Y0 + y, oz + z, wall);
                set(w, ox + x, Y0 + HEIGHT + 1, oz + z, wall);
            }
        }
        // recursive backtracker
        Random rnd = new Random(7777L + i * 31L);
        boolean[][] seen = new boolean[CELLS][CELLS];
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{0, 0});
        seen[0][0] = true;
        carveCell(w, pal, ox, oz, 0, 0, air);
        int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        while (!stack.isEmpty()) {
            int[] c = stack.peek();
            List<int[]> opts = new ArrayList<>();
            for (int[] d : dirs) {
                int nx = c[0] + d[0], nz = c[1] + d[1];
                if (nx >= 0 && nz >= 0 && nx < CELLS && nz < CELLS && !seen[nx][nz]) opts.add(new int[]{nx, nz, d[0], d[1]});
            }
            if (opts.isEmpty()) {
                stack.pop();
                continue;
            }
            int[] n = opts.get(rnd.nextInt(opts.size()));
            seen[n[0]][n[1]] = true;
            // aradaki duvari ac
            int wx = ox + 1 + 2 * c[0] + n[2], wz = oz + 1 + 2 * c[1] + n[3];
            for (int y = 1; y <= HEIGHT; y++) set(w, wx, Y0 + y, wz, air);
            carveCell(w, pal, ox, oz, n[0], n[1], air);
            stack.push(new int[]{n[0], n[1]});
        }
        // cikis kapisi: son hucrenin dogusunda
        placeDoor(w, Blocks.OAK_DOOR, ox + MAZE_SIZE - 1, Y0 + 1, oz + 2 * (CELLS - 1) + 1, Direction.EAST);
    }

    private static void carveCell(ServerWorld w, Palette pal, int ox, int oz, int cx, int cz, BlockState air) {
        int x = ox + 1 + 2 * cx, z = oz + 1 + 2 * cz;
        for (int y = 1; y <= HEIGHT; y++) set(w, x, Y0 + y, z, air);
        if ((cx * 3 + cz * 5) % 7 == 0) set(w, x, Y0 + HEIGHT + 1, z, pal.light().getDefaultState());
    }

    private static void ensureBeasts(ServerWorld w, int i) {
        int ox = mazeOriginX(i);
        Box box = new Box(ox, Y0, 0, ox + MAZE_SIZE, Y0 + 8, MAZE_SIZE);
        int have = w.getEntitiesByClass(MazeBeastEntity.class, box, e -> true).size();
        EntityType<MazeBeastEntity> type = i == 0 ? ModEntities.PALE_WALKER : i == 1 ? ModEntities.CRAWLER : ModEntities.HOLLOW_GIANT;
        Random rnd = new Random();
        for (int k = have; k < 2; k++) {
            int cx, cz;
            do {
                cx = rnd.nextInt(CELLS);
                cz = rnd.nextInt(CELLS);
            } while (cx + cz < CELLS);
            MazeBeastEntity e = type.create(w, SpawnReason.TRIGGERED);
            if (e == null) continue;
            e.refreshPositionAndAngles(ox + 1.5 + 2 * cx, Y0 + 1, 1.5 + 2 * cz, rnd.nextFloat() * 360f, 0f);
            e.setPersistent();
            w.spawnEntity(e);
        }
    }

    // ------------------------------------------------------------------ void boyutu
    private static void buildPillars(ServerWorld w) {
        if (w.getBlockState(new BlockPos(30, 5, 0)).isOf(Blocks.OBSIDIAN)) return;
        Random rnd = new Random(1337);
        for (int k = 0; k < 14; k++) {
            double ang = rnd.nextDouble() * Math.PI * 2;
            double r = 16 + rnd.nextDouble() * 48;
            int px = (int) (Math.cos(ang) * r), pz = (int) (Math.sin(ang) * r);
            int h = 10 + rnd.nextInt(24);
            for (int dx = 0; dx < 3; dx++)
                for (int dz = 0; dz < 3; dz++)
                    for (int y = 4; y < 4 + h; y++)
                        set(w, px + dx, y, pz + dz, Blocks.OBSIDIAN.getDefaultState());
        }
        // ilk kontrol blogu
        set(w, 30, 5, 0, Blocks.OBSIDIAN.getDefaultState());
    }

    private static void onWorldTick(ServerWorld w) {
        if (!w.getRegistryKey().equals(VOID) || w.getTime() % 200 != 0) return;
        Random rnd = new Random();
        for (ServerPlayerEntity p : w.getPlayers()) {
            Box box = p.getBoundingBox().expand(80);
            if (!w.getEntitiesByClass(VoidStalkerEntity.class, box, e -> true).isEmpty()) continue;
            double ang = rnd.nextDouble() * Math.PI * 2;
            double x = p.getX() + Math.cos(ang) * 36, z = p.getZ() + Math.sin(ang) * 36;
            VoidStalkerEntity e = ModEntities.VOID_STALKER.create(w, SpawnReason.TRIGGERED);
            if (e == null) continue;
            e.refreshPositionAndAngles(x, 4, z, 0f, 0f);
            e.setPersistent();
            w.spawnEntity(e);
        }
    }
}
