package com.enderdevelopment.quickcrops.config;

/**
 * Runtime configuration for Quick Crops. Values can be changed in game
 * with /quickcrops and are not persisted (defaults are used each launch).
 */
public class QuickCropsConfig {
    public static final int MIN_INTERVAL_TICKS = 1;
    public static final int MAX_INTERVAL_TICKS = 1200;
    public static final int MIN_RADIUS = 8;
    public static final int MAX_RADIUS = 128;

    private boolean enabled = true;
    private int growthIntervalTicks = 20;
    private int growthRadius = 32;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public int getGrowthIntervalTicks() {
        return growthIntervalTicks;
    }

    public void setGrowthIntervalTicks(int growthIntervalTicks) {
        this.growthIntervalTicks = Math.clamp(growthIntervalTicks, MIN_INTERVAL_TICKS, MAX_INTERVAL_TICKS);
    }

    public int getGrowthRadius() {
        return growthRadius;
    }

    public void setGrowthRadius(int growthRadius) {
        this.growthRadius = Math.clamp(growthRadius, MIN_RADIUS, MAX_RADIUS);
    }
}
