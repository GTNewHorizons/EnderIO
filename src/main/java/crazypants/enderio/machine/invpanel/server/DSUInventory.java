package crazypants.enderio.machine.invpanel.server;

import net.minecraft.item.ItemStack;

import crazypants.enderio.conduit.item.NetworkedInventory;
import powercrystals.minefactoryreloaded.api.IDeepStorageUnit;

class DSUInventory extends AbstractInventory {

    final NetworkedInventory ni;
    final IDeepStorageUnit dsu;

    DSUInventory(NetworkedInventory ni, IDeepStorageUnit dsu) {
        this.ni = ni;
        this.dsu = dsu;
        this.slotKeys = new SlotKey[1];
    }

    @Override
    public int scanInventory(InventoryDatabaseServer db) {
        ItemStack stack = ni.getInventoryRecheck() == dsu ? dsu.getStoredItemType() : null;
        updateSlot(db, 0, stack);
        return 1;
    }

    @Override
    public int extractItem(InventoryDatabaseServer db, ItemEntry entry, int slot, int count) {
        ItemStack stack = ni.getInventoryRecheck() == dsu ? dsu.getStoredItemType() : null;
        if (db.lookupItem(stack, entry, false) != entry) {
            return 0;
        }
        int remaining = stack.stackSize;
        if (count > remaining) {
            count = remaining;
        }
        remaining -= count;
        dsu.setStoredItemCount(remaining);
        updateCount(db, 0, entry, remaining);
        return count;
    }
}
