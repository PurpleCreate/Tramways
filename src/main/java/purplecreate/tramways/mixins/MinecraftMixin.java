package purplecreate.tramways.mixins;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import purplecreate.tramways.content.announcements.engine.tts.TTSVoices;
import purplecreate.tramways.content.announcements.engine.tts.VoicesLoadFailureScreen;

import java.util.List;
import java.util.function.Function;

@Mixin(Minecraft.class)
public class MinecraftMixin {
  @Inject(method = "addInitialScreens", at = @At("RETURN"))
  private void tramways$voiceLoadFailureScreen(List<Function<Runnable, Screen>> output, CallbackInfo ci) {
    if (!TTSVoices.getSucceeded()) {
      output.add(VoicesLoadFailureScreen::new);
    }
  }
}
