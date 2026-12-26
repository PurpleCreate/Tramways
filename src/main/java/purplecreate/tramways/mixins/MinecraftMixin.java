package purplecreate.tramways.mixins;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.realmsclient.client.RealmsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.main.GameConfig;
import net.minecraft.server.packs.resources.ReloadInstance;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import purplecreate.tramways.content.announcements.engine.tts.TTSVoices;
import purplecreate.tramways.content.announcements.engine.tts.VoicesLoadFailureScreen;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
  @Shadow
  public abstract void setScreen(@Nullable Screen p_91153_);

  @WrapMethod(method = "setInitialScreen")
  private void tramways$voiceLoadFailureScreen(RealmsClient realms, ReloadInstance reload, GameConfig.QuickPlayData quickPlay, Operation<Void> original) {
    if (TTSVoices.getSucceeded()) {
      original.call(realms, reload, quickPlay);
    } else {
      setScreen(new VoicesLoadFailureScreen(() -> {
        original.call(realms, reload, quickPlay);
      }));
    }
  }
}
