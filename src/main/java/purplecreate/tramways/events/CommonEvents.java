package purplecreate.tramways.events;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import purplecreate.tramways.content.announcements.engine.files.ServerFileManager;

@EventBusSubscriber
public class CommonEvents {
  @SubscribeEvent
  public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
    if (event.getEntity() instanceof ServerPlayer player) {
      ServerFileManager.getInstance(player.server).handlePlayerJoin(player);
    }
  }

  @SubscribeEvent
  public static void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase != TickEvent.Phase.END)
      return;

    ServerFileManager.getInstance(event.getServer()).tick();
  }

  @SubscribeEvent
  public static void onServerStarting(ServerStartingEvent event) {
    ServerFileManager.getInstance(event.getServer()).init();
  }

  @SubscribeEvent
  public static void onServerStopping(ServerStoppingEvent event) {
    ServerFileManager.getInstance(event.getServer()).destroy();
  }

  public static void onLevelSave(ServerLevel level) {
    ServerFileManager.getInstance(level.getServer()).save();
  }
}
