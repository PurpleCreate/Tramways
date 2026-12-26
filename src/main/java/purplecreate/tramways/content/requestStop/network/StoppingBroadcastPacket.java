package purplecreate.tramways.content.requestStop.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import purplecreate.tramways.content.requestStop.RequestStopClient;
import purplecreate.tramways.polyfill.ClientboundPacketPayload;
import purplecreate.tramways.util.Env;

public record StoppingBroadcastPacket(State state, float progress, String stationName) implements ClientboundPacketPayload {
  public enum State {
    UPDATE_COUNTDOWN,
    SHOW_STOPPING,
    REMOVE
  }

  public static StoppingBroadcastPacket read(FriendlyByteBuf buf) {
    return new StoppingBroadcastPacket(
      buf.readEnum(State.class),
      buf.readFloat(),
      buf.readUtf()
    );
  }

  @Override
  public void write(FriendlyByteBuf buf) {
    buf.writeEnum(state);
    buf.writeFloat(progress);
    buf.writeUtf(stationName);
  }

  @Override
  @OnlyIn(Dist.CLIENT)
  public void handle(LocalPlayer player) {
    Env.unsafeRunWhenOn(Env.CLIENT, () -> () -> {
      RequestStopClient.handleBroadcast(Minecraft.getInstance(), this);
    });
  }
}
