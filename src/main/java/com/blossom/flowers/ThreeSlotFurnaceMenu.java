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

public class ThreeSlotFurnaceMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;

    public ThreeSlotFurnaceMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(5), new SimpleContainerData(3));
    }

    public ThreeSlotFurnaceMenu(int containerId, Inventory playerInventory, Container container) {
        this(containerId, playerInventory, container,
                container instanceof ContainerData data ? data : new SimpleContainerData(3));
    }

    public ThreeSlotFurnaceMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(BlossomofFarmers.THREE_SLOT_FURNACE_MENU.get(), containerId);
        checkContainerSize(container, 5);
        checkContainerDataCount(data, 3);
        this.container = container;
        this.data = data;

        container.startOpen(playerInventory.player);

        this.addSlot(new Slot(container, 0, 38, 17));
        this.addSlot(new Slot(container, 1, 56, 17));
        this.addSlot(new Slot(container, 2, 74, 17));
        this.addSlot(new Slot(container, 3, 56, 53));
        this.addSlot(new FurnaceResultSlot(playerInventory.player, container, 4, 116, 35));

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 8 + column * 18, 142));
        }

        this.addDataSlots(data);
    }

    @Override
    public boolean stillValid(Player player) {
        return container.stillValid(player);
    }

    public int getScaledArrowProgress() {
        int time = data.get(2);
        return time == 0 ? 0 : 24 * time / 100;
    }

    public int getScaledBurnProgress() {
        int burn = data.get(0);
        int duration = data.get(1);
        return duration == 0 || burn == 0 ? 0 : 13 * burn / duration;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack empty = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) return empty;

        ItemStack stack = slot.getItem();
        ItemStack result = stack.copy();

        if (index == 4) {
            if (!this.moveItemStackTo(stack, 5, 41, true)) return ItemStack.EMPTY;
            slot.onQuickCraft(stack, result);
        } else if (index > 4) {
            if (!this.moveItemStackTo(stack, 0, 4, false)) return ItemStack.EMPTY;
        } else if (!this.moveItemStackTo(stack, 5, 41, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();

        if (stack.getCount() == result.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, stack);
        return result;
    }
}
