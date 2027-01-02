package com.fiskmods.fisktag.common.proxy;

import com.fiskmods.fisktag.client.gui.GuiOverlayFT;

/**
 * Port parcial de ClientProxyFT (fisktag 1.7.10): detém o overlay FT do HUD.
 * NOTA (1.21.1): os registros de handlers/renderers do proxy original moram no
 * construtor cliente do FiskHeroes (molde dos demais lotes).
 */
public class ClientProxyFT {
   public static final GuiOverlayFT GUI_OVERLAY = new GuiOverlayFT();

   public ClientProxyFT() {
   }
}
