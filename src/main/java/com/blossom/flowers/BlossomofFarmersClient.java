package com.blossom.flowers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// This class will not load on dedicated servers. Accessing client side code here is safe.
@Mod(value = BlossomofFarmers.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = BlossomofFarmers.MODID, value = Dist.CLIENT)
public class BlossomofFarmersClient {
    private static final Identifier GOGGLES_HUD = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "custom/goggles_overlay");
    private static final Identifier GOGGLES_HUD_LAYER = Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "goggles_hud");
    private static final KeyMapping.Category GOGGLES_CATEGORY = KeyMapping.Category.register(
            Identifier.fromNamespaceAndPath(BlossomofFarmers.MODID, "goggles")
    );
    private static final KeyMapping ZOOM_GOGGLES = new KeyMapping(
            "key.blossomoffarmers.zoom_goggles",
            90,
            GOGGLES_CATEGORY
    );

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
            Minecraft minecraft = Minecraft.getInstance();
            if (isUsingGoggles(minecraft)) {
                int guiWidth = minecraft.getWindow().getGuiScaledWidth();
                int guiHeight = minecraft.getWindow().getGuiScaledHeight();
                int borderWidth = Math.max(3, Math.min(guiWidth, guiHeight) / 120);
                int golden = 0xFFFFD700;

                graphics.fill(0, 0, guiWidth, borderWidth, golden);
                graphics.fill(0, guiHeight - borderWidth, guiWidth, guiHeight, golden);
                graphics.fill(0, 0, borderWidth, guiHeight, golden);
                graphics.fill(guiWidth - borderWidth, 0, guiWidth, guiHeight, golden);
            }
        });
    }

    @SubscribeEvent
    static void computeFov(ComputeFovModifierEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (isUsingGoggles(minecraft)) {
            event.setNewFovModifier(event.getFovModifier() * 0.10f);
        }
    }

    private static boolean isUsingGoggles(Minecraft minecraft) {
        return minecraft.player != null
                && ZOOM_GOGGLES.isDown()
                && minecraft.player.getItemBySlot(EquipmentSlot.HEAD).is(BlossomofFarmers.GOGGLES.get());
    }
}
