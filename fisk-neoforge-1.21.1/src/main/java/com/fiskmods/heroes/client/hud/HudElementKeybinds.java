package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.client.keybinds.SHKeyBinding;
import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.util.SHHelper;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.StringUtil;

/**
 * Port fiel de HudElementKeybinds (1.7.10): lista de teclas do traje no canto superior.
 * Adaptacao 1.21.1: codigos LWJGL2 (-100/-99) convertidos dos botoes de mouse GLFW.
 */
public class HudElementKeybinds extends HudElement {
   public HudElementKeybinds(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && SHClientConfig.showKeys && !this.mc.options.hideGui) {
         HeroIteration iter = HeroTracker.iter(this.mc.player);
         if (iter == null) {
            return;
         }

         boolean flag = StatusEffect.has(this.mc.player, StatEffect.TUTRIDIUM_POISON);
         int yOffset = 0;
         this.setupAlpha();
         List<SHKeyBinding> keys = new ArrayList<>();

         for (SHKeyBinding k : SHKeyBinds.KEY_MAPPINGS) {
            if (k != null && !k.suitKeyDescription.equals(k.getName())) {
               keys.add(k);
            }
         }

         if (SHHelper.canEquipWeapon(this.mc.player, iter.hero)) {
            keys.add(SHKeyBinds.WEAPON);
         }

         for (SHKeyBinding k : keys) {
            String keyName = getButtonName(keyCodeOf(k));
            boolean disabled = flag || k.keyValue.equals("SUPER_SPEED") && !Modifier.SUPER_SPEED.isActive(this.mc.player);
            if (!disabled && k.isDown() && k.needsMoreInput()) {
               keyName = keyName
                  + ChatFormatting.GRAY
                  + " + "
                  + ChatFormatting.YELLOW
                  + (
                     k.hasScroll()
                        ? I18n.get("key.desc.scroll")
                        : getButtonName(keyCodeOf(k.hasLeftClick() ? this.mc.options.keyAttack : this.mc.options.keyUse))
                  );
            }

            String s = ChatFormatting.YELLOW
               + keyName
               + ChatFormatting.GRAY
               + " - "
               + ChatFormatting.RESET
               + I18n.get(k.suitKeyDescription);
            if (disabled) {
               s = ChatFormatting.STRIKETHROUGH + StringUtil.stripColor(s);
            }

            this.glColor(0.0F, 0.0F, 0.0F, 0.3F);
            this.fillRect(18, 18 + yOffset, this.stringWidth(s) + 4, this.fontHeight() + 2);
            this.resetColor();
            this.drawStringShadow(s, 20, 20 + yOffset, -1);
            yOffset += this.fontHeight() + 2;
         }

         this.finishAlpha();
      }
   }

   /** Equivalente a func_151463_i com conversao de botoes de mouse para -100/-99. */
   public static int keyCodeOf(KeyMapping keyBind) {
      InputConstants.Key key = keyBind.getKey();
      if (key.getType() == InputConstants.Type.MOUSE) {
         return key.getValue() == 0 ? -100 : -99;
      }

      return key.getValue();
   }

   public static String getButtonName(int keyCode) {
      switch (keyCode) {
         case -100:
            return I18n.get("key.desc.lmb");
         case -99:
            return I18n.get("key.desc.rmb");
         default:
            return InputConstants.getKey(InputConstants.Type.KEYSYM, keyCode).getDisplayName().getString();
      }
   }
}
