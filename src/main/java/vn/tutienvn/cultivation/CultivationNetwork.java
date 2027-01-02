package vn.tutienvn.cultivation;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.Channel.VersionTest;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

/** Server-authoritative synchronization for cultivation UI. */
public final class CultivationNetwork {
    private static final int VERSION = 1;
    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath("tutienvn", "cultivation"))
            .networkProtocolVersion(VERSION)
            .clientAcceptedVersions(VersionTest.exact(VERSION))
            .serverAcceptedVersions(VersionTest.exact(VERSION))
            .simpleChannel()
            .play()
            .clientbound().addMain(Snapshot.class, Snapshot.CODEC, CultivationNetwork::handleSnapshot)
            .serverbound().addMain(Request.class, Request.CODEC, CultivationNetwork::handleRequest)
            .build();

    private CultivationNetwork() {}
    public static void register() {}

    public static void sync(ServerPlayer player, CultivationData data) {
        CHANNEL.send(new Snapshot(data.realmIndex(), data.realmStage(), data.spiritualQi(),
                data.qiRequiredForNextRealm(), data.techniqueId(), data.techniqueMastery()),
                PacketDistributor.PLAYER.with(player));
    }

    public static void requestRefresh() {
        CHANNEL.send(new Request(), PacketDistributor.SERVER.noArg());
    }

    private static void handleSnapshot(Snapshot packet, CustomPayloadEvent.Context context) {
        CultivationClientData.update(packet.realm(), packet.stage(), packet.qi(), packet.required(),
                packet.technique(), packet.mastery());
    }

    private static void handleRequest(Request packet, CustomPayloadEvent.Context context) {
        ServerPlayer player = context.getSender();
        if (player != null) player.getCapability(CultivationCapability.INSTANCE)
                .ifPresent(data -> sync(player, data));
    }

    public record Snapshot(int realm, int stage, long qi, long required, String technique, int mastery) {
        public static final StreamCodec<RegistryFriendlyByteBuf, Snapshot> CODEC =
                StreamCodec.ofMember(Snapshot::encode, Snapshot::decode);
        private void encode(RegistryFriendlyByteBuf buffer) {
            buffer.writeVarInt(realm);
            buffer.writeVarInt(stage);
            buffer.writeVarLong(qi);
            buffer.writeVarLong(required);
            buffer.writeUtf(technique);
            buffer.writeVarInt(mastery);
        }
        private static Snapshot decode(RegistryFriendlyByteBuf buffer) {
            return new Snapshot(buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readVarLong(), buffer.readVarLong(), buffer.readUtf(), buffer.readVarInt());
        }
    }

    public record Request() {
        public static final StreamCodec<RegistryFriendlyByteBuf, Request> CODEC =
                StreamCodec.ofMember(Request::encode, Request::decode);
        private void encode(RegistryFriendlyByteBuf buffer) {}
        private static Request decode(RegistryFriendlyByteBuf buffer) { return new Request(); }
    }
}
