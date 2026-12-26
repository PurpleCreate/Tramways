package purplecreate.tramways.polyfill;

import net.minecraft.world.InteractionResult;

public enum ItemInteractionResult {
  SUCCESS(InteractionResult.SUCCESS),
  CONSUME(InteractionResult.CONSUME),
  CONSUME_PARTIAL(InteractionResult.CONSUME_PARTIAL),
  PASS_TO_DEFAULT_BLOCK_INTERACTION(InteractionResult.PASS),
  SKIP_DEFAULT_BLOCK_INTERACTION(InteractionResult.PASS),
  FAIL(InteractionResult.FAIL);

  final InteractionResult mapTo;

  ItemInteractionResult(InteractionResult mapTo) {
    this.mapTo = mapTo;
  }

  public InteractionResult result() {
    return mapTo;
  }
}
