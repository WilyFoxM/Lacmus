package ru.wilyfox.lacmus.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Since 26.4 the graphics extractor carries the mouse position and frame timing. */
public abstract class SettingsScreen extends Screen {
  protected SettingsScreen(Component title) {
    super(title);
  }

  protected abstract void drawPanel(GuiGraphicsExtractor g, int mx, int my, float delta);

  //? if >=26.4 {
  /*@Override
  public final void extractRenderState(GuiGraphicsExtractor g) {
    drawPanel(g, g.mouseX(), g.mouseY(), g.deltaTracker().getGameTimeDeltaPartialTick(false));
    super.extractRenderState(g);
  }

  @Override
  public final void extractBackground(GuiGraphicsExtractor g) {}

  protected final void panorama(GuiGraphicsExtractor g, float delta) {
    extractPanorama(g);
  }

  protected final void drawRow(AbstractWidget row, GuiGraphicsExtractor g, int mx, int my, float delta) {
    row.extractRenderState(g);
  }
  *///?} else {
  @Override
  public final void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
    drawPanel(g, mx, my, delta);
    super.extractRenderState(g, mx, my, delta);
  }

  @Override
  public final void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {}

  protected final void panorama(GuiGraphicsExtractor g, float delta) {
    extractPanorama(g, delta);
  }

  protected final void drawRow(AbstractWidget row, GuiGraphicsExtractor g, int mx, int my, float delta) {
    row.extractRenderState(g, mx, my, delta);
  }
  //?}
}
