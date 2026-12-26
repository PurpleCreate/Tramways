package purplecreate.tramways.content.announcements.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import purplecreate.tramways.content.announcements.engine.files.FileInfo;
import purplecreate.tramways.content.announcements.engine.files.ServerFileManager;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

public record DeleteFilePacket(FileInfo file) implements ServerboundPacketPayload {
  public static DeleteFilePacket read(FriendlyByteBuf buf) {
    return new DeleteFilePacket(FileInfo.fromNetwork(buf));
  }

  @Override
  public void write(FriendlyByteBuf buf) {
    file.toNetwork(buf);
  }

  @Override
  public void handle(ServerPlayer player) {
    ServerFileManager.getInstance(player.server).deleteFile(player, file);
  }
}
