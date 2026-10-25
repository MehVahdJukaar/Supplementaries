package net.mehvahdjukaar.supplementaries.common.network;


import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

public record ClientBoundLaunchCannonRiderPacket(int playerId, Vec3 velocity) implements Message {
    public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundLaunchCannonRiderPacket> CODEC = Message.makeType(
            Supplementaries.res("s2c_launch_cannon_rider"), ClientBoundLaunchCannonRiderPacket::new);

    public ClientBoundLaunchCannonRiderPacket(RegistryFriendlyByteBuf buf) {
        this(buf.readVarInt(), Vec3.STREAM_CODEC.decode(buf));
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.playerId);
        Vec3.STREAM_CODEC.encode(buf, this.velocity);
    }

    @Override
    public void handle(Context context) {
        ClientReceivers.handleLaunchCannonRiderPacket(this);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return CODEC.type();
    }
}
