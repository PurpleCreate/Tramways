package purplecreate.tramways.content.announcements.network;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import purplecreate.tramways.content.announcements.engine.files.FileInfo;
import purplecreate.tramways.content.announcements.engine.files.ClientFileManager;
import purplecreate.tramways.content.announcements.engine.files.ServerFileManager;
import purplecreate.tramways.polyfill.ClientboundPacketPayload;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

public class StartTransmittingPacket implements BidirectionalPacket<StartTransmittingPacket.Clientbound, StartTransmittingPacket.Serverbound> {
  protected final int id;
  protected final FileInfo info;
  protected final boolean adminMode;

  public StartTransmittingPacket(int id, FileInfo info, boolean adminMode) {
    this.id = id;
    this.info = info;
    this.adminMode = adminMode;
  }

  public static StartTransmittingPacket read(FriendlyByteBuf buf) {
    return new StartTransmittingPacket(
      buf.readVarInt(),
      FileInfo.fromNetwork(buf),
      buf.readBoolean()
    );
  }

  public void write(FriendlyByteBuf buf) {
    buf.writeVarInt(id);
    info.toNetwork(buf);
    buf.writeBoolean(adminMode);
  }

  @Override
  public Clientbound clientbound() {
    return new Clientbound(id, info, adminMode);
  }

  @Override
  public Serverbound serverbound() {
    return new Serverbound(id, info, adminMode);
  }

  public static class Clientbound extends StartTransmittingPacket implements ClientboundPacketPayload {
    public Clientbound(int id, FileInfo info, boolean adminMode) {
      super(id, info, adminMode);
    }

    public static Clientbound read(FriendlyByteBuf buf) {
      return StartTransmittingPacket.read(buf).clientbound();
    }

    @Override
    public void handle(LocalPlayer player) {
      ClientFileManager.getInstance().startReceiving(null, info, id, adminMode);
    }
  }

  public static class Serverbound extends StartTransmittingPacket implements ServerboundPacketPayload {
    public Serverbound(int id, FileInfo info, boolean adminMode) {
      super(id, info, adminMode);
    }

    public static Serverbound read(FriendlyByteBuf buf) {
      return StartTransmittingPacket.read(buf).serverbound();
    }

    @Override
    public void handle(ServerPlayer player) {
      ServerFileManager.getInstance(player.server).startReceiving(player, info, id, adminMode);
    }
  }
}
