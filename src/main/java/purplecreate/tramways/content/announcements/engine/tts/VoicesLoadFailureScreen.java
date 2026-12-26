package purplecreate.tramways.content.announcements.engine.tts;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import purplecreate.tramways.Tramways;

import java.util.List;

public class VoicesLoadFailureScreen extends Screen {
  private static final Component TITLE = Tramways.translatable("announcements.voice_load_failure.title");
  private static final Component MESSAGE = Tramways.translatable("announcements.voice_load_failure.message");
  private static final Component OK = Component.translatable("gui.ok");
  private static final Component QUIT = Component.translatable("menu.quit");

  private List<FormattedCharSequence> message;
  private final Runnable onClose;

  public VoicesLoadFailureScreen(Runnable onClose) {
    super(TITLE);
    this.onClose = onClose;
  }

  @Override
  protected void init() {
    int safe = width - 50;
    message = font.split(MESSAGE, safe);

    int w = safe / 2 - 5;
    int y = 130 + message.size() * font.lineHeight;
    this.addRenderableWidget(
      Button.builder(OK, b -> onClose()).bounds(25, y, w, 20).build()
    );
    this.addRenderableWidget(
      Button.builder(QUIT, b -> minecraft.stop()).bounds(w + 35, y, w, 20).build()
    );
  }

  @Override
  public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    renderBackground(graphics, mouseX, mouseY, partialTick);
    super.render(graphics, mouseX, mouseY, partialTick);

    graphics.drawCenteredString(font, TITLE, width / 2, 90, 16777215);

    for (int i = 0; i < message.size(); i++) {
      graphics.drawCenteredString(font, message.get(i), width / 2, 110 + i * font.lineHeight, 16777215);
    }
  }

  public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
    guiGraphics.fillGradient(0, 0, this.width, this.height, -12574688, -11530224);
  }

  @Override
  public void onClose() {
    onClose.run();
  }
}
