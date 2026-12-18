package com.enderdevelopment.quickcrops;

import com.enderdevelopment.quickcrops.config.QuickCropsConfig;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * /quickcrops command: toggle the mod and tune the growth speed and radius.
 */
public final class QuickCropsCommand {
    private QuickCropsCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, QuickCropsConfig config) {
        dispatcher.register(Commands.literal("quickcrops")
                .then(Commands.literal("on")
                        .executes(ctx -> setEnabled(ctx.getSource(), config, true)))
                .then(Commands.literal("off")
                        .executes(ctx -> setEnabled(ctx.getSource(), config, false)))
                .then(Commands.literal("interval")
                        .then(Commands.argument("ticks", IntegerArgumentType.integer(QuickCropsConfig.MIN_INTERVAL_TICKS, QuickCropsConfig.MAX_INTERVAL_TICKS))
                                .executes(ctx -> setInterval(ctx.getSource(), config,
                                        IntegerArgumentType.getInteger(ctx, "ticks")))))
                .then(Commands.literal("radius")
                        .then(Commands.argument("blocks", IntegerArgumentType.integer(QuickCropsConfig.MIN_RADIUS, QuickCropsConfig.MAX_RADIUS))
                                .executes(ctx -> setRadius(ctx.getSource(), config,
                                        IntegerArgumentType.getInteger(ctx, "blocks")))))
                .then(Commands.literal("status")
                        .executes(ctx -> showStatus(ctx.getSource(), config))));
    }

    private static int setEnabled(CommandSourceStack source, QuickCropsConfig config, boolean enabled) {
        config.setEnabled(enabled);
        source.sendSuccess(() -> Component.literal("Quick Crops is now " + (enabled ? "enabled" : "disabled") + "."), true);
        return 1;
    }

    private static int setInterval(CommandSourceStack source, QuickCropsConfig config, int ticks) {
        config.setGrowthIntervalTicks(ticks);
        source.sendSuccess(() -> Component.literal("Crops now grow every " + ticks + " ticks."), true);
        return 1;
    }

    private static int setRadius(CommandSourceStack source, QuickCropsConfig config, int blocks) {
        config.setGrowthRadius(blocks);
        source.sendSuccess(() -> Component.literal("Growth radius is now " + blocks + " blocks."), true);
        return 1;
    }

    private static int showStatus(CommandSourceStack source, QuickCropsConfig config) {
        source.sendSuccess(() -> Component.literal("Quick Crops: " + (config.isEnabled() ? "enabled" : "disabled")
                + ", interval " + config.getGrowthIntervalTicks() + " ticks, radius "
                + config.getGrowthRadius() + " blocks."), false);
        return 1;
    }
}
