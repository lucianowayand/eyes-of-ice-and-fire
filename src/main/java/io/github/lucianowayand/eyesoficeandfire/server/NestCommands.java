package io.github.lucianowayand.eyesoficeandfire.server;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.github.lucianowayand.eyesoficeandfire.EyesOfIceAndFireConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraftforge.event.RegisterCommandsEvent;

import java.util.List;
import java.util.Locale;

public final class NestCommands {
    private static final int DEFAULT_NESTS_RADIUS_BLOCKS = 1000;
    private static final int MAXIMUM_NESTS_RADIUS_BLOCKS = 4096;
    private static final int DEFAULT_SCAN_RADIUS_BLOCKS = 256;
    private static final int MAXIMUM_DISPLAYED_HOMES = 20;

    private NestCommands() {
    }

    public static void register(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("eiof")
            .requires(source -> source.hasPermission(Commands.LEVEL_GAMEMASTERS));

        command.then(Commands.literal("nests")
            .executes(context -> showNearbyHomes(context.getSource(), DEFAULT_NESTS_RADIUS_BLOCKS))
            .then(Commands.argument(
                    "radius",
                    IntegerArgumentType.integer(1, MAXIMUM_NESTS_RADIUS_BLOCKS)
                )
                .executes(context -> showNearbyHomesAt(
                    context.getSource(),
                    new BlockPos(context.getSource().getPosition()),
                    IntegerArgumentType.getInteger(context, "radius")
                ))));

        command.then(Commands.literal("find-nests")
            .executes(context -> NestChunkScanner.start(
                context.getSource(),
                Math.min(DEFAULT_SCAN_RADIUS_BLOCKS, EyesOfIceAndFireConfig.NEST_SCAN_MAX_RADIUS.get())
            ))
            .then(Commands.argument(
                    "radius",
                    IntegerArgumentType.integer(1, EyesOfIceAndFireConfig.MAXIMUM_NEST_SCAN_RADIUS_BLOCKS)
                )
                .executes(context -> NestChunkScanner.start(
                    context.getSource(),
                    IntegerArgumentType.getInteger(context, "radius")
                ))));

        command.then(Commands.literal("cancel-nest-scan")
            .executes(context -> NestChunkScanner.cancel(context.getSource())));

        event.getDispatcher().register(command);
    }

    private static int showNearbyHomes(CommandSourceStack source, int radius) {
        return showNearbyHomesAt(source, new BlockPos(source.getPosition()), radius);
    }

    static int showNearbyHomesAt(CommandSourceStack source, BlockPos origin, int radius) {
        List<KnownDragonHomes.KnownHome> homes = KnownDragonHomes.get(source.getLevel())
            .findNearby(origin, radius);
        if (homes.isEmpty()) {
            source.sendFailure(new TranslatableComponent("command.eyesoficeandfire.nests.none", radius));
            return 0;
        }

        int displayedCount = Math.min(homes.size(), MAXIMUM_DISPLAYED_HOMES);
        source.sendSuccess(
            new TranslatableComponent(
                "command.eyesoficeandfire.nests.header",
                homes.size(),
                radius,
                displayedCount
            ),
            false
        );

        for (int i = 0; i < displayedCount; i++) {
            KnownDragonHomes.KnownHome home = homes.get(i);
            BlockPos position = home.position();
            source.sendSuccess(
                new TranslatableComponent(
                    "command.eyesoficeandfire.nests.entry",
                    new TextComponent(home.dragonType()),
                    clickableCoordinates(position),
                    Math.round(Math.sqrt(home.distanceSquared()))
                ),
                false
            );
        }

        return homes.size();
    }

    private static MutableComponent clickableCoordinates(BlockPos position) {
        String coordinates = String.format(
            Locale.ROOT,
            "%d, %d, %d",
            position.getX(),
            position.getY(),
            position.getZ()
        );
        String teleportCommand = String.format(
            Locale.ROOT,
            "/tp @s %d %d %d",
            position.getX(),
            position.getY(),
            position.getZ()
        );
        return new TextComponent(coordinates).withStyle(style -> style
            .withColor(ChatFormatting.AQUA)
            .withUnderlined(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, teleportCommand))
            .withHoverEvent(new HoverEvent(
                HoverEvent.Action.SHOW_TEXT,
                new TranslatableComponent("command.eyesoficeandfire.nests.teleport")
            )));
    }
}
