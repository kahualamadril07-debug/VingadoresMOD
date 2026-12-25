package com.fiskmods.heroes.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de HudElement (1.7.10): elemento base do HUD.
 * Adaptacao 1.21.1: Gui/GuiIngameForge e GL imediato viram GuiGraphics
 * (blit/fill/texto com RenderSystem.setShaderColor no lugar de glColor4f;
 * blend/alphaTest do pipeline GUI substituem setupAlpha/finishAlpha).
 * ElementType replica o enum de overlay do Forge original.
 */
public abstract class HudElement {
   public static final ResourceLocation ICONS = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/gui/icons.png");
   public static final ResourceLocation WIDGETS = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/gui/widgets.png");
   protected final Minecraft mc;
   protected GuiGraphics graphics;
   private ResourceLocation boundTexture;
   protected float curR = 1.0F;
   protected float curG = 1.0F;
   protected float curB = 1.0F;
   protected float curA = 1.0F;

   public enum ElementType {
      HOTBAR,
      HELMET,
      CROSSHAIRS,
      BOSSHEALTH,
      ALL
   }

   public HudElement(Minecraft mc) {
      this.mc = mc;
   }

   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      return true;
   }

   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
   }

   public void updateTick() {
   }

   public void keyPress() {
   }

   // fiel: setupAlpha original (blend+alphaTest GL) — pipeline GUI 1.21.1 ja aplica ambos
   protected void setupAlpha() {
   }

   protected void finishAlpha() {
   }

   /** Equivalente a glColor4f: cor de shader atual (tinta blits e preenche fills). */
   protected void glColor(float r, float g, float b, float a) {
      this.curR = r;
      this.curG = g;
      this.curB = b;
      this.curA = a;
      RenderSystem.setShaderColor(r, g, b, a);
   }

   protected void resetColor() {
      this.glColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   protected int packColor() {
      int a = clamp255(this.curA);
      int r = clamp255(this.curR);
      int g = clamp255(this.curG);
      int b = clamp255(this.curB);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private static int clamp255(float v) {
      int i = Math.round(v * 255.0F);
      return i < 0 ? 0 : Math.min(i, 255);
   }

   protected void bindTexture(ResourceLocation texture) {
      this.boundTexture = texture;
   }

   /** Equivalente a func_73729_b com textura (256x256). */
   protected void blit(int x, int y, int u, int v, int w, int h) {
      this.graphics.blit(this.boundTexture, x, y, w, h, u, v, w, h, 256, 256);
   }

   /** Equivalente a func_73729_b com textura e tamanho de UV explicitos. */
   protected void blitTex(ResourceLocation texture, int x, int y, int u, int v, int w, int h, int texWidth, int texHeight) {
      this.graphics.blit(texture, x, y, w, h, u, v, w, h, texWidth, texHeight);
   }

   /** Blit com destino maior que a fonte (estica texels, como no drawBox original). */
   protected void blitScaled(ResourceLocation texture, int x, int y, int destW, int destH, int u, int v, int srcW, int srcH, int texWidth, int texHeight) {
      this.graphics.blit(texture, x, y, destW, destH, u, v, srcW, srcH, texWidth, texHeight);
   }

   /** Equivalente a func_73729_b sem textura (quad colorido com a cor atual). */
   protected void fillRect(int x, int y, int w, int h) {
      this.graphics.fill(x, y, x + w, y + h, this.packColor());
   }

   protected int stringWidth(String s) {
      return this.mc.font.width(s);
   }

   protected int fontHeight() {
      return this.mc.font.lineHeight;
   }

   /** Equivalente a func_73731_b (texto sem sombra). */
   protected void drawString(String s, int x, int y, int color) {
      this.graphics.drawString(this.mc.font, s, x, y, color);
   }

   /** Equivalente a drawString com sombra (func_78276_b). */
   protected void drawStringShadow(String s, int x, int y, int color) {
      this.graphics.drawString(this.mc.font, s, x, y, color, true);
   }

   /** Equivalente a func_73732_a (texto centralizado sem sombra). */
   protected void drawCentered(String s, int x, int y, int color) {
      this.graphics.drawCenteredString(this.mc.font, s, x, y, color);
   }
}
