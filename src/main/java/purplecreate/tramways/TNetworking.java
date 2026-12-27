package purplecreate.tramways;

import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import purplecreate.tramways.content.announcements.network.*;
import purplecreate.tramways.content.requestStop.network.RequestStopPacket;
import purplecreate.tramways.content.requestStop.network.StoppingBroadcastPacket;
import purplecreate.tramways.content.signs.network.SaveSignSettingsPacket;
import purplecreate.tramways.content.stationDeco.nameSign.network.UpdateNameSignPacket;
import purplecreate.tramways.polyfill.BasePacketPayload;
import purplecreate.tramways.polyfill.ClientboundPacketPayload;
import purplecreate.tramways.util.Env;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

import java.util.function.Function;

public enum TNetworking {
  // tram/railway signs
  S_SAVE_SIGN_SETTINGS(SaveSignSettingsPacket.class, SaveSignSettingsPacket::read),

  // request stop
  S_REQUEST_STOP(RequestStopPacket.class, RequestStopPacket::read),
  C_STOPPING_BROADCAST(StoppingBroadcastPacket.class, StoppingBroadcastPacket::read),

  // name sign
  S_UPDATE_NAME_SIGN(UpdateNameSignPacket.class, UpdateNameSignPacket::read),

  // announcements
  C_START_TRANSMITTING(StartTransmittingPacket.Clientbound.class, StartTransmittingPacket.Clientbound::read),
  S_START_TRANSMITTING(StartTransmittingPacket.Serverbound.class, StartTransmittingPacket.Serverbound::read),
  C_UPDATE_STATUS(UpdateStatusPacket.Clientbound.class, UpdateStatusPacket.Clientbound::read),
  S_UPDATE_STATUS(UpdateStatusPacket.Serverbound.class, UpdateStatusPacket.Serverbound::read),
  C_TRANSMIT_CHUNK(TransmitChunkPacket.Clientbound.class, TransmitChunkPacket.Clientbound::read),
  S_TRANSMIT_CHUNK(TransmitChunkPacket.Serverbound.class, TransmitChunkPacket.Serverbound::read),
  C_DATABASE_SYNC(DatabaseSyncPacket.class, DatabaseSyncPacket::read),
  S_REQUEST_FILES(RequestFilesPacket.class, RequestFilesPacket::read),
  S_UPDATE_FILE_NAME(UpdateFileNamePacket.class, UpdateFileNamePacket::read),
  S_DELETE_FILE(DeleteFilePacket.class, DeleteFilePacket::read),
  C_STATION_ANNOUNCEMENT_EVENT(StationAnnouncementEventPacket.class, StationAnnouncementEventPacket::read),
  C_TRAIN_ANNOUNCEMENT_EVENT(TrainAnnouncementEventPacket.class, TrainAnnouncementEventPacket::read);

  private static SimpleChannel channel;

  private final PacketType<?> type;

  <T extends BasePacketPayload> TNetworking(Class<T> clazz, Function<FriendlyByteBuf, T> codec) {
    type = new PacketType<>(ordinal(), clazz, codec);
  }

  public static void sendToAllClients(ClientboundPacketPayload payload) {
    channel.send(PacketDistributor.ALL.noArg(), payload);
  }

  public static void sendToClientsAround(ServerLevel level, Vec3 center, int radius, ClientboundPacketPayload payload) {
    channel.send(PacketDistributor.NEAR.with(PacketDistributor.TargetPoint.p(center.x, center.y, center.z, radius, level.dimension())), payload);
  }

  public static void sendToClient(ServerPlayer player, ClientboundPacketPayload payload) {
    channel.send(PacketDistributor.PLAYER.with(() -> player), payload);
  }

  public static void sendToServer(ServerboundPacketPayload payload) {
    channel.sendToServer(payload);
  }

  public static void register() {
    String v = Env.getVersion();
    channel = NetworkRegistry.ChannelBuilder.named(Tramways.rl("neo"))
      .serverAcceptedVersions(v::equals)
      .clientAcceptedVersions(v::equals)
      .networkProtocolVersion(() -> v)
      .simpleChannel();

    for (TNetworking packet : TNetworking.values()) {
      packet.type.register();
    }
  }

  private record PacketType<T extends BasePacketPayload>(int id, Class<T> clazz, Function<FriendlyByteBuf, T> codec) {
    @OnlyIn(Dist.CLIENT)
    private void handleClientbound(ClientboundPacketPayload packet, NetworkEvent.Context context) {
      packet.handle(Minecraft.getInstance().player);
    }

    private void handleServerbound(ServerboundPacketPayload packet, NetworkEvent.Context context) {
      packet.handle(context.getSender());
    }

    private void register() {
      boolean clientbound = ClientboundPacketPayload.class.isAssignableFrom(clazz);
      boolean serverbound = ServerboundPacketPayload.class.isAssignableFrom(clazz);

      if (clientbound && serverbound) {
        throw new IllegalStateException("Packet class is both clientbound and serverbound: " + clazz);
      } else if (!clientbound && !serverbound) {
        throw new IllegalStateException("Packet class is neither clientbound or serverbound: " + clazz);
      }

      channel
        .messageBuilder(clazz, id, clientbound ? NetworkDirection.PLAY_TO_CLIENT : NetworkDirection.PLAY_TO_SERVER)
        .encoder(T::write)
        .decoder(codec)
        .consumerNetworkThread((packet, contextSupplier) -> {
          NetworkEvent.Context context = contextSupplier.get();
          context.enqueueWork(() -> {
            try {
              switch (context.getDirection()) {
                case PLAY_TO_CLIENT -> handleClientbound((ClientboundPacketPayload) packet, context);
                case PLAY_TO_SERVER -> handleServerbound((ServerboundPacketPayload) packet, context);
              }
            } finally {
              context.setPacketHandled(true);
            }
          });
        })
        .add();
    }
  }
}
