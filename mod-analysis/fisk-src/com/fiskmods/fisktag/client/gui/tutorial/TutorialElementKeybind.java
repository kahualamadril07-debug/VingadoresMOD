package com.fiskmods.fisktag.client.gui.tutorial;

import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.lwjgl.opengl.GL11;

public class TutorialElementKeybind extends TutorialElementText {
   private final IntSupplier keyCode;
   private final boolean isScroll;

   public TutorialElementKeybind(IntSupplier keyCode, boolean isScroll, Supplier<IChatComponent> text) {
      super(text);
      this.keyCode = keyCode;
      this.isScroll = isScroll;
   }

   public TutorialElementKeybind(KeyBinding key, String translationKey) {
      this(key::func_151463_i, false, () -> new ChatComponentTranslation(translationKey, new Object[]{createKeyTranslation(key.func_151463_i())}));
   }

   public static IChatComponent createScrollTranslation() {
      IChatComponent text = new ChatComponentTranslation("key.desc.scroll", new Object[0]);
      text.func_150256_b().func_150238_a(EnumChatFormatting.GOLD);
      return text;
   }

   public static IChatComponent createKeyTranslation(int c) {
      IChatComponent text = (IChatComponent)(c != -100 && c != -99
         ? new ChatComponentText("'" + GameSettings.func_74298_c(c) + "'")
         : new ChatComponentTranslation(c == -100 ? "key.desc.lmb" : "key.desc.rmb", new Object[0]));
      text.func_150256_b().func_150238_a(EnumChatFormatting.GOLD);
      return text;
   }

   @Override
   public void render(Gui gui, int x, int y, int width, int height, float partialTicks, float t, float f, float a) {
      TutorialElementKeybind.KeyType type = this.isScroll
         ? TutorialElementKeybind.KeyType.SCROLL
         : TutorialElementKeybind.KeyType.fromCode(this.keyCode.getAsInt());
      if (type != TutorialElementKeybind.KeyType.KEY) {
         x -= 10;
         GL11.glColor4f(1.0F, 1.0F, 1.0F, f);
         MC.func_110434_K().func_110577_a(ICONS);
         gui.func_73729_b(x, y - 4, MC.field_71439_g.field_70173_aa % 16 < 8 ? 15 * type.ordinal() : 0, 0, 15, 15);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         x += 18;
         this.maxW += 22;
      }

      super.render(gui, x, y, width, height, partialTicks, t, f, a);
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
