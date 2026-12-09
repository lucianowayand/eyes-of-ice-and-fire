package io.github.lucianowayand.eyesoficeandfire.server;

import com.github.alexthe666.iceandfire.entity.DragonType;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public final class ServerDragonLocator {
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
        AABB searchArea = new AABB(
            origin.getX() - radius, level.getMinBuildHeight(), origin.getZ() - radius,
            origin.getX() + radius, level.getMaxBuildHeight(), origin.getZ() + radius
        );

        EntityDragonBase nearest = null;
        double nearestDistance = Double.MAX_VALUE;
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

        return nearest;
    }
}
