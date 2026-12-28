package purplecreate.tramways.content.announcements.config.gui;

import com.simibubi.create.AllKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import purplecreate.tramways.Tramways;

public class ConfigureButton extends AbstractButton {
  private static final ResourceLocation SPRITE = Tramways.rl("textures/gui/create_button.png");
  private final Runnable onPress;

  public ConfigureButton(int x, int y, int width, int height, Component message, Runnable onPress) {
    super(x, y, width, height, message);
    this.onPress = onPress;
  }

  @Override
  public void onPress() {
    onPress.run();
  }

  @Override
  protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    int x = isHovered ? AllKeys.isMouseButtonDown(0) ? 18 : 36 : 0;
    int textColor = (active ? 0xFFFFFF : 0xA0A0A0) | Mth.ceil(alpha * 255.0F) << 24;
    graphics.blitNineSliced(SPRITE, getX(), getY(), width, height, 6, 18, 18, x, 0);
    renderString(graphics, Minecraft.getInstance().font, textColor);
  }

  @Override
  protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
    defaultButtonNarrationText(narrationElementOutput);
  }
}
