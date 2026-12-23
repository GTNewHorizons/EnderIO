package crazypants.enderio.machine.invpanel.server;

import net.minecraft.item.ItemStack;

import com.jaquadro.minecraft.storagedrawers.api.storage.IDrawer;
import com.jaquadro.minecraft.storagedrawers.api.storage.IDrawerGroup;

import crazypants.enderio.conduit.item.NetworkedInventory;

public class DrawerGroupInventory extends AbstractInventory {

    final NetworkedInventory ni;
    final IDrawerGroup dg;

    public DrawerGroupInventory(NetworkedInventory ni, IDrawerGroup dg) {
        this.ni = ni;
        this.dg = dg;
    }

    @Override
    int scanInventory(InventoryDatabaseServer db) {
        int count = ni.getInventoryRecheck() == dg ? dg.getDrawerCount() : 0;
        if (count == 0) {
            setEmpty(db);
            return 0;
        }
        if (count != slotKeys.length) {
            reset(db, count);
        }
        for (int i = 0; i < count; i++) {
            IDrawer drawer = dg.getDrawer(i);
            ItemStack stack;
            int quantity;
            if (drawer != null && (quantity = drawer.getStoredItemCount()) > 0
                    && (stack = drawer.getStoredItemPrototype()) != null
                    && drawer.canItemBeExtracted(stack)) {
                updateSlot(db, i, stack, quantity);
            } else {
                emptySlot(db, i);
            }
        }
        return count;
    }

    @Override
    int extractItem(InventoryDatabaseServer db, ItemEntry entry, int slot, int count) {
        if (ni.getInventoryRecheck() != dg || slot >= dg.getDrawerCount()) {
            return 0;
        }
        IDrawer drawer = dg.getDrawer(slot);
        if (drawer == null) {
            return 0;
        }
        int remaining = drawer.getStoredItemCount();
        if (remaining <= 0) {
            return 0;
        }
        ItemStack stack = drawer.getStoredItemPrototype();
        if (db.lookupItem(stack, entry, false) != entry) {
            return 0;
        }
        if (count > remaining) {
            count = remaining;
        }
        remaining -= count;
        drawer.setStoredItemCount(remaining);
        updateCount(db, slot, entry, remaining);
        return count;
    }
}
