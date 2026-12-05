package com.blossom.flowers;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code here is safe.
@Mod(value = BlossomofFarmers.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = BlossomofFarmers.MODID, value = Dist.CLIENT)
public class BlossomofFarmersClient {
    private static final Identifier GOGGLES_HUD = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "textures/custom/goggles_overlay.png");
    private static final Identifier GOGGLES_HUD_LAYER = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "goggles_hud");
    private static final Identifier TEMPERATURE_HUD_LAYER = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "temperature_hud");
    private static final Identifier SNOWY_HUD = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "textures/custom/snowy_fullscreen.png");
    private static final Identifier SNOWY_HUD_LAYER = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "snowy_temperature_hud");
    private static final Identifier HOT_HUD = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "textures/custom/hot_fullscreen.png");
    private static final Identifier HOT_HUD_LAYER = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "hot_temperature_hud");
    private static final Identifier THIRST_HUD_LAYER = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "thirst_hud");
    private static final Identifier THIRST_HUD = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "textures/custom/thirst_bar.png");
    private static final KeyMapping.Category GOGGLES_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "goggles")
    );
    private static final KeyMapping ZOOM_GOGGLES = new KeyMapping(
            "key.blossomoffarmers.zoom_goggles",
            90,
            GOGGLES_CATEGORY
    );

    private static float gogglesFade;
    private static float gogglesZoom;
    private static float snowyHudFade;
    private static float hotHudFade;

    public BlossomofFarmersClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        BlossomofFarmers.LOGGER.info("HELLO FROM CLIENT SETUP");
        BlossomofFarmers.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
    }

    @SubscribeEvent
    static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(BlossomofFarmers.THREE_SLOT_FURNACE_MENU.get(), ThreeSlotFurnaceScreen::new);
        event.register(BlossomofFarmers.COOKING_POT_MENU.get(), CookingPotScreen::new);
    }

    @SubscribeEvent
    static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(GOGGLES_CATEGORY);
        event.register(ZOOM_GOGGLES);
    }

    @SubscribeEvent
    static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(GOGGLES_HUD_LAYER, (graphics, tickCounter) -> {
            if (gogglesFade <= 0.001F || !Config.GOGGLES_OVERLAY_ENABLED.get()) return;

            Minecraft minecraft = Minecraft.getInstance();
            int guiWidth = minecraft.getWindow().getGuiScaledWidth();
            int guiHeight = minecraft.getWindow().getGuiScaledHeight();
            float opacity = (float) Config.GOGGLES_OVERLAY_OPACITY.getAsDouble();
            int alpha = Mth.clamp((int) (gogglesFade * opacity * 255.0F), 0, 255);
            int color = (alpha << 24) | 0xFFFFFF;

            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    GOGGLES_HUD,
                    0, 0,
                    0.0F, 0.0F,
                    guiWidth, guiHeight,
                    512, 512,
                    512, 512,
                    color
            );
        });

        event.registerAboveAll(TEMPERATURE_HUD_LAYER, (graphics, tickCounter) -> {
            if (!Config.TEMPERATURE_HUD_ENABLED.get()) return;

            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.level == null) return;

            float temperature = TemperatureSystem.getDisplayedTemperature();
            String label = String.format(java.util.Locale.ROOT, "%.1f °C", temperature);
            int x = minecraft.getWindow().getGuiScaledWidth() - 8 - minecraft.font.width(label);
            int y = 8;
            graphics.text(minecraft.font, label, x, y, 0xFFFFFFFF, true);
        });

        event.registerAboveAll(SNOWY_HUD_LAYER, (graphics, tickCounter) -> {
            if (!Config.TEMPERATURE_SNOWY_HUD_ENABLED.get() || snowyHudFade <= 0.001F) return;

            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.level == null) return;

            int guiWidth = minecraft.getWindow().getGuiScaledWidth();
            int guiHeight = minecraft.getWindow().getGuiScaledHeight();
            float maxOpacity = (float) Config.TEMPERATURE_SNOWY_MAX_OPACITY.getAsDouble();
            int alpha = Mth.clamp((int) (snowyHudFade * maxOpacity * 255.0F), 0, 255);
            int color = (alpha << 24) | 0xFFFFFF;

            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    SNOWY_HUD,
                    0, 0,
                    0.0F, 0.0F,
                    guiWidth, guiHeight,
                    512, 512,
                    512, 512,
                    color
            );
        });

        event.registerAboveAll(HOT_HUD_LAYER, (graphics, tickCounter) -> {
            if (!Config.TEMPERATURE_HOT_HUD_ENABLED.get() || hotHudFade <= 0.001F) return;

            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null || minecraft.level == null) return;

            int guiWidth = minecraft.getWindow().getGuiScaledWidth();
            int guiHeight = minecraft.getWindow().getGuiScaledHeight();
            float maxOpacity = (float) Config.TEMPERATURE_HOT_MAX_OPACITY.getAsDouble();
            int alpha = Mth.clamp((int) (hotHudFade * maxOpacity * 255.0F), 0, 255);
            int color = (alpha << 24) | 0xFFFFFF;

            graphics.blit(
                    RenderPipelines.GUI_TEXTURED,
                    HOT_HUD,
                    0, 0,
                    0.0F, 0.0F,
                    guiWidth, guiHeight,
                    512, 512,
                    512, 512,
                    color
            );
        });

        event.registerAboveAll(THIRST_HUD_LAYER, (graphics, tickCounter) -> {
            if (!Config.THIRST_ENABLED.get()) return;

            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player == null) return;

            float maximum = (float) Config.THIRST_MAXIMUM.getAsDouble();
            float thirst = Math.max(0.0F, Math.min(maximum, minecraft.player.getData(BlossomofFarmers.THIRST)));
            int guiWidth = minecraft.getWindow().getGuiScaledWidth();
            int guiHeight = minecraft.getWindow().getGuiScaledHeight();

            int barWidth = 81;
            int barHeight = 9;
            int x = guiWidth / 2 + 11;
            int y = guiHeight - 49;

            graphics.fill(x - 1, y - 1, x + barWidth + 1, y + barHeight + 1, 0xCC101820);

            int filled = Mth.clamp(Math.round(barWidth * (thirst / maximum)), 0, barWidth);
            if (filled > 0) {
                graphics.blit(
                        RenderPipelines.GUI_TEXTURED,
                        THIRST_HUD,
                        x, y,
                        0.0F, 0.0F,
                        filled, barHeight,
                        81, 9,
                        81, 9,
                        0xFFFFFFFF
                );
            }
        });
    }

    @SubscribeEvent
    static void computeFov(ComputeFovModifierEvent event) {
        if (gogglesFade > 0.001F) {
            float zoomMultiplier = Mth.lerp(
                    gogglesFade,
                    1.0F,
                    gogglesZoom
            );
            event.setNewFovModifier(event.getFovModifier() * zoomMultiplier);
        }
    }

    @SubscribeEvent
    static void updateGogglesFade(ClientTickEvent.Post event) {
        if (gogglesZoom <= 0.001F) {
            gogglesZoom = (float) Config.GOGGLES_ZOOM_FOV.getAsDouble();
        }

        Minecraft minecraft = Minecraft.getInstance();
        boolean desired = isUsingGoggles(minecraft);
        float target = desired ? 1.0F : 0.0F;
        float transitionSpeed = (float) Config.GOGGLES_TRANSITION_SPEED.getAsDouble();

        if (gogglesFade < target) {
            gogglesFade = Mth.clamp(gogglesFade + transitionSpeed, 0.0F, target);
        } else if (gogglesFade > target) {
            gogglesFade = Mth.clamp(gogglesFade - transitionSpeed, target, 1.0F);
        }
    }

    @SubscribeEvent
    static void updateSnowyHudFade(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean desired = false;

        if (Config.TEMPERATURE_SNOWY_HUD_ENABLED.get()
                && minecraft.player != null
                && minecraft.level != null) {
            float temperature = TemperatureSystem.getDisplayedTemperature();
            desired = temperature <= Config.TEMPERATURE_SNOWY_THRESHOLD.getAsDouble();
        }

        float transitionSpeed = (float) Config.TEMPERATURE_SNOWY_FADE_SPEED.getAsDouble();
        float target = desired ? 1.0F : 0.0F;

        if (snowyHudFade < target) {
            snowyHudFade = Mth.clamp(snowyHudFade + transitionSpeed, 0.0F, target);
        } else if (snowyHudFade > target) {
            snowyHudFade = Mth.clamp(snowyHudFade - transitionSpeed, target, 1.0F);
        }
    }

    @SubscribeEvent
    static void updateHotHudFade(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean desired = false;

        if (Config.TEMPERATURE_HOT_HUD_ENABLED.get()
                && minecraft.player != null
                && minecraft.level != null) {
            float temperature = TemperatureSystem.getDisplayedTemperature();
            desired = temperature >= Config.TEMPERATURE_HOT_THRESHOLD.getAsDouble();
        }

        float transitionSpeed = (float) Config.TEMPERATURE_HOT_FADE_SPEED.getAsDouble();
        float target = desired ? 1.0F : 0.0F;

        if (hotHudFade < target) {
            hotHudFade = Mth.clamp(hotHudFade + transitionSpeed, 0.0F, target);
        } else if (hotHudFade > target) {
            hotHudFade = Mth.clamp(hotHudFade - transitionSpeed, target, 1.0F);
        }
    }

    @SubscribeEvent
    static void scrollGogglesZoom(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!isUsingGoggles(minecraft) || gogglesFade < 0.5F) return;

        double scroll = event.getScrollDeltaY();
        if (scroll == 0.0) return;

        float step = (float) Config.GOGGLES_SCROLL_STEP.getAsDouble();
        float minimum = (float) Config.GOGGLES_MIN_ZOOM.getAsDouble();

        // Positive Y is scrolling up. Lower multiplier means stronger zoom.
        gogglesZoom = Mth.clamp(
                gogglesZoom + (scroll > 0.0 ? -step : step),
                minimum,
                1.0F
        );
        event.setCanceled(true);
    }

    private static boolean isUsingGoggles(Minecraft minecraft) {
        return minecraft.player != null
                && ZOOM_GOGGLES.isDown()
                && minecraft.player.getItemBySlot(EquipmentSlot.HEAD).is(BlossomofFarmers.GOGGLES.get());
    }

    @SubscribeEvent
    static void smoothGogglesCamera(CalculatePlayerTurnEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (Config.GOGGLES_CAMERA_SMOOTHING.get()
                && isUsingGoggles(minecraft)
                && gogglesFade > 0.1F) {
            double strength = Config.GOGGLES_CAMERA_SMOOTHNESS.getAsDouble();
            event.setCinematicCameraEnabled(true);
            event.setMouseSensitivity(event.getMouseSensitivity() * (1.0 - strength * 0.65));
        }
    }

    private static double getEnvironmentalTemperature(Minecraft minecraft) {
        // Placeholder method for getting the environmental temperature
        // You should replace this with your actual temperature retrieval logic
        return 25.0;
    }

    @SubscribeEvent
    static void updateTemperature(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.level == null) return;

        TemperatureSystem.update(minecraft.level, minecraft.player.blockPosition());
    }
}
