package com.blossom.flowers;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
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
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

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
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, MODID);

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

    // Butter Churner block, block entity, and dairy items
    public static final DeferredBlock<ButterChurnerBlock> BUTTER_CHURNER_BLOCK = BLOCKS.registerBlock(
            "butter_churner",
            ButterChurnerBlock::new,
            properties -> properties.mapColor(MapColor.WOOD).strength(2.5f).sound(SoundType.WOOD).noOcclusion()
    );
    public static final DeferredItem<BlockItem> BUTTER_CHURNER_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "butter_churner",
            BUTTER_CHURNER_BLOCK
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ButterChurnerBlockEntity>> BUTTER_CHURNER_BE = BLOCK_ENTITY_TYPES.register(
            "butter_churner",
            () -> new BlockEntityType<>(ButterChurnerBlockEntity::new, BUTTER_CHURNER_BLOCK.get())
    );
    public static final DeferredItem<Item> BUTTER = ITEMS.registerSimpleItem(
            "butter",
            properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(3)
                    .saturationModifier(0.6f)
                    .build())
    );
    public static final DeferredItem<Item> BUTTERMILK_BOTTLE = ITEMS.registerSimpleItem(
            "buttermilk_bottle",
            properties -> properties
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.4f).alwaysEdible().build(), Consumables.DEFAULT_DRINK)
                    .usingConvertsTo(Items.GLASS_BOTTLE)
                    .craftRemainder(Items.GLASS_BOTTLE)
                    .stacksTo(16)
    );

    // Beef Mincer block, block entity, and mince items
    public static final DeferredBlock<BeefMincerBlock> BEEF_MINCER_BLOCK = BLOCKS.registerBlock(
            "beef_mincer",
            BeefMincerBlock::new,
            properties -> properties.mapColor(MapColor.METAL).strength(3.0f).sound(SoundType.METAL).noOcclusion()
    );
    public static final DeferredItem<BlockItem> BEEF_MINCER_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "beef_mincer",
            BEEF_MINCER_BLOCK
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeefMincerBlockEntity>> BEEF_MINCER_BE = BLOCK_ENTITY_TYPES.register(
            "beef_mincer",
            () -> new BlockEntityType<>(BeefMincerBlockEntity::new, BEEF_MINCER_BLOCK.get())
    );
    public static final DeferredItem<Item> MUTTON_MINCE = ITEMS.registerSimpleItem("mutton_mince");
    public static final DeferredItem<Item> PORK_MINCE = ITEMS.registerSimpleItem("pork_mince");

    // Cutting Board, Kitchen Knife, and Meat Cuts
    public static final DeferredBlock<CuttingBoardBlock> CUTTING_BOARD_BLOCK = BLOCKS.registerBlock(
            "cutting_board",
            CuttingBoardBlock::new,
            properties -> properties.mapColor(MapColor.WOOD).strength(1.5f).sound(SoundType.WOOD).noOcclusion()
    );
    public static final DeferredItem<BlockItem> CUTTING_BOARD_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "cutting_board",
            CUTTING_BOARD_BLOCK
    );
    public static final DeferredItem<Item> KITCHEN_KNIFE = ITEMS.registerSimpleItem(
            "kitchen_knife",
            properties -> properties.durability(250).stacksTo(1)
    );
    public static final DeferredItem<Item> BEEF_CUTS = ITEMS.registerSimpleItem(
            "beef_cuts",
            properties -> properties.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).build())
    );
    public static final DeferredItem<Item> PORK_CUTS = ITEMS.registerSimpleItem(
            "pork_cuts",
            properties -> properties.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).build())
    );
    public static final DeferredItem<Item> MUTTON_CUTS = ITEMS.registerSimpleItem(
            "mutton_cuts",
            properties -> properties.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).build())
    );
    public static final DeferredItem<Item> CHICKEN_CUTS = ITEMS.registerSimpleItem(
            "chicken_cuts",
            properties -> properties.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).build())
    );
    public static final DeferredItem<Item> RABBIT_CUTS = ITEMS.registerSimpleItem(
            "rabbit_cuts",
            properties -> properties.food(new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).build())
    );

    // Cooking Pot block, block entity, menu, and soup dish
    public static final DeferredBlock<CookingPotBlock> COOKING_POT_BLOCK = BLOCKS.registerBlock(
            "cooking_pot",
            CookingPotBlock::new,
            properties -> properties.mapColor(MapColor.METAL).strength(2.5f).sound(SoundType.METAL).noOcclusion()
    );
    public static final DeferredItem<BlockItem> COOKING_POT_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "cooking_pot",
            COOKING_POT_BLOCK
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CookingPotBlockEntity>> COOKING_POT_BE = BLOCK_ENTITY_TYPES.register(
            "cooking_pot",
            () -> new BlockEntityType<>(CookingPotBlockEntity::new, COOKING_POT_BLOCK.get())
    );
    public static final DeferredHolder<MenuType<?>, MenuType<CookingPotMenu>> COOKING_POT_MENU = MENUS.register(
            "cooking_pot",
            () -> new MenuType<>(CookingPotMenu::new, FeatureFlags.VANILLA_SET)
    );
    public static final DeferredItem<Item> SPINACH_BEEF_SOUP = ITEMS.registerSimpleItem(
            "spinach_beef_soup",
            properties -> properties
                    .food(new FoodProperties.Builder().nutrition(9).saturationModifier(0.8f).build())
                    .usingConvertsTo(Items.BOWL)
                    .stacksTo(16)
    );

    // Stove block (cooks items like a campfire and heats the Cooking Pot on top)
    public static final DeferredBlock<StoveBlock> STOVE_BLOCK = BLOCKS.registerBlock(
            "stove",
            StoveBlock::new,
            properties -> properties
                    .mapColor(MapColor.COLOR_RED)
                    .strength(3.0f)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> state.getValue(StoveBlock.LIT) ? 13 : 0)
    );
    public static final DeferredItem<BlockItem> STOVE_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "stove",
            STOVE_BLOCK
    );
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StoveBlockEntity>> STOVE_BE = BLOCK_ENTITY_TYPES.register(
            "stove",
            () -> new BlockEntityType<>(StoveBlockEntity::new, STOVE_BLOCK.get())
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
    public static final DeferredItem<Item> BEEF_MINCE_NAAN = ITEMS.registerSimpleItem("beef_mince_naan", p -> p.food(new FoodProperties.Builder()
            .nutrition(8)
            .saturationModifier(0.8f)
            .build()));

    // Crops: Corn, Oats, Barley
    private static BlockBehaviour.Properties cropProperties(BlockBehaviour.Properties properties) {
        return properties
                .mapColor(MapColor.PLANT)
                .noCollision()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP);
    }

    public static final DeferredBlock<ModCropBlock> CORN_CROP = BLOCKS.registerBlock(
            "corn_crop",
            properties -> new ModCropBlock(properties, () -> BlossomofFarmers.CORN_SEEDS.get()),
            BlossomofFarmers::cropProperties
    );
    public static final DeferredBlock<ModCropBlock> OAT_CROP = BLOCKS.registerBlock(
            "oat_crop",
            properties -> new ModCropBlock(properties, () -> BlossomofFarmers.OAT_SEEDS.get()),
            BlossomofFarmers::cropProperties
    );
    public static final DeferredBlock<ModCropBlock> BARLEY_CROP = BLOCKS.registerBlock(
            "barley_crop",
            properties -> new ModCropBlock(properties, () -> BlossomofFarmers.BARLEY_SEEDS.get()),
            BlossomofFarmers::cropProperties
    );
    public static final DeferredBlock<ModCropBlock> GREEN_CHILI_CROP = BLOCKS.registerBlock(
            "green_chili_crop",
            properties -> new ModCropBlock(properties, () -> BlossomofFarmers.GREEN_CHILI_SEEDS.get()),
            BlossomofFarmers::cropProperties
    );
    public static final DeferredBlock<ModCropBlock> BELL_PEPPER_CROP = BLOCKS.registerBlock(
            "bell_pepper_crop",
            properties -> new ModCropBlock(properties, () -> BlossomofFarmers.BELL_PEPPER_SEEDS.get()),
            BlossomofFarmers::cropProperties
    );
    public static final DeferredBlock<ModCropBlock> SPINACH_CROP = BLOCKS.registerBlock(
            "spinach_crop",
            properties -> new ModCropBlock(properties, () -> BlossomofFarmers.SPINACH_SEEDS.get()),
            BlossomofFarmers::cropProperties
    );
    public static final DeferredBlock<ModCropBlock> FENUGREEK_CROP = BLOCKS.registerBlock(
            "fenugreek_crop",
            properties -> new ModCropBlock(properties, () -> BlossomofFarmers.FENUGREEK_SEEDS.get()),
            BlossomofFarmers::cropProperties
    );
    public static final DeferredBlock<ModCropBlock> MUSTARD_CROP = BLOCKS.registerBlock(
            "mustard_crop",
            properties -> new ModCropBlock(properties, () -> BlossomofFarmers.MUSTARD_SEEDS.get()),
            BlossomofFarmers::cropProperties
    );

    public static final DeferredItem<BlockItem> CORN_SEEDS = ITEMS.registerItem(
            "corn_seeds",
            properties -> new BlockItem(CORN_CROP.get(), properties.useItemDescriptionPrefix())
    );
    public static final DeferredItem<BlockItem> OAT_SEEDS = ITEMS.registerItem(
            "oat_seeds",
            properties -> new BlockItem(OAT_CROP.get(), properties.useItemDescriptionPrefix())
    );
    public static final DeferredItem<BlockItem> BARLEY_SEEDS = ITEMS.registerItem(
            "barley_seeds",
            properties -> new BlockItem(BARLEY_CROP.get(), properties.useItemDescriptionPrefix())
    );
    public static final DeferredItem<BlockItem> GREEN_CHILI_SEEDS = ITEMS.registerItem(
            "green_chili_seeds",
            properties -> new BlockItem(GREEN_CHILI_CROP.get(), properties.useItemDescriptionPrefix())
    );
    public static final DeferredItem<BlockItem> BELL_PEPPER_SEEDS = ITEMS.registerItem(
            "bell_pepper_seeds",
            properties -> new BlockItem(BELL_PEPPER_CROP.get(), properties.useItemDescriptionPrefix())
    );
    public static final DeferredItem<BlockItem> SPINACH_SEEDS = ITEMS.registerItem(
            "spinach_seeds",
            properties -> new BlockItem(SPINACH_CROP.get(), properties.useItemDescriptionPrefix())
    );
    public static final DeferredItem<BlockItem> FENUGREEK_SEEDS = ITEMS.registerItem(
            "fenugreek_seeds",
            properties -> new BlockItem(FENUGREEK_CROP.get(), properties.useItemDescriptionPrefix())
    );
    public static final DeferredItem<BlockItem> MUSTARD_SEEDS = ITEMS.registerItem(
            "mustard_seeds",
            properties -> new BlockItem(MUSTARD_CROP.get(), properties.useItemDescriptionPrefix())
    );

    public static final DeferredItem<Item> CORN_COB = ITEMS.registerSimpleItem(
            "corn_cob",
            properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(2)
                    .saturationModifier(0.3f)
                    .build())
    );
    public static final DeferredItem<Item> OATS = ITEMS.registerSimpleItem("oats");
    public static final DeferredItem<Item> BARLEY = ITEMS.registerSimpleItem("barley");
    public static final DeferredItem<Item> GREEN_CHILI = ITEMS.registerSimpleItem(
            "green_chili",
            properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(1)
                    .saturationModifier(0.2f)
                    .build())
    );
    public static final DeferredItem<Item> BELL_PEPPER = ITEMS.registerSimpleItem(
            "bell_pepper",
            properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(3)
                    .saturationModifier(0.4f)
                    .build())
    );
    public static final DeferredItem<Item> SPINACH = ITEMS.registerSimpleItem(
            "spinach",
            properties -> properties.food(new FoodProperties.Builder()
                    .nutrition(2)
                    .saturationModifier(0.3f)
                    .build())
    );
    public static final DeferredItem<Item> FENUGREEK = ITEMS.registerSimpleItem("fenugreek");
    public static final DeferredItem<Item> MUSTARD = ITEMS.registerSimpleItem("mustard");

    public static final DeferredItem<Item> GOGGLES = ITEMS.registerSimpleItem(
            "goggles",
            properties -> properties
                    .stacksTo(1)
                    .component(
                            DataComponents.EQUIPPABLE,
                            Equippable.builder(EquipmentSlot.HEAD)
                                    .setAsset(ResourceKey.create(
                                            EquipmentAssets.ROOT_ID,
                                            Identifier.fromNamespaceAndPath(MODID, "goggles")
                                    ))
                                    .build()
                    )
    );

    // Creates a creative tab with the id "blossomoffarmers:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("example_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.blossomoffarmers")) //The language key for the title of your example item
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> EXAMPLE_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(EXAMPLE_ITEM.get());// Add the example item to the tab. For your own tabs, this method is preferred over the event
            }).build());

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
                output.accept(MUTTON_MINCE);
                output.accept(PORK_MINCE);
                output.accept(BUTTER);
                output.accept(BEEF_MINCE_NAAN);
                output.accept(THREE_SLOT_FURNACE_BLOCK_ITEM);
                output.accept(BUTTER_CHURNER_BLOCK_ITEM);
                output.accept(BEEF_MINCER_BLOCK_ITEM);
                output.accept(CUTTING_BOARD_BLOCK_ITEM);
                output.accept(COOKING_POT_BLOCK_ITEM);
                output.accept(STOVE_BLOCK_ITEM);
                output.accept(KITCHEN_KNIFE);
                output.accept(SPINACH_BEEF_SOUP);
                output.accept(BEEF_CUTS);
                output.accept(PORK_CUTS);
                output.accept(MUTTON_CUTS);
                output.accept(CHICKEN_CUTS);
                output.accept(RABBIT_CUTS);
                output.accept(BUTTERMILK_BOTTLE);
                output.accept(CORN_SEEDS);
                output.accept(CORN_COB);
                output.accept(OAT_SEEDS);
                output.accept(OATS);
                output.accept(BARLEY_SEEDS);
                output.accept(BARLEY);
                output.accept(GREEN_CHILI_SEEDS);
                output.accept(GREEN_CHILI);
                output.accept(BELL_PEPPER_SEEDS);
                output.accept(BELL_PEPPER);
                output.accept(SPINACH_SEEDS);
                output.accept(SPINACH);
                output.accept(FENUGREEK_SEEDS);
                output.accept(FENUGREEK);
                output.accept(MUSTARD_SEEDS);
                output.accept(MUSTARD);
                output.accept(GOGGLES);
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
        ATTACHMENT_TYPES.register(modEventBus);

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

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Float>> THIRST = ATTACHMENT_TYPES.register("thirst", () ->
            AttachmentType.builder(() -> (float) Config.THIRST_MAXIMUM.getAsDouble())
                    .serialize(new IAttachmentSerializer<>() {
                        @Override
                        public Float read(net.neoforged.neoforge.attachment.IAttachmentHolder holder, ValueInput input) {
                            return input.getFloatOr("value", (float) Config.THIRST_MAXIMUM.getAsDouble());
                        }

                        @Override
                        public boolean write(Float attachment, ValueOutput output) {
                            output.putFloat("value", attachment);
                            return true;
                        }
                    })
                    .sync(ByteBufCodecs.FLOAT)
                    .build());

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!Config.THIRST_ENABLED.get() || !(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.isCreative() || player.isSpectator()) return;

        float maximum = (float) Config.THIRST_MAXIMUM.getAsDouble();
        float thirst = Math.max(0.0F, Math.min(maximum, player.getData(THIRST)));
        float drainPerSecond = (float) Config.THIRST_DRAIN_PER_SECOND.getAsDouble();
        if (player.isSprinting()) {
            drainPerSecond += (float) Config.THIRST_SPRINT_DRAIN_PER_SECOND.getAsDouble();
        }

        float newThirst = Math.max(0.0F, thirst - drainPerSecond / 20.0F);
        if (newThirst != thirst) {
            player.setData(THIRST, newThirst);
            if (player.tickCount % 10 == 0 || newThirst <= 0.0F) {
                player.syncData(THIRST);
            }
        }

        if (newThirst <= 0.0F && player.level() instanceof ServerLevel serverLevel) {
            int intervalTicks = Math.max(10, (int) (Config.THIRST_DAMAGE_INTERVAL_SECONDS.getAsDouble() * 20.0D));
            if (player.tickCount % intervalTicks == 0) {
                player.hurtServer(serverLevel, player.damageSources().dryOut(), (float) Config.THIRST_DAMAGE.getAsDouble());
            }
        }
    }

    @SubscribeEvent
    public void onDrinkFinished(LivingEntityUseItemEvent.Finish event) {
        if (!Config.THIRST_ENABLED.get() || !(event.getEntity() instanceof ServerPlayer player)) return;

        if (!event.getItem().is(Items.POTION)) return;
        PotionContents contents = event.getItem().get(DataComponents.POTION_CONTENTS);
        if (contents == null || !contents.is(Potions.WATER)) return;

        float maximum = (float) Config.THIRST_MAXIMUM.getAsDouble();
        float thirst = player.getData(THIRST);
        float restored = (float) Config.THIRST_WATER_RESTORE.getAsDouble();
        float newThirst = Math.min(maximum, thirst + restored);
        player.setData(THIRST, newThirst);
        player.syncData(THIRST);
    }
}
