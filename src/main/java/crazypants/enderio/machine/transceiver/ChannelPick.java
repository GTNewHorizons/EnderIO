package crazypants.enderio.machine.transceiver;

import net.minecraft.entity.player.EntityPlayer;

import com.mojang.authlib.GameProfile;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

/** The channel a player picked in the GUI. A private one is always their own, so the owner isn't sent */
class ChannelPick {

    private final String name;
    private final ChannelType type;
    private final boolean isPublic;

    ChannelPick(Channel channel) {
        name = channel.getName();
        type = channel.getType();
        isPublic = channel.isPublic();
    }

    ChannelPick(ByteBuf buf) {
        name = ByteBufUtils.readUTF8String(buf);
        int ordinal = buf.readUnsignedByte();
        type = ordinal < ChannelType.VALUES.length ? ChannelType.VALUES[ordinal] : null;
        isPublic = buf.readBoolean();
    }

    void write(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, name);
        buf.writeByte(type.ordinal());
        buf.writeBoolean(isPublic);
    }

    /** Null if there's no name or type */
    Channel toChannel(EntityPlayer player) {
        if (type == null || name.trim().isEmpty()) {
            return null;
        }
        GameProfile owner = isPublic ? null : player.getGameProfile();
        return new Channel(name, owner, type);
    }
}
