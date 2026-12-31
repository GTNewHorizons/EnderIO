package crazypants.enderio.machine.capbank.packet;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import crazypants.enderio.machine.RedstoneControlMode;
import crazypants.enderio.machine.capbank.TileCapBank;
import crazypants.enderio.machine.capbank.network.ICapBankNetwork;
import crazypants.enderio.network.PacketUtil;
import io.netty.buffer.ByteBuf;

public class PacketGuiChange extends PacketCapBank<PacketGuiChange, IMessage> {

    private int maxSend;
    private int maxRec;
    private RedstoneControlMode inputMode;
    private RedstoneControlMode outputMode;

    public PacketGuiChange() {}

    public PacketGuiChange(TileCapBank capBank) {
        super(capBank);
        ICapBankNetwork network = capBank.getNetwork();
        maxSend = network.getMaxOutput();
        maxRec = network.getMaxInput();
        inputMode = network.getInputControlMode();
        outputMode = network.getOutputControlMode();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        super.toBytes(buf);
        buf.writeInt(maxSend);
        buf.writeInt(maxRec);
        buf.writeShort(inputMode.ordinal());
        buf.writeShort(outputMode.ordinal());
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        super.fromBytes(buf);
        maxSend = buf.readInt();
        maxRec = buf.readInt();
        inputMode = RedstoneControlMode.VALUES[buf.readShort()];
        outputMode = RedstoneControlMode.VALUES[buf.readShort()];
    }

    @Override
    protected IMessage handleMessage(TileCapBank te, PacketGuiChange message, MessageContext ctx) {
        if (PacketUtil.isInvalidPacketForGui(ctx, te, getClass())) {
            return null;
        }
        ICapBankNetwork net = te.getNetwork();
        if (net == null) {
            return null;
        }
        net.setMaxOutput(message.maxSend);
        net.setMaxInput(message.maxRec);
        net.setInputControlMode(message.inputMode);
        net.setOutputControlMode(message.outputMode);
        return null;
    }
}
