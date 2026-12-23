package com.fiskmods.heroes.common.compat;

/**
 * Port fiel da interface IIcon (net.minecraft.util, 1.7.10). O sistema de
 * atlas de texturas mudou completamente; a ponte com o atlas moderno entra
 * na fase 6 (renderizacao).
 */
public interface IIcon {
   int getIconWidth();

   int getIconHeight();

   float getMinU();

   float getMaxU();

   float getMinV();

   float getMaxV();

   String getIconName();
}
