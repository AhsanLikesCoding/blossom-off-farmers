package com.blossom.flowers;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(BlossomofFarmers.MODID)
public class BlossomofFarmers {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "blossomoffarmers";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "blossomoffarmers" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "blossomoffarmers" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "blossomoffarmers" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(BuiltInRegistries.MENU, MODID);

    // Creates a new Block with the id "blossomoffarmers:example_block", combining the namespace and path
    public static final DeferredBlock<Block> EXAMPLE_BLOCK = BLOCKS.registerSimpleBlock("example_block", p -> p.mapColor(MapColor.STONE));
    // Creates a new BlockItem with the id "blossomoffarmers:example_block", combining the namespace and path
    public static final DeferredItem<BlockItem> EXAMPLE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("example_block", EXAMPLE_BLOCK);

    public static final DeferredBlock<ThreeSlotFurnaceBlock> THREE_SLOT_FURNACE_BLOCK = BLOCKS.registerBlock(
            "three_slot_furnace",
            ThreeSlotFurnaceBlock::new,
            properties -> properties.mapColor(MapColor.METAL)
    );
    public static final DeferredItem<BlockItem> THREE_SLOT_FURNACE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "three_slot_furnace",
            THREE_SLOT_FURNACE_BLOCK
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThreeSlotFurnaceBlockEntity>> THREE_SLOT_FURNACE_BE = BLOCK_ENTITY_TYPES.register(
            "three_slot_furnace",
            () -> new BlockEntityType<>(ThreeSlotFurnaceBlockEntity::new, THREE_SLOT_FURNACE_BLOCK.get())
    );
    public static final DeferredHolder<MenuType<?>, MenuType<ThreeSlotFurnaceMenu>> THREE_SLOT_FURNACE_MENU = MENUS.register(
            "three_slot_furnace",
            () -> new MenuType<>(ThreeSlotFurnaceMenu::new, FeatureFlags.VANILLA_SET)
    );

    // Creates a new food item with the id "blossomoffarmers:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> EXAMPLE_ITEM = ITEMS.registerSimpleItem("example_item", p -> p.food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));
    public static final DeferredItem<Item> BLOSSOM_ICON = ITEMS.registerSimpleItem("blossom_icon");

    public static final DeferredItem<Item> RAW_NAAN = ITEMS.registerSimpleItem("raw_naan");
    public static final DeferredItem<Item> NAAN = ITEMS.registerSimpleItem("naan", p -> p.food(new FoodProperties.Builder()
            .nutrition(5)
            .saturationModifier(0.6f)
            .build()));
    public static final DeferredItem<Item> BEEF_MINCE = ITEMS.registerSimpleItem("beef_mince");
    public static final DeferredItem<Item> BUTTER = ITEMS.registerSimpleItem("butter");
    public static final DeferredItem<Item> BEEF_MINCE_NAAN = ITEMS.registerSimpleItem("beef_mince_naan", p -> p.food(new FoodProperties.Builder()
            .nutrition(8)
            .saturationModifier(0.8f)
            .build()));

    // Dedicated creative tab for all Blossom of Farmer's content
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BLOSSOM_TAB = CREATIVE_MODE_TABS.register("blossom_of_farmers", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.blossomoffarmers"))
            .icon(() -> BLOSSOM_ICON.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(EXAMPLE_BLOCK_ITEM);
                output.accept(EXAMPLE_ITEM);
                output.accept(RAW_NAAN);
                output.accept(NAAN);
                output.accept(BEEF_MINCE);
                output.accept(BUTTER);
                output.accept(BEEF_MINCE_NAAN);
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public BlossomofFarmers(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        BLOCKS.register(modEventBus);
        ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);
        BLOCK_ENTITY_TYPES.register(modEventBus);
        MENUS.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());
        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("HELLO from server starting");
    }
}
