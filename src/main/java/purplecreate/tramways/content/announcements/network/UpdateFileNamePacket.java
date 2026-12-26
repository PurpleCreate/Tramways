package purplecreate.tramways.content.announcements.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import purplecreate.tramways.content.announcements.engine.files.FileInfo;
import purplecreate.tramways.content.announcements.engine.files.ServerFileManager;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

public record UpdateFileNamePacket(FileInfo info, String newName) implements ServerboundPacketPayload {
  public static UpdateFileNamePacket read(FriendlyByteBuf buf) {
    return new UpdateFileNamePacket(
      FileInfo.fromNetwork(buf),
      buf.readUtf()
    );
  }

  @Override
  public void write(FriendlyByteBuf buf) {
    info.toNetwork(buf);
    buf.writeUtf(newName);
  }

  @Override
  public void handle(ServerPlayer player) {
    ServerFileManager.getInstance(player.server).renameFile(player, info, newName);
  }
}
