package purplecreate.tramways.content.announcements.network;

import de.mrjulsen.crn.api.core.snapshot.BoardEntry;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import purplecreate.tramways.content.announcements.config.AnnouncementVariant;
import purplecreate.tramways.content.announcements.engine.SoundEngine;
import purplecreate.tramways.polyfill.ClientboundPacketPayload;

public record StationAnnouncementEventPacket(BlockPos speakerPos, AnnouncementVariant variant, BoardEntry data) implements ClientboundPacketPayload {
  public static StationAnnouncementEventPacket read(FriendlyByteBuf buf) {
    return new StationAnnouncementEventPacket(
      buf.readBlockPos(),
      AnnouncementVariant.fromNbt(buf.readNbt()),
      BoardEntry.fromNbt(buf.readNbt())
    );
  }

  @Override
  public void write(FriendlyByteBuf buf) {
    buf.writeBlockPos(speakerPos);
    buf.writeNbt(variant.toNbt());
    buf.writeNbt(data.toNbt());
  }

  @Override
  public void handle(LocalPlayer mc) {
    SoundEngine.enqueue(speakerPos, variant, data);
  }
}
