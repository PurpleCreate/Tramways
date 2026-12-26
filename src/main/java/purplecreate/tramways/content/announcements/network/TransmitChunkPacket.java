package purplecreate.tramways.content.announcements.network;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import purplecreate.tramways.content.announcements.engine.files.ClientFileManager;
import purplecreate.tramways.content.announcements.engine.files.ServerFileManager;
import purplecreate.tramways.polyfill.ClientboundPacketPayload;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

public class TransmitChunkPacket implements BidirectionalPacket<TransmitChunkPacket.Clientbound, TransmitChunkPacket.Serverbound> {
  protected final int id;
  protected final int offset;
  protected final byte[] chunk;

  public TransmitChunkPacket(int id, int offset, byte[] chunk) {
    this.id = id;
    this.offset = offset;
    this.chunk = chunk;
  }

  public static TransmitChunkPacket read(FriendlyByteBuf buf) {
    return new TransmitChunkPacket(
      buf.readVarInt(),
      buf.readVarInt(),
      buf.readByteArray()
    );
  }

  public void write(FriendlyByteBuf buf) {
    buf.writeVarInt(id);
    buf.writeVarInt(offset);
    buf.writeByteArray(chunk);
  }

  @Override
  public Clientbound clientbound() {
    return new Clientbound(id, offset, chunk);
  }

  @Override
  public Serverbound serverbound() {
    return new Serverbound(id, offset, chunk);
  }

  public static class Clientbound extends TransmitChunkPacket implements ClientboundPacketPayload {
    public Clientbound(int id, int offset, byte[] chunk) {
      super(id, offset, chunk);
    }

    public static Clientbound read(FriendlyByteBuf buf) {
      return TransmitChunkPacket.read(buf).clientbound();
    }

    @Override
    public void handle(LocalPlayer player) {
      ClientFileManager.getInstance().receive(null, id, offset, chunk);
    }
  }

  public static class Serverbound extends TransmitChunkPacket implements ServerboundPacketPayload {
    public Serverbound(int id, int offset, byte[] chunk) {
      super(id, offset, chunk);
    }

    public static Serverbound read(FriendlyByteBuf buf) {
      return TransmitChunkPacket.read(buf).serverbound();
    }

    @Override
    public void handle(ServerPlayer player) {
      ServerFileManager.getInstance(player.server).receive(player, id, offset, chunk);
    }
  }
}
