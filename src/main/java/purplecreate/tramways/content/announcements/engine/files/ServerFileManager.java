package purplecreate.tramways.content.announcements.engine.files;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.LevelResource;
import org.slf4j.Logger;
import purplecreate.tramways.Tramways;
import purplecreate.tramways.content.announcements.network.BidirectionalPacket;
import purplecreate.tramways.content.announcements.network.DatabaseSyncPacket;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Arrays;
import java.util.ListIterator;
import java.util.Objects;
import java.util.UUID;

public class ServerFileManager extends AbstractFileManager {
  private static final Logger LOGGER = LogUtils.getLogger();
  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

  private static MinecraftServer lastServer;
  private static ServerFileManager lastInstance;

  private final MinecraftServer server;
  private boolean dirty;
  private boolean sync;

  private ServerFileManager(MinecraftServer server) {
    this.server = server;
  }

  public static ServerFileManager getInstance(MinecraftServer server) {
    if (lastServer == server) {
      return lastInstance;
    }

    if (lastInstance != null) {
      lastInstance.destroy();
    }

    lastServer = server;
    lastInstance = new ServerFileManager(server);

    return lastInstance;
  }

  @Override
  protected Logger getLogger() {
    return LOGGER;
  }

  @Override
  public File getFolder() {
    return server.getWorldPath(new LevelResource(Tramways.ID)).resolve("file_storage").toFile();
  }

  @Override
  protected boolean isDisconnected(Recipient recipient) {
    UUID id = recipient.playerId();
    if (id == null) return true;
    return server.getPlayerList().getPlayer(id) == null;
  }

  @Override
  protected <T extends BidirectionalPacket<?, ?>> void send(Recipient recipient, T message) {
    Objects.requireNonNull(recipient.playerId());
    ServerPlayer player = server.getPlayerList().getPlayer(recipient.playerId());
    if (player != null) {
      CatnipServices.NETWORK.sendToClient(player, message.clientbound());
    }
  }

  private File getDatabaseFile() {
    return new File(getFolder(), "db.json");
  }

  @Override
  public void onInit() {
    try (FileReader reader = new FileReader(getDatabaseFile())) {
      JsonArray array = GSON.fromJson(reader, JsonArray.class);
      if (array != null) {
        for (JsonElement element : array) {
          files.add(FileInfo.fromJson(element));
        }
      }
      LOGGER.debug("Loaded {} files", files.size());
    } catch (IOException e) {
      LOGGER.warn("An IOException occurred whilst reading the files database", e);
    }
  }

  @Override
  public void onDestroy() {
    lastServer = null;
    lastInstance = null;
    save();
  }

  @Override
  protected void onFilesChange() {
    dirty = true;
    sync = true;
  }

  @Override
  public void tick() {
    super.tick();

    if (sync) {
      sync = false;
      CatnipServices.NETWORK.sendToAllClients(new DatabaseSyncPacket(files));
    }
  }

  public void save() {
    if (dirty) {
      try (FileWriter writer = new FileWriter(getDatabaseFile())) {
        JsonArray array = new JsonArray();
        for (FileInfo file : files) {
          array.add(file.toJson());
        }
        GSON.toJson(array, writer);

        dirty = false;
        LOGGER.debug("Saved");
      } catch (IOException e) {
        LOGGER.warn("An IOException occurred whilst writing the files database", e);
      }
    }
  }

  public void renameFile(Player player, FileInfo info, String newName) {
    for (ListIterator<FileInfo> it = files.listIterator(); it.hasNext(); ) {
      FileInfo other = it.next();

      if (other.integrityType().equals(info.integrityType()) && Arrays.equals(other.integrity(), info.integrity())) {
        if (!other.ownerId().equals(player.getGameProfile().getId()) && !player.hasPermissions(2)) break;

        it.set(info.copyWithName(newName));
        LOGGER.debug("{} renamed file {} -> {}", player.getGameProfile().getName(), other.name(), newName);
        onFilesChange();
        break;
      }
    }
  }

  public void deleteFile(Player player, FileInfo info) {
    for (ListIterator<FileInfo> it = files.listIterator(); it.hasNext(); ) {
      FileInfo other = it.next();

      if (other.integrityType().equals(info.integrityType()) && Arrays.equals(other.integrity(), info.integrity())) {
        if (!other.ownerId().equals(player.getGameProfile().getId()) && !player.hasPermissions(2)) break;

        other.getRealLocation(getFolder()).delete();
        it.remove();
        LOGGER.debug("{} deleted file {}", player.getGameProfile().getName(), other.name());
        onFilesChange();
        break;
      }
    }
  }

  public void handlePlayerJoin(ServerPlayer player) {
    for (ListIterator<FileInfo> it = files.listIterator(); it.hasNext(); ) {
      FileInfo info = it.next();
      if (info.ownerId() == player.getGameProfile().getId() && !info.owner().equals(player.getGameProfile().getName())) {
        it.set(info.copyWithPlayer(player));
        dirty = true;
      }
    }

    CatnipServices.NETWORK.sendToClient(player, new DatabaseSyncPacket(files));
  }
}
