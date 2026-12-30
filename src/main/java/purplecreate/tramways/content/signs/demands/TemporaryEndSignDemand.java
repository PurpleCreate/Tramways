package purplecreate.tramways.content.signs.demands;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.trains.entity.Train;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import purplecreate.tramways.TPartialModels;
import purplecreate.tramways.content.signs.TramSignBlock;

public class TemporaryEndSignDemand extends SignDemand {
  @Override
  @OnlyIn(Dist.CLIENT)
  public ItemStack getIcon() {
    return new ItemStack(Items.MILK_BUCKET);
  }

  @Override
  @OnlyIn(Dist.CLIENT)
  public PartialModel getSignFace(TramSignBlock.SignType signType) {
    if (signType == TramSignBlock.SignType.RAILWAY) {
      return TPartialModels.TSR_RAILWAY_FACE;
    }

    return super.getSignFace(signType);
  }

  @Override
  public Result execute(CompoundTag tag, Train train, double distance) {
    if (distance < Math.max(1, Math.abs(train.speed) * 1.1)) {
      return new Result().restorePermanent();
    }

    return null;
  }

  @Override
  @OnlyIn(Dist.CLIENT)
  public void render(TramSignBlock.SignType signType, CompoundTag tag, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
    int fontColor = signType == TramSignBlock.SignType.RAILWAY
      ? 0
      : 0xdc2626;

    SignDemand.renderTextInCenter("T", fontColor, .4f/16f, ms, buffer, light);
  }
}
