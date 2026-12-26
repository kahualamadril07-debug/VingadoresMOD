// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics;

import java.awt.image.BufferedImage;

public interface IDisplayScreen {
   void init(BufferedImage var1, int var2, int var3);

   void draw(BufferedImage var1);

   void clear();
}
