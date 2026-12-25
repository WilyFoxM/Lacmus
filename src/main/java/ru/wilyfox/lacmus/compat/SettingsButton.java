package ru.wilyfox.lacmus.compat;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/** Adapts the button drawing callback to the mouse coordinates used by the settings. */
public abstract class SettingsButton extends Button {
  protected SettingsButton(int x, int y, int width, int height, Component label, OnPress action) {
    super(x, y, width, height, label, action, java.util.function.Supplier::get);
  }

  protected abstract void drawButton(GuiGraphicsExtractor g, int mx, int my);

  @Override
  //? if >=26.4 {
  /*protected final void extractContents(GuiGraphicsExtractor g) {
    drawButton(g, g.mouseX(), g.mouseY());
  }
  *///?} else {
  protected final void extractContents(GuiGraphicsExtractor g, int mx, int my, float delta) {
    drawButton(g, mx, my);
  }
  //?}
}
