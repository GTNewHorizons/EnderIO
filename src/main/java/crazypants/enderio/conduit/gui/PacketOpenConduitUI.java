package crazypants.enderio.conduit.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import com.enderio.core.common.network.MessageTileEntity;

import cpw.mods.fml.common.eventhandler.Event;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import crazypants.enderio.EnderIO;
import crazypants.enderio.GuiHandler;
import crazypants.enderio.conduit.IConduitBundle;
import crazypants.enderio.network.PacketUtil;
import crazypants.util.ForgeDirections;
import io.netty.buffer.ByteBuf;

public class PacketOpenConduitUI extends MessageTileEntity<TileEntity>
        implements IMessageHandler<PacketOpenConduitUI, IMessage> {

    private ForgeDirection dir;

    public PacketOpenConduitUI() {}

    public PacketOpenConduitUI(TileEntity tile, ForgeDirection dir) {
        super(tile);
        this.dir = dir;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        super.toBytes(buf);
        buf.writeShort(dir.ordinal());
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        super.fromBytes(buf);
        dir = ForgeDirections.DIRECTIONS[buf.readShort()];
    }

    public IMessage onMessage(PacketOpenConduitUI message, MessageContext ctx) {
        EntityPlayer player = ctx.getServerHandler().playerEntity;
        if (!PacketUtil.isInReach(player, message.x, message.y, message.z)) return null;
        TileEntity tile = player.worldObj.getTileEntity(message.x, message.y, message.z);
        if (!(tile instanceof IConduitBundle)) return null;
        if (!player.worldObj.canMineBlock(player, message.x, message.y, message.z)) return null;

        // The selector is a client only GUI, so this is the first the server hears of the click
        PlayerInteractEvent event = ForgeEventFactory.onPlayerInteract(
                player,
                PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK,
                message.x,
                message.y,
                message.z,
                message.dir.ordinal(),
                player.worldObj);
        if (event.isCanceled() || event.useBlock == Event.Result.DENY) return null;

        player.openGui(
                EnderIO.instance,
                GuiHandler.GUI_ID_EXTERNAL_CONNECTION_BASE + message.dir.ordinal(),
                player.worldObj,
                tile.xCoord,
                tile.yCoord,
                tile.zCoord);
        return null;
    }
}
