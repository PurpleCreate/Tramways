package purplecreate.tramways.polyfill;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Function;

public interface IBEPolyfill<T extends BlockEntity> extends IBE<T> {
  default ItemInteractionResult onBlockEntityUseItemOn(BlockGetter world, BlockPos pos, Function<T, ItemInteractionResult> action) {
    return getBlockEntityOptional(world, pos)
      .map(action)
      .orElse(ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
  }
}
