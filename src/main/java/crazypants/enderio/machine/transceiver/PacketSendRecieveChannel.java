package crazypants.enderio.machine.transceiver;

import java.util.Set;

import net.minecraft.entity.player.EntityPlayer;

import com.enderio.core.common.network.MessageTileEntity;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import crazypants.enderio.network.PacketUtil;
import io.netty.buffer.ByteBuf;

public class PacketSendRecieveChannel extends MessageTileEntity<TileTransceiver>
        implements IMessageHandler<PacketSendRecieveChannel, IMessage> {

    private boolean isSend;
    private boolean isAdd;
    private ChannelPick pick;

    public PacketSendRecieveChannel() {}

    public PacketSendRecieveChannel(TileTransceiver te, boolean isSend, boolean isAdd, Channel channel) {
        super(te);
        this.isSend = isSend;
        this.isAdd = isAdd;
        this.pick = new ChannelPick(channel);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        super.toBytes(buf);
        buf.writeBoolean(isSend);
        buf.writeBoolean(isAdd);
        pick.write(buf);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        super.fromBytes(buf);
        isSend = buf.readBoolean();
        isAdd = buf.readBoolean();
        pick = new ChannelPick(buf);
    }

    /** Someone else's private channel can still be taken off, if the player has none of that name on here */
    private static Channel findLinked(Set<Channel> linked, Channel channel) {
        if (channel.isPublic() || linked.contains(channel)) {
            return channel;
        }
        for (Channel other : linked) {
            if (!other.isPublic() && channel.getName().equals(other.getName())) {
                return other;
            }
        }
        return channel;
    }

    @Override
    public IMessage onMessage(PacketSendRecieveChannel message, MessageContext ctx) {
        EntityPlayer player = ctx.getServerHandler().playerEntity;
        TileTransceiver tile = message.getTileEntity(player.worldObj);
        if (PacketUtil.isInvalidPacketForGui(ctx, tile, getClass())) return null;
        Channel channel = message.pick.toChannel(player);
        boolean isSend = message.isSend;
        boolean isAdd = message.isAdd;
        if (isAdd && !ServerChannelRegister.instance.isRegistered(channel)) {
            // The client has linked it already
            player.worldObj.markBlockForUpdate(message.x, message.y, message.z);
            return null;
        }
        if (channel != null) {
            if (isSend) {
                if (isAdd) {
                    tile.addSendChanel(channel);
                } else {
                    tile.removeSendChanel(findLinked(tile.getSendChannels(channel.getType()), channel));
                }
            } else {
                if (isAdd) {
                    tile.addRecieveChanel(channel);
                } else {
                    tile.removeRecieveChanel(findLinked(tile.getRecieveChannels(channel.getType()), channel));
                }
            }
        }
        return null;
    }
}
