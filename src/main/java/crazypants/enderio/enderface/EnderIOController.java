package crazypants.enderio.enderface;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerOpenContainerEvent;

import com.enderio.core.common.Handlers.Handler;

import cpw.mods.fml.common.eventhandler.Event.Result;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent;

@Handler
public enum EnderIOController {

    INSTANCE;

    private final Map<UUID, OpenedContainer> openedContainers = new HashMap<>();
    private int clientWindowId;
    private boolean locked = false;

    public void addContainer(EntityPlayerMP player, Container opened, int x, int y, int z) {
        openedContainers.put(player.getGameProfile().getId(), new OpenedContainer(opened, player.worldObj, x, y, z));
    }

    void lockAndWaitForChange(int windowId) {
        clientWindowId = windowId;
        locked = true;
    }

    void unlock() {
        locked = false;
    }

    @SubscribeEvent
    public void onContainerTick(PlayerOpenContainerEvent event) {
        Container c = event.entityPlayer.openContainer;
        if (c == null || c instanceof ContainerPlayer || event.getResult() == Result.DENY) {
            return;
        }
        if (event.entityPlayer.worldObj.isRemote) {
            if (c.windowId == clientWindowId) {
                event.setResult(Result.ALLOW);
            }
            return;
        }
        OpenedContainer opened = openedContainers.get(event.entityPlayer.getGameProfile().getId());
        if (opened == null || opened.container != c) {
            return;
        }
        if (!opened.isTargetPresent(event.entityPlayer)) {
            event.setResult(Result.DENY);
        } else if (opened.canInteractWith(event.entityPlayer)) {
            event.setResult(Result.ALLOW);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent event) {
        if (event.phase == Phase.END) {
            if (event.side.isServer()) {
                OpenedContainer opened = openedContainers.get(event.player.getGameProfile().getId());
                if (opened != null && opened.container != event.player.openContainer) {
                    openedContainers.remove(event.player.getGameProfile().getId());
                }
            } else {
                int windowId = event.player.openContainer.windowId;
                if (windowId != clientWindowId && locked) {
                    clientWindowId = windowId;
                    locked = false;
                    System.out.println("Unlocked and set windowId to " + clientWindowId);
                }
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedOut(PlayerLoggedOutEvent event) {
        openedContainers.remove(event.player.getGameProfile().getId());
    }

    private static class OpenedContainer {

        final Container container;
        final World world;
        final int x;
        final int y;
        final int z;
        final Object target;

        OpenedContainer(Container container, World world, int x, int y, int z) {
            this.container = container;
            this.world = world;
            this.x = x;
            this.y = y;
            this.z = z;
            this.target = findTarget();
        }

        /** The tile entity, or the block if it has none, since some blocks change while keeping their tile entity. */
        private Object findTarget() {
            if (!world.blockExists(x, y, z)) {
                return null;
            }
            Object te = world.getTileEntity(x, y, z);
            return te != null ? te : world.getBlock(x, y, z);
        }

        boolean isTargetPresent(EntityPlayer player) {
            return player.worldObj == world && target != null && findTarget() == target;
        }

        /** Applies the container's own checks as if the player was standing at the block. */
        boolean canInteractWith(EntityPlayer player) {
            double posX = player.posX;
            double posY = player.posY;
            double posZ = player.posZ;
            try {
                player.posX = x + 0.5;
                player.posY = y + 0.5;
                player.posZ = z + 0.5;
                return container.canInteractWith(player);
            } finally {
                player.posX = posX;
                player.posY = posY;
                player.posZ = posZ;
            }
        }
    }
}
