package purplecreate.tramways.events;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import purplecreate.tramways.content.announcements.engine.SoundEngine;
import purplecreate.tramways.content.announcements.engine.files.ClientFileManager;
import purplecreate.tramways.content.requestStop.RequestStopClient;
import purplecreate.tramways.content.stationDeco.nameSign.info.NameSignInfo;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(Dist.CLIENT)
public class ClientEvents {
  private static final List<Runnable> deferredTasks = new ArrayList<>();
  private static boolean lastPauseState;

  static {
    Minecraft mc = Minecraft.getInstance();
    if (mc != null) {
      lastPauseState = mc.isPaused();
    }
  }

  public static void deferTask(Runnable task) {
    deferredTasks.add(task);
  }

  @SubscribeEvent
  public static void onClientTickStart(TickEvent.ClientTickEvent event) {
    if (event.phase != TickEvent.Phase.START)
      return;

    for (Runnable task : deferredTasks) {
      try {
        task.run();
      } catch (Exception e) {
        throw new RuntimeException("Queued task failed", e);
      }
    }
    deferredTasks.clear();

    if (!isGameActive())
      return;

    Minecraft mc = Minecraft.getInstance();

    RequestStopClient.tick(mc);
    SoundEngine.tick();
    ClientFileManager.getInstance().tick();

    boolean paused = mc.isPaused();
    if (paused != lastPauseState) {
      lastPauseState = paused;
      ClientEvents.onClientPauseChange(paused);
    }
  }

  public static void onClientPauseChange(boolean paused) {
    if (paused)
      SoundEngine.pauseAll();
    else
      SoundEngine.resumeAll();
  }

  @SubscribeEvent
  public static void onJoin(ClientPlayerNetworkEvent.LoggingIn event) {
    ClientFileManager.getInstance().init();
  }

  @SubscribeEvent
  public static void onLeave(ClientPlayerNetworkEvent.LoggingOut event) {
    SoundEngine.clean();
    ClientFileManager.getInstance().destroy();
  }

  @SubscribeEvent
  public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
    event.registerReloadListener(NameSignInfo.listener);
  }

  protected static boolean isGameActive() {
    return !(Minecraft.getInstance().level == null || Minecraft.getInstance().player == null);
  }
}