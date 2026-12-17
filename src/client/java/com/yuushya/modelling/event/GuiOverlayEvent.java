package com.yuushya.modelling.event;

import com.yuushya.modelling.Yuushya;
import com.yuushya.modelling.gui.PickColorOverlay;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public class GuiOverlayEvent {
   public static void register() {
      HudElementRegistry.attachElementAfter(VanillaHudElements.CROSSHAIR, Yuushya.id("pick_color"), new PickColorOverlay());
   }
}
