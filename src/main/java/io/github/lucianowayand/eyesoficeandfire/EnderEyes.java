package io.github.lucianowayand.eyesoficeandfire;

import com.github.alexthe666.iceandfire.entity.DragonType;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import io.github.lucianowayand.eyesoficeandfire.server.KnownDragonHomes;
import io.github.lucianowayand.eyesoficeandfire.server.ServerDragonLocator;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.EyeOfEnder;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

public class EnderEyes extends Item {
    public EnderEyes(Properties properties, DragonType type) {
        super(properties);
        this.type = type;
    }
    DragonType type;

    private static final int SEARCH_RADIUS_BLOCKS = 576;
    private static final int NEST_PROXIMITY_RADIUS_BLOCKS = 64;
    private static final int NEST_DRAGON_CHECK_RADIUS_BLOCKS = 128;

    @Override
    @ParametersAreNonnullByDefault
    public @NotNull InteractionResultHolder<ItemStack> use(Level levelIn, Player playerIn, InteractionHand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);

        if (!(levelIn instanceof ServerLevel serverLevel) || !(playerIn instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(itemstack, levelIn.isClientSide());
        }

        EntityDragonBase dragon = ServerDragonLocator.findNearestWildDragon(
            serverLevel,
            serverPlayer.blockPosition(),
            type,
            SEARCH_RADIUS_BLOCKS,
            EyesOfIceAndFireConfig.MINIMUM_DRAGON_STAGE_VALUE.get(),
            EyesOfIceAndFireConfig.FEMALES_ONLY.get()
        );

        KnownDragonHomes knownHomes = KnownDragonHomes.get(serverLevel);
        if (dragon == null) {
            BlockPos home = knownHomes.findNearest(
                type,
                serverPlayer.blockPosition(),
                EyesOfIceAndFireConfig.NEST_RUMOR_RADIUS.get()
            );
            if (home == null) {
                serverPlayer.displayClientMessage(new TranslatableComponent("chat.no_dragons_found"), true);
                return InteractionResultHolder.pass(itemstack);
            }

            Component message = isNear(home, serverPlayer.blockPosition())
                && serverLevel.isPositionEntityTicking(home)
                && !hasWildDragonNear(serverLevel, home, type)
                ? new TranslatableComponent(
                    "chat.nest_appears_abandoned",
                    new TranslatableComponent("chat.no_dragons_found")
                )
                : new TranslatableComponent(
                    "chat.no_dragons_found_nest_rumor",
                    new TranslatableComponent("chat.no_dragons_found"),
                    directionFrom(serverPlayer.blockPosition(), home)
                );
            serverPlayer.displayClientMessage(message, true);
            return InteractionResultHolder.pass(itemstack);
        }

        if (dragon.homePos != null
            && dragon.homePos.getDimension().equals(DragonUtils.getDimensionName(serverLevel))) {
            knownHomes.remember(type, dragon.homePos.getPosition());
        }

        BlockPos target = new BlockPos(dragon.getHeadPosition());
        serverPlayer.startUsingItem(handIn);

        EyeOfEnder eyeOfEnder = new EyeOfEnder(serverLevel, serverPlayer.getX(), serverPlayer.getY(0.5D), serverPlayer.getZ());
        eyeOfEnder.setItem(itemstack);
        eyeOfEnder.signalTo(target);
        serverLevel.addFreshEntity(eyeOfEnder);

        CriteriaTriggers.USED_ENDER_EYE.trigger(serverPlayer, target);
        serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.ENDER_EYE_LAUNCH, SoundSource.NEUTRAL,
            0.5F, 0.4F / (serverLevel.getRandom().nextFloat() * 0.4F + 0.8F));
        serverLevel.levelEvent(null, 1003, serverPlayer.blockPosition(), 0);

        if (!serverPlayer.isCreative()) {
            itemstack.shrink(1);
        }

        serverPlayer.awardStat(Stats.ITEM_USED.get(this));
        serverPlayer.swing(handIn, true);
        return InteractionResultHolder.success(itemstack);
    }

    private static boolean isNear(BlockPos first, BlockPos second) {
        long deltaX = (long) first.getX() - second.getX();
        long deltaZ = (long) first.getZ() - second.getZ();
        long radius = NEST_PROXIMITY_RADIUS_BLOCKS;
        return deltaX * deltaX + deltaZ * deltaZ <= radius * radius;
    }

    private static boolean hasWildDragonNear(ServerLevel level, BlockPos home, DragonType type) {
        int radius = NEST_DRAGON_CHECK_RADIUS_BLOCKS;
        AABB searchArea = new AABB(
            home.getX() - radius, level.getMinBuildHeight(), home.getZ() - radius,
            home.getX() + radius, level.getMaxBuildHeight(), home.getZ() + radius
        );
        return !level.getEntitiesOfClass(
            EntityDragonBase.class,
            searchArea,
            dragon -> !dragon.isModelDead() && !dragon.isTame() && dragon.dragonType == type
        ).isEmpty();
    }

    private static Component directionFrom(BlockPos origin, BlockPos target) {
        double angle = Math.atan2(target.getX() - origin.getX(), origin.getZ() - target.getZ());
        int octant = Math.floorMod((int) Math.round(angle / (Math.PI / 4)), 8);
        String directionKey = switch (octant) {
            case 0 -> "north";
            case 1 -> "northeast";
            case 2 -> "east";
            case 3 -> "southeast";
            case 4 -> "south";
            case 5 -> "southwest";
            case 6 -> "west";
            default -> "northwest";
        };
        return new TranslatableComponent("eyesoficeandfire.direction." + directionKey);
    }
}
