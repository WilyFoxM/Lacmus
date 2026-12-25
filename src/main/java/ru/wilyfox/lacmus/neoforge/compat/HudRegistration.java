package ru.wilyfox.lacmus.neoforge.compat;

import net.neoforged.bus.api.IEventBus;
//? if >=26.4 {
/*import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
*///?} else {
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
//?}
import ru.wilyfox.lacmus.LacmusClient;
import ru.wilyfox.lacmus.compat.HudLayer;

/** NeoForge renamed the GUI layer event and anchors in 26.4. */
public final class HudRegistration {
  private HudRegistration() {}

  public static void register(IEventBus modBus) {
    //? if >=26.4 {
    /*modBus.addListener(
        RegisterHudLayersEvent.class,
        event -> event.registerBelow(VanillaHudLayers.CHAT, LacmusClient.HUD_ID, HudLayer::extract));
    *///?} else {
    modBus.addListener(
        RegisterGuiLayersEvent.class,
        event -> event.registerBelow(VanillaGuiLayers.CHAT, LacmusClient.HUD_ID, HudLayer::extract));
    //?}
  }
}
