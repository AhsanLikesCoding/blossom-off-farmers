package com.blossom.flowers;

import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue LOG_DIRT_BLOCK = BUILDER
            .comment("Whether to log the dirt block on common setup")
            .define("logDirtBlock", true);

    public static final ModConfigSpec.IntValue MAGIC_NUMBER = BUILDER
            .comment("A magic number")
            .defineInRange("magicNumber", 42, 0, Integer.MAX_VALUE);

    public static final ModConfigSpec.ConfigValue<String> MAGIC_NUMBER_INTRODUCTION = BUILDER
            .comment("What you want the introduction message for the magic number")
            .define("magicNumberIntroduction", "The magic number is... ");

    public static final ModConfigSpec.ConfigValue<List<? extends String>> ITEM_STRINGS = BUILDER
            .comment("A list of items to log on common setup")
            .defineListAllowEmpty("items", List.of("minecraft:iron_ingot"), () -> "", Config::validateItemName);

    static {
        BUILDER.translation("blossomoffarmers.configuration.goggles");
        BUILDER.push("goggles");
    }

    public static final ModConfigSpec.BooleanValue GOGGLES_OVERLAY_ENABLED = BUILDER
            .translation("blossomoffarmers.configuration.goggles.overlayEnabled")
            .comment("Show the goggles lens overlay while zooming")
            .define("overlayEnabled", true);

    public static final ModConfigSpec.DoubleValue GOGGLES_ZOOM_FOV = BUILDER
            .translation("blossomoffarmers.configuration.goggles.zoomFovMultiplier")
            .comment("Final zoom multiplier. Lower values zoom farther")
            .defineInRange("zoomFovMultiplier", 0.10D, 0.02D, 1.00D);

    public static final ModConfigSpec.DoubleValue GOGGLES_TRANSITION_SPEED = BUILDER
            .translation("blossomoffarmers.configuration.goggles.transitionSpeed")
            .comment("Smooth zoom fade speed per game tick. Higher values are faster")
            .defineInRange("transitionSpeed", 0.12D, 0.02D, 0.50D);

    public static final ModConfigSpec.BooleanValue GOGGLES_CAMERA_SMOOTHING = BUILDER
            .translation("blossomoffarmers.configuration.goggles.cameraSmoothing")
            .comment("Use eased cinematic mouse movement while goggles are zoomed")
            .define("cameraSmoothing", true);

    public static final ModConfigSpec.DoubleValue GOGGLES_CAMERA_SMOOTHNESS = BUILDER
            .translation("blossomoffarmers.configuration.goggles.cameraSmoothness")
            .comment("Camera smoothing strength. Higher values feel smoother")
            .defineInRange("cameraSmoothness", 0.35D, 0.05D, 1.00D);

    public static final ModConfigSpec.DoubleValue GOGGLES_OVERLAY_OPACITY = BUILDER
            .translation("blossomoffarmers.configuration.goggles.overlayOpacity")
            .comment("Maximum opacity of the goggles lens overlay")
            .defineInRange("overlayOpacity", 1.00D, 0.10D, 1.00D);

    public static final ModConfigSpec.DoubleValue GOGGLES_SCROLL_STEP = BUILDER
            .translation("blossomoffarmers.configuration.goggles.scrollStep")
            .comment("How much each scroll notch changes the goggles zoom level")
            .defineInRange("scrollStep", 0.05D, 0.01D, 0.25D);

    public static final ModConfigSpec.DoubleValue GOGGLES_MIN_ZOOM = BUILDER
            .translation("blossomoffarmers.configuration.goggles.minimumZoom")
            .comment("Closest possible goggles zoom multiplier")
            .defineInRange("minimumZoom", 0.02D, 0.01D, 0.50D);

    static {
        BUILDER.pop();
    }

    static {
        BUILDER.translation("blossomoffarmers.configuration.temperature");
        BUILDER.push("temperature");
    }

    public static final ModConfigSpec.BooleanValue TEMPERATURE_ENABLED = BUILDER
            .translation("blossomoffarmers.configuration.temperature.enabled")
            .comment("Enable the biome and height based temperature system")
            .define("enabled", true);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_BIOME_SCALE = BUILDER
            .translation("blossomoffarmers.configuration.temperature.biomeScale")
            .comment("Degrees Celsius added or removed for each 1.0 difference from the neutral biome temperature (0.25)")
            .defineInRange("biomeScale", 40.0D, 0.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_HEIGHT_LAPSE = BUILDER
            .translation("blossomoffarmers.configuration.temperature.heightLapsePerBlock")
            .comment("Degrees Celsius lost per block above sea level; below sea level the temperature rises")
            .defineInRange("heightLapsePerBlock", 0.0065D, 0.0D, 0.10D);

    public static final ModConfigSpec.IntValue TEMPERATURE_SEA_LEVEL = BUILDER
            .translation("blossomoffarmers.configuration.temperature.seaLevel")
            .comment("Y level treated as the temperature sea level")
            .defineInRange("seaLevel", 63, -64, 320);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_MINIMUM = BUILDER
            .translation("blossomoffarmers.configuration.temperature.minimumTemperature")
            .comment("Lowest displayed environmental temperature in Celsius")
            .defineInRange("minimumTemperature", -40.0D, -273.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_MAXIMUM = BUILDER
            .translation("blossomoffarmers.configuration.temperature.maximumTemperature")
            .comment("Highest displayed environmental temperature in Celsius")
            .defineInRange("maximumTemperature", 50.0D, -273.0D, 200.0D);

    public static final ModConfigSpec.BooleanValue TEMPERATURE_HUD_ENABLED = BUILDER
            .translation("blossomoffarmers.configuration.temperature.hudEnabled")
            .comment("Display the local temperature on the in-game HUD")
            .define("hudEnabled", true);

    public static final ModConfigSpec.BooleanValue TEMPERATURE_SNOWY_HUD_ENABLED = BUILDER
            .translation("blossomoffarmers.configuration.temperature.snowyHudEnabled")
            .comment("Show a fullscreen snowy overlay when the environmental temperature is cold")
            .define("snowyHudEnabled", true);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_SNOWY_THRESHOLD = BUILDER
            .translation("blossomoffarmers.configuration.temperature.snowyThresholdCelsius")
            .comment("Show the snowy fullscreen HUD at or below this temperature in Celsius")
            .defineInRange("snowyThresholdCelsius", 10.0D, -273.0D, 200.0D);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_SNOWY_FADE_SPEED = BUILDER
            .translation("blossomoffarmers.configuration.temperature.snowyFadeSpeed")
            .comment("Snowy HUD opacity change per client tick; higher values fade faster")
            .defineInRange("snowyFadeSpeed", 0.025D, 0.005D, 1.0D);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_SNOWY_MAX_OPACITY = BUILDER
            .translation("blossomoffarmers.configuration.temperature.snowyMaxOpacity")
            .comment("Maximum opacity of the snowy fullscreen HUD")
            .defineInRange("snowyMaxOpacity", 0.75D, 0.05D, 1.0D);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_TRANSITION_SPEED = BUILDER
            .translation("blossomoffarmers.configuration.temperature.transitionSpeedCelsiusPerTick")
            .comment("Environmental temperature change in Celsius per client tick")
            .defineInRange("transitionSpeedCelsiusPerTick", 0.10D, 0.001D, 10.0D);

    public static final ModConfigSpec.BooleanValue TEMPERATURE_HOT_HUD_ENABLED = BUILDER
            .translation("blossomoffarmers.configuration.temperature.hotHudEnabled")
            .comment("Show a fullscreen hot overlay when the environmental temperature is high")
            .define("hotHudEnabled", true);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_HOT_THRESHOLD = BUILDER
            .translation("blossomoffarmers.configuration.temperature.hotThresholdCelsius")
            .comment("Show the hot fullscreen HUD at or above this temperature in Celsius")
            .defineInRange("hotThresholdCelsius", 40.0D, -273.0D, 200.0D);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_HOT_FADE_SPEED = BUILDER
            .translation("blossomoffarmers.configuration.temperature.hotFadeSpeed")
            .comment("Hot HUD opacity change per client tick; higher values fade faster")
            .defineInRange("hotFadeSpeed", 0.025D, 0.005D, 1.0D);

    public static final ModConfigSpec.DoubleValue TEMPERATURE_HOT_MAX_OPACITY = BUILDER
            .translation("blossomoffarmers.configuration.temperature.hotMaxOpacity")
            .comment("Maximum opacity of the hot fullscreen HUD")
            .defineInRange("hotMaxOpacity", 0.70D, 0.05D, 1.0D);

    static {
        BUILDER.pop();
    }

    static {
        BUILDER.translation("blossomoffarmers.configuration.thirst");
        BUILDER.push("thirst");
    }

    public static final ModConfigSpec.BooleanValue THIRST_ENABLED = BUILDER
            .translation("blossomoffarmers.configuration.thirst.enabled")
            .comment("Enable the thirst system")
            .define("enabled", true);

    public static final ModConfigSpec.DoubleValue THIRST_MAXIMUM = BUILDER
            .translation("blossomoffarmers.configuration.thirst.maximum")
            .comment("Maximum thirst value")
            .defineInRange("maximum", 20.0D, 1.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue THIRST_DRAIN_PER_SECOND = BUILDER
            .translation("blossomoffarmers.configuration.thirst.drainPerSecond")
            .comment("Thirst lost per second")
            .defineInRange("drainPerSecond", 0.05D, 0.0D, 10.0D);

    public static final ModConfigSpec.DoubleValue THIRST_SPRINT_DRAIN_PER_SECOND = BUILDER
            .translation("blossomoffarmers.configuration.thirst.sprintDrainPerSecond")
            .comment("Additional thirst lost per second while sprinting")
            .defineInRange("sprintDrainPerSecond", 0.08D, 0.0D, 10.0D);

    public static final ModConfigSpec.DoubleValue THIRST_WATER_RESTORE = BUILDER
            .translation("blossomoffarmers.configuration.thirst.waterRestore")
            .comment("Thirst restored by drinking a water bottle")
            .defineInRange("waterBottleRestore", 6.0D, 0.0D, 100.0D);

    public static final ModConfigSpec.DoubleValue THIRST_DAMAGE_INTERVAL_SECONDS = BUILDER
            .translation("blossomoffarmers.configuration.thirst.damageInterval")
            .comment("Seconds between dehydration damage at zero thirst")
            .defineInRange("damageIntervalSeconds", 2.0D, 0.5D, 60.0D);

    public static final ModConfigSpec.DoubleValue THIRST_DAMAGE = BUILDER
            .translation("blossomoffarmers.configuration.thirst.damage")
            .comment("Damage taken each dehydration interval at zero thirst")
            .defineInRange("damage", 1.0D, 0.5D, 20.0D);

    static {
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(Identifier.parse(itemName));
    }
}
