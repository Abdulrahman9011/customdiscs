package net.customdiscs;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ArrayPropertyDelegate;
import net.minecraft.screen.PropertyDelegate;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

public class AutoJukeboxScreenHandler extends ScreenHandler {

    public static final int DISC_SLOTS = 18;
    public static final int DISC_COLS = 9;

    private final Inventory inventory;
    private final PropertyDelegate propertyDelegate;

    /** Client-side constructor (server syncs the real contents automatically). */
    public AutoJukeboxScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new SimpleInventory(DISC_SLOTS), new ArrayPropertyDelegate(2));
    }

    /** Server-side constructor. */
    public AutoJukeboxScreenHandler(int syncId, PlayerInventory playerInventory, Inventory inventory, PropertyDelegate propertyDelegate) {
        super(ModScreenHandlers.AUTO_JUKEBOX, syncId);
        checkSize(inventory, DISC_SLOTS);
        this.inventory = inventory;
        this.propertyDelegate = propertyDelegate;
        inventory.onOpen(playerInventory.player);
        addProperties(propertyDelegate);

        for (int i = 0; i < DISC_SLOTS; i++) {
            int row = i / DISC_COLS;
            int col = i % DISC_COLS;
            int x = 12 + col * 18;
            int y = 18 + row * 18;
            this.addSlot(new Slot(inventory, i, x, y));
        }

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 98 + i * 18));
            }
        }
        for (int i = 0; i < 9; i++) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 160));
        }
    }

    public int getPlayState() {
        return propertyDelegate.get(0);
    }

    public int getVolume() {
        return propertyDelegate.get(1);
    }

    @Override
    public boolean onButtonClick(PlayerEntity player, int id) {
        if (!(inventory instanceof AutoJukeboxBlockEntity be)) return false;
        switch (id) {
            case 0 -> be.play();
            case 1 -> be.pause();
            case 2 -> be.stop();
            case 3 -> be.increaseVolume();
            case 4 -> be.decreaseVolume();
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int index) {
        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasStack()) {
            ItemStack original = slot.getStack();
            newStack = original.copy();
            if (index < DISC_SLOTS) {
                if (!this.insertItem(original, DISC_SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.insertItem(original, 0, DISC_SLOTS, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (original.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }
        return newStack;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return inventory.canPlayerUse(player);
    }
}
