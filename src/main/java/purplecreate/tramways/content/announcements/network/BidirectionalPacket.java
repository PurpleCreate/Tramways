package purplecreate.tramways.content.announcements.network;

import purplecreate.tramways.polyfill.ClientboundPacketPayload;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

public interface BidirectionalPacket<C extends ClientboundPacketPayload, S extends ServerboundPacketPayload> {
  C clientbound();
  S serverbound();
}
