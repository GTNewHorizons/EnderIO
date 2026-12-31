package crazypants.enderio.machine.transceiver;

import net.minecraft.entity.player.EntityPlayer;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import crazypants.enderio.machine.transceiver.gui.ContainerTransceiver;
import crazypants.enderio.network.PacketHandler;
import io.netty.buffer.ByteBuf;

/** Asks the server to add or delete a channel, it answers everyone with {@link PacketAddRemoveChannel} */
public class PacketEditChannel implements IMessage, IMessageHandler<PacketEditChannel, IMessage> {

    private boolean isAdd;
    private ChannelPick pick;

    public PacketEditChannel() {}

    public PacketEditChannel(Channel channel, boolean isAdd) {
        this.pick = new ChannelPick(channel);
        this.isAdd = isAdd;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(isAdd);
        pick.write(buf);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        isAdd = buf.readBoolean();
        pick = new ChannelPick(buf);
    }

    @Override
    public IMessage onMessage(PacketEditChannel message, MessageContext ctx) {
        EntityPlayer player = ctx.getServerHandler().playerEntity;
        if (!(player.openContainer instanceof ContainerTransceiver)) {
            return null;
        }
        Channel channel = message.pick.toChannel(player);
        if (channel == null || ServerChannelRegister.instance.isRegistered(channel) == message.isAdd) {
            return null;
        }

        if (message.isAdd
                && (channel.getName().length() > Channel.MAX_NAME_LENGTH || ServerChannelRegister.instance.isFull())) {
            // The client has put it in its own list already
            return new PacketAddRemoveChannel(channel, false);
        }

        if (message.isAdd) {
            ServerChannelRegister.instance.addChannel(channel);
        } else {
            ServerChannelRegister.instance.removeChannel(channel);
        }
        PacketHandler.INSTANCE.sendToAll(new PacketAddRemoveChannel(channel, message.isAdd));
        return null;
    }
}
