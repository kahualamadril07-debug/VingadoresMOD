package com.fiskmods.fisktag.client.gui.tutorial;

import com.fiskmods.heroes.client.hud.HudElementKeybinds;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Port fiel de TutorialElementKeybind (fisktag 1.7.10): passo do tutorial com tecla/mouse.
 * NOTA (1.21.1): func_151463_i (código LWJGL 1.7, -100/-99 p/ mouse) vira
 * HudElementKeybinds.keyCodeOf; o nome da tecla usa o display name moderno do KeyMapping.
 */
public class TutorialElementKeybind extends TutorialElementText {
   private final IntSupplier keyCode;
   private final boolean isScroll;

   public TutorialElementKeybind(IntSupplier keyCode, boolean isScroll, Supplier<Component> text) {
      super(text);
      this.keyCode = keyCode;
      this.isScroll = isScroll;
   }

   public TutorialElementKeybind(KeyMapping key, String translationKey) {
      this(() -> HudElementKeybinds.keyCodeOf(key), false, () -> Component.translatable(translationKey, createKeyTranslation(key)));
   }

   public static Component createScrollTranslation() {
      MutableComponent text = Component.translatable("key.desc.scroll");
      text.withStyle(ChatFormatting.GOLD);
      return text;
   }

   public static Component createKeyTranslation(int c) {
      MutableComponent text = c != -100 && c != -99
         ? Component.literal("'?'")
         : Component.translatable(c == -100 ? "key.desc.lmb" : "key.desc.rmb");
      text.withStyle(ChatFormatting.GOLD);
      return text;
   }

   public static Component createKeyTranslation(KeyMapping key) {
      MutableComponent text;
      int c = HudElementKeybinds.keyCodeOf(key);
      if (c == -100 || c == -99) {
         text = Component.translatable(c == -100 ? "key.desc.lmb" : "key.desc.rmb").copy();
      } else {
         text = Component.literal("'" + key.getDefaultKey().getDisplayName().getString() + "'");
      }

      text.withStyle(ChatFormatting.GOLD);
      return text;
   }

   @Override
   public void render(GuiGraphics graphics, int x, int y, int width, int height, float partialTicks, float t, float f, float a) {
      TutorialElementKeybind.KeyType type = this.isScroll
         ? TutorialElementKeybind.KeyType.SCROLL
         : TutorialElementKeybind.KeyType.fromCode(this.keyCode.getAsInt());
      if (type != TutorialElementKeybind.KeyType.KEY) {
         x -= 10;
         com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, f);
         graphics.blit(ICONS, x, y - 4, 15, 15, MC.player.tickCount % 16 < 8 ? 15 * type.ordinal() : 0, 0, 15, 15, 256, 256);
         com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         x += 18;
         this.maxW += 22;
      }

      super.render(graphics, x, y, width, height, partialTicks, t, f, a);
   }

   public enum KeyType {
      KEY,
      LMOUSE,
      RMOUSE,
      SCROLL;

      KeyType() {
      }

      public TutorialElementKeybind.KeyType flip() {
         return this == LMOUSE ? RMOUSE : (this == RMOUSE ? LMOUSE : this);
      }

      public static TutorialElementKeybind.KeyType fromCode(int keyCode) {
         return keyCode == -100 ? LMOUSE : (keyCode == -99 ? RMOUSE : KEY);
      }
   }
}
