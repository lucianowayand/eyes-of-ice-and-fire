package io.github.lucianowayand.eyesoficeandfire.server;

import com.github.alexthe666.iceandfire.entity.DragonType;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public final class ServerDragonLocator {
    // Keep each query below the large-AABB early-outs used by some entity-query mixins.
    private static final int QUERY_SLICE_HEIGHT_BLOCKS = 32;

    private ServerDragonLocator() {
    }

    public static EntityDragonBase findNearestWildDragon(
        ServerLevel level,
        BlockPos origin,
        DragonType type,
        int radius,
        int minimumDragonStage,
        boolean femalesOnly
    ) {
        EntityDragonBase nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        int maxBuildHeight = level.getMaxBuildHeight();
        for (int minY = level.getMinBuildHeight(); minY < maxBuildHeight; minY += QUERY_SLICE_HEIGHT_BLOCKS) {
            int maxY = Math.min(minY + QUERY_SLICE_HEIGHT_BLOCKS, maxBuildHeight);
            AABB searchArea = new AABB(
                origin.getX() - radius, minY, origin.getZ() - radius,
                origin.getX() + radius, maxY, origin.getZ() + radius
            );
            for (EntityDragonBase dragon : level.getEntitiesOfClass(EntityDragonBase.class, searchArea)) {
                if (dragon.isModelDead()
                    || dragon.isTame()
                    || dragon.dragonType != type
                    || dragon.getDragonStage() < minimumDragonStage
                    || (femalesOnly && dragon.isMale())) {
                    continue;
                }

                double distance = dragon.distanceToSqr(origin.getX(), origin.getY(), origin.getZ());
                if (distance < nearestDistance) {
                    nearest = dragon;
                    nearestDistance = distance;
                }
            }
        }

        return nearest;
    }
}
