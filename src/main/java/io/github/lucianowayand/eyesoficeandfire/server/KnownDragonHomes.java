package io.github.lucianowayand.eyesoficeandfire.server;

import com.github.alexthe666.iceandfire.entity.DragonType;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class KnownDragonHomes extends SavedData {
    private static final String DATA_NAME = "eyesoficeandfire_known_dragon_homes";
    private static final String HOMES_TAG = "homes";

    private final Map<String, Set<BlockPos>> homesByDragonType = new HashMap<>();

    public static KnownDragonHomes get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            KnownDragonHomes::load,
            KnownDragonHomes::new,
            DATA_NAME
        );
    }

    private static KnownDragonHomes load(CompoundTag tag) {
        KnownDragonHomes homes = new KnownDragonHomes();
        ListTag entries = tag.getList(HOMES_TAG, Tag.TAG_COMPOUND);
        for (int i = 0; i < entries.size(); i++) {
            CompoundTag entry = entries.getCompound(i);
            if (!entry.contains("type", Tag.TAG_STRING)
                || !entry.contains("x", Tag.TAG_INT)
                || !entry.contains("y", Tag.TAG_INT)
                || !entry.contains("z", Tag.TAG_INT)) {
                continue;
            }

            homes.homesByDragonType
                .computeIfAbsent(entry.getString("type"), ignored -> new HashSet<>())
                .add(new BlockPos(entry.getInt("x"), entry.getInt("y"), entry.getInt("z")));
        }
        return homes;
    }

    public boolean remember(DragonType type, BlockPos position) {
        Set<BlockPos> homes = homesByDragonType.computeIfAbsent(type.getName(), ignored -> new HashSet<>());
        if (homes.add(position.immutable())) {
            setDirty();
            return true;
        }
        return false;
    }

    public BlockPos findNearest(DragonType type, BlockPos origin, int radius) {
        if (radius <= 0) {
            return null;
        }

        Set<BlockPos> homes = homesByDragonType.get(type.getName());
        if (homes == null) {
            return null;
        }

        long radiusSquared = (long) radius * radius;
        BlockPos nearest = null;
        long nearestDistanceSquared = Long.MAX_VALUE;
        for (BlockPos home : homes) {
            long deltaX = (long) home.getX() - origin.getX();
            long deltaZ = (long) home.getZ() - origin.getZ();
            long distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
            if (distanceSquared <= radiusSquared && distanceSquared < nearestDistanceSquared) {
                nearest = home;
                nearestDistanceSquared = distanceSquared;
            }
        }
        return nearest;
    }

    public List<KnownHome> findNearby(BlockPos origin, int radius) {
        if (radius <= 0) {
            return List.of();
        }

        long radiusSquared = (long) radius * radius;
        List<KnownHome> nearby = new ArrayList<>();
        for (Map.Entry<String, Set<BlockPos>> homesByType : homesByDragonType.entrySet()) {
            for (BlockPos home : homesByType.getValue()) {
                long deltaX = (long) home.getX() - origin.getX();
                long deltaZ = (long) home.getZ() - origin.getZ();
                long distanceSquared = deltaX * deltaX + deltaZ * deltaZ;
                if (distanceSquared <= radiusSquared) {
                    nearby.add(new KnownHome(homesByType.getKey(), home, distanceSquared));
                }
            }
        }
        nearby.sort(Comparator.comparingLong(KnownHome::distanceSquared));
        return nearby;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag entries = new ListTag();
        for (Map.Entry<String, Set<BlockPos>> homesByType : homesByDragonType.entrySet()) {
            for (BlockPos home : homesByType.getValue()) {
                CompoundTag entry = new CompoundTag();
                entry.putString("type", homesByType.getKey());
                entry.putInt("x", home.getX());
                entry.putInt("y", home.getY());
                entry.putInt("z", home.getZ());
                entries.add(entry);
            }
        }
        tag.put(HOMES_TAG, entries);
        return tag;
    }

    public record KnownHome(String dragonType, BlockPos position, long distanceSquared) {
    }
}
