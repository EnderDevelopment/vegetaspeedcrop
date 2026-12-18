package com.enderdevelopment.quickcrops;

import com.enderdevelopment.quickcrops.config.QuickCropsConfig;
import com.enderdevelopment.quickcrops.growth.CropGrowthHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Quick Crops: makes crops grow very quickly around players.
 */
public class QuickCrops implements ModInitializer {
    public static final String MOD_ID = "quickcrops";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private final QuickCropsConfig config = new QuickCropsConfig();
    private final CropGrowthHandler growthHandler = new CropGrowthHandler(config);

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                QuickCropsCommand.register(dispatcher, config));

        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.isClientSide()) {
                return;
            }
            growthHandler.tick(level);
        });

        LOGGER.info("Quick Crops initialized: crops grow every {} ticks within {} blocks of players (enabled: {})",
                config.getGrowthIntervalTicks(), config.getGrowthRadius(), config.isEnabled());
    }
}
