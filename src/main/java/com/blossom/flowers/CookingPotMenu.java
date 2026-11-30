package com.blossom.flowers;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class CookingPotMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public CookingPotMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(CookingPotBlockEntity.TOTAL_SLOTS), new SimpleContainerData(2));
    }

    public CookingPotMenu(int containerId, Inventory playerInventory, Container container) {
        this(containerId, playerInventory, container,
                container instanceof ContainerData d ? d : new SimpleContainerData(2));
    }

    public CookingPotMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(BlossomofFarmers.COOKING_POT_MENU.get(), containerId);
        checkContainerSize(container, CookingPotBlockEntity.TOTAL_SLOTS);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;

        container.startOpen(playerInventory.player);

        // 6 ingredient input slots (3 columns x 2 rows)
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                this.addSlot(new Slot(container, row * 3 + col, 26 + col * 18, 17 + row * 18));
            }
        }

        // Output slot
        this.addSlot(new FurnaceResultSlot(playerInventory.player, container, CookingPotBlockEntity.OUTPUT_SLOT, 116, 35));

        // Player inventory
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        // Hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }

        this.addDataSlots(data);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    public int getScaledArrowProgress() {
        int time = data.get(0);
        return time == 0 ? 0 : 24 * time / CookingPotBlockEntity.MAX_COOK_TIME;
    }

    public boolean isHeated() {
        return data.get(1) != 0;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) return empty;

        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();

        int outputIdx = CookingPotBlockEntity.OUTPUT_SLOT;
        int invStart = CookingPotBlockEntity.TOTAL_SLOTS;
        int invEnd = invStart + 36;

        if (index == outputIdx) {
            if (!this.moveItemStackTo(stack, invStart, invEnd, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, result);
        } else if (index >= invStart) {
            if (!this.moveItemStackTo(stack, 0, CookingPotBlockEntity.INPUT_COUNT, false)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(stack, invStart, invEnd, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();

        if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return result;
    }
}
