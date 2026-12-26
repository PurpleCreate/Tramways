package purplecreate.tramways.content.announcements.network;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import purplecreate.tramways.content.announcements.engine.files.FileInfo;
import purplecreate.tramways.content.announcements.engine.files.ClientFileManager;
import purplecreate.tramways.polyfill.ClientboundPacketPayload;

import java.util.ArrayList;
import java.util.List;

public record DatabaseSyncPacket(List<FileInfo> files) implements ClientboundPacketPayload {
  public static DatabaseSyncPacket read(FriendlyByteBuf buf) {
    int size = buf.readVarInt();
    List<FileInfo> files = new ArrayList<>(size);
    for (int i = 0; i < size; i++) {
      files.add(FileInfo.fromNetwork(buf));
    }
    return new DatabaseSyncPacket(files);
  }

  @Override
  public void write(FriendlyByteBuf buf) {
    buf.writeVarInt(files.size());
    for (FileInfo file : files) {
      file.toNetwork(buf);
    }
  }

  @Override
  public void handle(LocalPlayer mc) {
    ClientFileManager.getInstance().handleSyncPacket(files);
  }
}
