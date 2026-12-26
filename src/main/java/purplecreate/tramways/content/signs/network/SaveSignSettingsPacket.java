package purplecreate.tramways.content.signs.network;

import net.minecraft.network.FriendlyByteBuf;
import purplecreate.tramways.content.signs.TramSignBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import purplecreate.tramways.polyfill.ServerboundPacketPayload;

public record SaveSignSettingsPacket(BlockPos pos, ResourceLocation id, CompoundTag demandExtra) implements ServerboundPacketPayload {
  public static SaveSignSettingsPacket read(FriendlyByteBuf buf) {
    return new SaveSignSettingsPacket(
      buf.readBlockPos(),
      buf.readResourceLocation(),
      buf.readNbt()
    );
  }

  @Override
  public void write(FriendlyByteBuf buf) {
    buf.writeBlockPos(pos);
    buf.writeResourceLocation(id);
    buf.writeNbt(demandExtra);
  }

  public void handle(ServerPlayer sender) {
    if (sender == null) return;
    Level level = sender.level();
    if (!level.isLoaded(pos)) return;
    if (!pos.closerThan(sender.blockPosition(), 20)) return;

    if (level.getBlockEntity(pos) instanceof TramSignBlockEntity be) {
      be.setDemand(id);
      be.setDemandExtra(demandExtra);
    }
  }
}
