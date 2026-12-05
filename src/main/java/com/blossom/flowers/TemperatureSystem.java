package com.blossom.flowers;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class TemperatureSystem {
    private TemperatureSystem() {
    }

    private static float displayedTemperature = 20.0F;

    public static float calculate(Level level, BlockPos position) {
        if (!Config.TEMPERATURE_ENABLED.get()) {
            return 20.0F;
        }

        float biomeTemperature = level.getBiome(position).value().getBaseTemperature();
        double biomeCelsius = 20.0D
                + (biomeTemperature - 0.25D)
                * Config.TEMPERATURE_BIOME_SCALE.getAsDouble();

        int seaLevel = Config.TEMPERATURE_SEA_LEVEL.getAsInt();
        int heightAboveSea = position.getY() - seaLevel;
        double heightChange = heightAboveSea * Config.TEMPERATURE_HEIGHT_LAPSE.getAsDouble();

        double minimum = Config.TEMPERATURE_MINIMUM.getAsDouble();
        double maximum = Config.TEMPERATURE_MAXIMUM.getAsDouble();
        return (float) Math.max(minimum, Math.min(maximum, biomeCelsius - heightChange));
    }

    public static void update(Level level, BlockPos position) {
        float target = calculate(level, position);
        if (!Float.isFinite(displayedTemperature)) {
            displayedTemperature = target;
            return;
        }

        float transition = (float) Config.TEMPERATURE_TRANSITION_SPEED.getAsDouble();
        if (displayedTemperature < target) {
            displayedTemperature = Math.min(target, displayedTemperature + transition);
        } else if (displayedTemperature > target) {
            displayedTemperature = Math.max(target, displayedTemperature - transition);
        }
    }

    public static float getDisplayedTemperature() {
        return displayedTemperature;
    }
}
