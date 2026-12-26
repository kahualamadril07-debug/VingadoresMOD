// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics.screen;

import java.awt.Rectangle;

@FunctionalInterface
public interface ButtonFactory {
   AbstractButton create(Screen var1, Rectangle var2);
}
