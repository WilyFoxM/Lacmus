package ru.wilyfox.lacmus.compat;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import ru.wilyfox.lacmus.LacmusClient;

/** HUD layer callbacks before 26.4 passed the delta tracker separately. */
public final class HudLayer {
  private HudLayer() {}

  public static void extract(GuiGraphicsExtractor graphics, DeltaTracker delta) {
    extract(graphics);
  }

  public static void extract(GuiGraphicsExtractor graphics) {
    LacmusClient.extractHud(graphics);
  }
}
