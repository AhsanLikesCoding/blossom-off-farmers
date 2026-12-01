package com.blossom.flowers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.InputEvent;

// This class will not load on dedicated servers. Accessing client side code here is safe.
@Mod(value = BlossomofFarmers.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = BlossomofFarmers.MODID, value = Dist.CLIENT)
public class BlossomofFarmersClient {
    private static final Identifier GOGGLES_HUD = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "textures/custom/goggles_overlay.png");
    private static final Identifier GOGGLES_HUD_LAYER = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "goggles_hud");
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
}
