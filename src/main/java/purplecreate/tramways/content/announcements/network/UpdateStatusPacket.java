package purplecreate.tramways.content.announcements.network;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import purplecreate.tramways.content.announcements.engine.files.ClientFileManager;
import purplecreate.tramways.content.announcements.engine.files.ServerFileManager;
import purplecreate.tramways.content.announcements.engine.files.TransmissionStatus;
import purplecreate.tramways.polyfill.ClientboundPacketPayload;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

public class UpdateStatusPacket implements BidirectionalPacket<UpdateStatusPacket.Clientbound, UpdateStatusPacket.Serverbound> {
  protected final int id;
  protected final TransmissionStatus status;
  protected final Component details;

  public UpdateStatusPacket(int id, TransmissionStatus status, Component details) {
    this.id = id;
    this.status = status;
    this.details = details;
  }

  public static UpdateStatusPacket read(FriendlyByteBuf buf) {
    return new UpdateStatusPacket(
      buf.readVarInt(),
      buf.readEnum(TransmissionStatus.class),
      buf.readNullable(FriendlyByteBuf::readComponent)
    );
  }

  public void write(FriendlyByteBuf buf) {
    buf.writeVarInt(id);
    buf.writeEnum(status);
    buf.writeNullable(details, FriendlyByteBuf::writeComponent);
  }

  @Override
  public Clientbound clientbound() {
    return new Clientbound(id, status, details);
  }

  @Override
  public Serverbound serverbound() {
    return new Serverbound(id, status, details);
  }

  public static class Clientbound extends UpdateStatusPacket implements ClientboundPacketPayload {
    public Clientbound(int id, TransmissionStatus status, Component details) {
      super(id, status, details);
    }

    public static Clientbound read(FriendlyByteBuf buf) {
      return UpdateStatusPacket.read(buf).clientbound();
    }

    @Override
    public void handle(LocalPlayer player) {
      ClientFileManager.getInstance().setTransmissionStatus(null, id, status, details);
    }
  }

  public static class Serverbound extends UpdateStatusPacket implements ServerboundPacketPayload {
    public Serverbound(int id, TransmissionStatus status, Component details) {
      super(id, status, details);
    }

    public static Serverbound read(FriendlyByteBuf buf) {
      return UpdateStatusPacket.read(buf).serverbound();
    }

    @Override
    public void handle(ServerPlayer player) {
      ServerFileManager.getInstance(player.server).setTransmissionStatus(player, id, status, details);
    }
  }
}
