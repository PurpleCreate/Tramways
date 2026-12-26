package purplecreate.tramways.content.announcements.network;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import purplecreate.tramways.content.announcements.config.AnnouncementVariant;
import purplecreate.tramways.content.announcements.engine.SoundEngine;
import purplecreate.tramways.content.announcements.train.TrainEntry;
import purplecreate.tramways.polyfill.ClientboundPacketPayload;

import java.util.UUID;

public record TrainAnnouncementEventPacket(UUID trainId, AnnouncementVariant variant, TrainEntry data) implements ClientboundPacketPayload {
  public static TrainAnnouncementEventPacket read(FriendlyByteBuf buf) {
    return new TrainAnnouncementEventPacket(
      buf.readUUID(),
      AnnouncementVariant.fromNbt(buf.readNbt()),
      TrainEntry.fromNbt(buf.readNbt())
    );
  }

  @Override
  public void write(FriendlyByteBuf buf) {
    buf.writeUUID(trainId);
    buf.writeNbt(variant.toNbt());
    buf.writeNbt(data.toNbt());
  }

  @Override
  public void handle(LocalPlayer mc) {
    Train train = Create.RAILWAYS.trains.get(trainId);
    if (train == null) return;
    SoundEngine.enqueue(train, variant, data);
  }
}
