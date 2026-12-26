package purplecreate.tramways.polyfill;

import net.minecraft.network.FriendlyByteBuf;

public interface BasePacketPayload {
  void write(FriendlyByteBuf buf);
}
