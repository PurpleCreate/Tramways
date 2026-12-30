package purplecreate.tramways.content.announcements.engine.files;

import com.google.common.collect.ImmutableList;
import com.mojang.logging.LogUtils;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import purplecreate.tramways.Tramways;
import purplecreate.tramways.content.announcements.network.BidirectionalPacket;
import purplecreate.tramways.content.announcements.network.RequestFilesPacket;

import java.io.File;
import java.util.*;

public class ClientFileManager extends AbstractFileManager {
  private static final Logger LOGGER = LogUtils.getLogger();

  private static ClientFileManager lastInstance;

  private final Minecraft mc;
  private final List<Runnable> initTasks = new ArrayList<>();
  protected final Map<Integer, UploadHistoryItem> uploadHistory = new HashMap<>();

  private ClientFileManager(Minecraft mc) {
    this.mc = mc;
  }

  public static ClientFileManager getInstance() {
    if (lastInstance == null) {
      lastInstance = new ClientFileManager(Minecraft.getInstance());
    }

    return lastInstance;
  }

  @Override
  public File getFolder() {
    return mc.gameDirectory.toPath().resolve(Tramways.ID).resolve("session_cache").toFile();
  }

  @Override
  protected Logger getLogger() {
    return LOGGER;
  }

  @Override
  protected boolean isDisconnected(Recipient recipient) {
    return !isInitialized() || isDestroyed();
  }

  @Override
  protected <T extends BidirectionalPacket<?, ?>> void send(Recipient recipient, T message) {
    CatnipServices.NETWORK.sendToServer(message.serverbound());
  }

  @Override
  protected void onInit() {
    for (Runnable task : initTasks) {
      try {
        task.run();
      } catch (Exception e) {
        throw new RuntimeException("Queued task failed", e);
      }
    }
    initTasks.clear();
  }

  @Override
  public void onDestroy() {
    lastInstance = null;
  }

  @Override
  protected void onTransmissionStatusChange(Recipient recipient, FileInfo info, TransmissionStatus status, Component details) {
    int id = recipient.index();
    uploadHistory.put(id, new UploadHistoryItem(id, info, status, details));
  }

  public List<UploadHistoryItem> getUploadHistory() {
    return ImmutableList.copyOf(uploadHistory.values());
  }

  public void reportClientUploadError(FileInfo info, Component details) {
    int id = index++;
    uploadHistory.put(id, new UploadHistoryItem(id, info, TransmissionStatus.FAILED, details));
  }

  public void clearFinishedUploads() {
    uploadHistory.values().removeIf(item ->
      item.status == TransmissionStatus.FINISHED
        || item.status == TransmissionStatus.FAILED
    );
  }

  public void handleSyncPacket(List<FileInfo> serverFiles) {
    Runnable task = () -> {
      this.files.clear();

      String[] _downloadedFiles = getFolder().list();
      Set<String> downloadedFiles = _downloadedFiles == null ? Set.of() : Set.of(_downloadedFiles);
      Set<String> toRequest = new HashSet<>();

      for (FileInfo info : serverFiles) {
        if (downloadedFiles.contains(info.getRealLocation(getFolder()).getName())) {
          this.files.add(info);
        } else {
          LOGGER.debug("Requesting \"{}\" from server", info.name());
          toRequest.add(info.name());
        }
      }

      LOGGER.debug("Requesting {}/{} files", toRequest.size(), serverFiles.size());
      CatnipServices.NETWORK.sendToServer(new RequestFilesPacket(toRequest));
    };

    if (isInitialized()) {
      LOGGER.debug("Handling sync task immediately");
      task.run();
    } else {
      LOGGER.debug("Deferred sync task");
      initTasks.add(task);
    }
  }

  public record UploadHistoryItem(int id, FileInfo info, TransmissionStatus status, Component details) {
  }
}
