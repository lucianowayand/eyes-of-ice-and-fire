package io.github.lucianowayand.eyesoficeandfire.server;

import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import io.github.lucianowayand.eyesoficeandfire.EyesOfIceAndFireConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class NestChunkScanner {
    private static final int CHUNKS_PER_TICK = 1;
    private static final int PROGRESS_INTERVAL_CHUNKS = 25;

    private static final Map<ServerLevel, Scan> ACTIVE_SCANS = new HashMap<>();

    private NestChunkScanner() {
    }

    public static int start(CommandSourceStack source, int radius) {
        int configuredMaximumRadius = EyesOfIceAndFireConfig.NEST_SCAN_MAX_RADIUS.get();
        if (radius > configuredMaximumRadius) {
            source.sendFailure(new TranslatableComponent(
                "command.eyesoficeandfire.nests.scan.radius_exceeds_config",
                configuredMaximumRadius
            ));
            return 0;
        }

        ServerLevel level = source.getLevel();
        if (ACTIVE_SCANS.containsKey(level)) {
            source.sendFailure(new TranslatableComponent("command.eyesoficeandfire.nests.scan.already_running"));
            return 0;
        }

        BlockPos origin = new BlockPos(source.getPosition());
        List<ChunkPos> chunks = chunksInRadius(origin, radius);
        Scan scan = new Scan(source, origin, radius, chunks);
        ACTIVE_SCANS.put(level, scan);
        source.sendSuccess(
            new TranslatableComponent(
                "command.eyesoficeandfire.nests.scan.started",
                chunks.size(),
                radius
            ),
            false
        );
        return 1;
    }

    public static int cancel(CommandSourceStack source) {
        Scan scan = ACTIVE_SCANS.remove(source.getLevel());
        if (scan == null) {
            source.sendFailure(new TranslatableComponent("command.eyesoficeandfire.nests.scan.not_running"));
            return 0;
        }
        source.sendSuccess(
            new TranslatableComponent(
                "command.eyesoficeandfire.nests.scan.cancelled",
                scan.processedChunks,
                scan.chunks.size()
            ),
            false
        );
        return 1;
    }

    public static void onServerStopping(ServerStoppingEvent event) {
        ACTIVE_SCANS.clear();
    }

    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Iterator<Map.Entry<ServerLevel, Scan>> iterator = ACTIVE_SCANS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<ServerLevel, Scan> entry = iterator.next();
            ServerLevel level = entry.getKey();
            Scan scan = entry.getValue();

            for (int i = 0; i < CHUNKS_PER_TICK && scan.processedChunks < scan.chunks.size(); i++) {
                ChunkPos chunk = scan.chunks.get(scan.processedChunks);
                level.getChunkSource().getChunk(chunk.x, chunk.z, ChunkStatus.FULL, true);
                scan.processedChunks++;
                scan.recordedHomes += recordWildDragonHomes(level, chunk);

                if (scan.processedChunks % PROGRESS_INTERVAL_CHUNKS == 0) {
                    scan.source.sendSuccess(
                        new TranslatableComponent(
                            "command.eyesoficeandfire.nests.scan.progress",
                            scan.processedChunks,
                            scan.chunks.size(),
                            scan.recordedHomes
                        ),
                        false
                    );
                }
            }

            if (scan.processedChunks == scan.chunks.size()) {
                iterator.remove();
                scan.source.sendSuccess(
                    new TranslatableComponent(
                        "command.eyesoficeandfire.nests.scan.complete",
                        scan.processedChunks,
                        scan.recordedHomes
                    ),
                    false
                );
                NestCommands.showNearbyHomesAt(scan.source, scan.origin, scan.radius);
            }
        }
    }

    private static List<ChunkPos> chunksInRadius(BlockPos origin, int radius) {
        int minChunkX = Math.floorDiv(origin.getX() - radius, 16);
        int maxChunkX = Math.floorDiv(origin.getX() + radius, 16);
        int minChunkZ = Math.floorDiv(origin.getZ() - radius, 16);
        int maxChunkZ = Math.floorDiv(origin.getZ() + radius, 16);
        long radiusSquared = (long) radius * radius;
        List<ChunkPos> chunks = new ArrayList<>();

        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int z = minChunkZ; z <= maxChunkZ; z++) {
                int minX = x * 16;
                int maxX = minX + 15;
                int minZ = z * 16;
                int maxZ = minZ + 15;
                int closestX = Math.max(minX, Math.min(origin.getX(), maxX));
                int closestZ = Math.max(minZ, Math.min(origin.getZ(), maxZ));
                long deltaX = (long) closestX - origin.getX();
                long deltaZ = (long) closestZ - origin.getZ();
                if (deltaX * deltaX + deltaZ * deltaZ <= radiusSquared) {
                    chunks.add(new ChunkPos(x, z));
                }
            }
        }

        chunks.sort(Comparator.comparingLong(chunk -> {
            long deltaX = (long) chunk.getMiddleBlockX() - origin.getX();
            long deltaZ = (long) chunk.getMiddleBlockZ() - origin.getZ();
            return deltaX * deltaX + deltaZ * deltaZ;
        }));
        return chunks;
    }

    private static int recordWildDragonHomes(ServerLevel level, ChunkPos chunk) {
        AABB chunkArea = new AABB(
            chunk.getMinBlockX(),
            level.getMinBuildHeight(),
            chunk.getMinBlockZ(),
            chunk.getMaxBlockX() + 1,
            level.getMaxBuildHeight(),
            chunk.getMaxBlockZ() + 1
        );
        KnownDragonHomes knownHomes = KnownDragonHomes.get(level);
        int recordedHomes = 0;
        for (EntityDragonBase dragon : level.getEntitiesOfClass(EntityDragonBase.class, chunkArea)) {
            if (dragon.isModelDead()
                || dragon.isTame()
                || dragon.dragonType == null
                || dragon.homePos == null
                || !dragon.homePos.getDimension().equals(DragonUtils.getDimensionName(level))) {
                continue;
            }
            if (knownHomes.remember(dragon.dragonType, dragon.homePos.getPosition())) {
                recordedHomes++;
            }
        }
        return recordedHomes;
    }

    private static final class Scan {
        private final CommandSourceStack source;
        private final BlockPos origin;
        private final int radius;
        private final List<ChunkPos> chunks;
        private int processedChunks;
        private int recordedHomes;

        private Scan(CommandSourceStack source, BlockPos origin, int radius, List<ChunkPos> chunks) {
            this.source = source;
            this.origin = origin;
            this.radius = radius;
            this.chunks = chunks;
        }
    }

}
