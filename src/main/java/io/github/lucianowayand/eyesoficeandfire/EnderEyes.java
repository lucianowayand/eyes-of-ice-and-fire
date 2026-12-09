package io.github.lucianowayand.eyesoficeandfire;

import com.github.alexthe666.iceandfire.entity.DragonType;
import io.github.lucianowayand.eyesoficeandfire.server.ServerDragonLocator;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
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
import org.jetbrains.annotations.NotNull;

import javax.annotation.ParametersAreNonnullByDefault;

public class EnderEyes extends Item {
    public EnderEyes(Properties properties, DragonType type) {
        super(properties);
        this.type = type;
    }
    DragonType type;

    private static final int SEARCH_RADIUS_BLOCKS = 576;

    @Override
    @ParametersAreNonnullByDefault
    public @NotNull InteractionResultHolder<ItemStack> use(Level levelIn, Player playerIn, InteractionHand handIn) {
        ItemStack itemstack = playerIn.getItemInHand(handIn);

        if (!(levelIn instanceof ServerLevel serverLevel) || !(playerIn instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(itemstack, levelIn.isClientSide());
        }

        BlockPos target = ServerDragonLocator.findNearestWildDragon(
            serverLevel,
            serverPlayer.blockPosition(),
            type,
            SEARCH_RADIUS_BLOCKS,
            EyesOfIceAndFireConfig.MINIMUM_DRAGON_STAGE_VALUE.get(),
            EyesOfIceAndFireConfig.FEMALES_ONLY.get()
        );

        if (target == null) {
            serverPlayer.displayClientMessage(new TranslatableComponent("chat.no_dragons_found"), true);
            return InteractionResultHolder.pass(itemstack);
        }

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
}
