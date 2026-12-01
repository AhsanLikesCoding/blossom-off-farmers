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
        BUILDER.push("goggles");
    }

    public static final ModConfigSpec.BooleanValue GOGGLES_OVERLAY_ENABLED = BUILDER
            .comment("Show the goggles lens overlay while zooming")
            .define("overlayEnabled", true);

    public static final ModConfigSpec.DoubleValue GOGGLES_ZOOM_FOV = BUILDER
            .comment("Final zoom multiplier. Lower values zoom farther")
            .defineInRange("zoomFovMultiplier", 0.10D, 0.02D, 1.00D);

    public static final ModConfigSpec.DoubleValue GOGGLES_TRANSITION_SPEED = BUILDER
            .comment("Smooth zoom fade speed per game tick. Higher values are faster")
            .defineInRange("transitionSpeed", 0.12D, 0.02D, 0.50D);

    public static final ModConfigSpec.DoubleValue GOGGLES_OVERLAY_OPACITY = BUILDER
            .comment("Maximum opacity of the goggles lens overlay")
            .defineInRange("overlayOpacity", 1.00D, 0.10D, 1.00D);

    public static final ModConfigSpec.BooleanValue GOGGLES_CAMERA_SMOOTHING = BUILDER
            .comment("Use eased cinematic mouse movement while goggles are zoomed")
            .define("cameraSmoothing", true);

    public static final ModConfigSpec.DoubleValue GOGGLES_CAMERA_SMOOTHNESS = BUILDER
            .comment("Camera smoothing strength. Higher values feel smoother")
            .defineInRange("cameraSmoothness", 0.35D, 0.05D, 1.00D);

    public static final ModConfigSpec.DoubleValue GOGGLES_SCROLL_STEP = BUILDER
            .comment("How much each scroll notch changes the goggles zoom level")
            .defineInRange("scrollStep", 0.05D, 0.01D, 0.25D);

    public static final ModConfigSpec.DoubleValue GOGGLES_MIN_ZOOM = BUILDER
            .comment("Closest possible goggles zoom multiplier")
            .defineInRange("minimumZoom", 0.02D, 0.01D, 0.50D);

    static {
        BUILDER.pop();
    }

    static final ModConfigSpec SPEC = BUILDER.build();

    private static boolean validateItemName(final Object obj) {
        return obj instanceof String itemName && BuiltInRegistries.ITEM.containsKey(Identifier.parse(itemName));
    }
}
