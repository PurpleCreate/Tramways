package purplecreate.tramways.content.announcements.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import purplecreate.tramways.content.announcements.engine.files.FileInfo;
import purplecreate.tramways.content.announcements.engine.files.ServerFileManager;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

import java.util.HashSet;
import java.util.Set;

public record RequestFilesPacket(Set<String> fileNames) implements ServerboundPacketPayload {
  public static RequestFilesPacket read(FriendlyByteBuf buf) {
    int size = buf.readVarInt();
    Set<String> fileNames = new HashSet<>(size);
    for (int i = 0; i < size; i++) {
      fileNames.add(buf.readUtf());
    }
    return new RequestFilesPacket(fileNames);
  }

  @Override
  public void write(FriendlyByteBuf buf) {
    buf.writeVarInt(fileNames.size());
    for (String fileName : fileNames) {
      buf.writeUtf(fileName);
    }
  }

  @Override
  public void handle(ServerPlayer player) {
    ServerFileManager fm = ServerFileManager.getInstance(player.server);

    for (FileInfo info : fm.getFiles()) {
      for (String fileName : fileNames) {
        if (info.name().equalsIgnoreCase(fileName)) {
          fm.startTransmittingFromDatabase(player, info);
          break;
        }
      }
    }
  }
}
