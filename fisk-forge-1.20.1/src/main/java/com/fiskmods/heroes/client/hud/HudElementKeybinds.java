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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.client.Options;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.StringUtil;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementKeybinds extends HudElement {
   public HudElementKeybinds(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && SHClientConfig.showKeys && !this.mc.gameSettings.showDebugInfo) {
         HeroIteration iter = HeroTracker.iter(this.mc.thePlayer);
         if (iter == null) {
            return;
         }

         boolean flag = StatusEffect.has(this.mc.thePlayer, StatEffect.TUTRIDIUM_POISON);
         int yOffset = 0;
         this.setupAlpha();
         List<SHKeyBinding> keys = new ArrayList<>();

         for (SHKeyBinding k : SHKeyBinds.KEY_MAPPINGS) {
            if (!k.suitKeyDescription.equals(k.getKeyDescription())) {
               keys.add(k);
            }
         }

         if (SHHelper.canEquipWeapon(this.mc.thePlayer, iter.hero)) {
            keys.add(SHKeyBinds.WEAPON);
         }

         for (SHKeyBinding k : keys) {
            String keyName = getButtonName(k.getKeyCode());
            boolean disabled = flag || k.keyValue.equals("SUPER_SPEED") && !Modifier.SUPER_SPEED.isActive(this.mc.thePlayer);
            if (!disabled && k.getIsKeyPressed() && k.needsMoreInput()) {
               keyName = keyName
                  + EnumChatFormatting.GRAY
                  + " + "
                  + EnumChatFormatting.YELLOW
                  + (
                     k.hasScroll()
                        ? I18n.format("key.desc.scroll", new Object[0])
                        : getButtonName((k.hasLeftClick() ? this.mc.gameSettings.keyBindAttack : this.mc.gameSettings.keyBindUseItem).getKeyCode())
                  );
            }

            String s = EnumChatFormatting.YELLOW
               + keyName
               + EnumChatFormatting.GRAY
               + " - "
               + EnumChatFormatting.RESET
               + I18n.format(k.suitKeyDescription, new Object[0]);
            if (disabled) {
               s = EnumChatFormatting.STRIKETHROUGH + StringUtils.stripControlCodes(s);
            }

            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.3F);
            GL11.glDisable(3553);
            this.drawTexturedModalRect(18, 18 + yOffset, 0, 0, this.mc.fontRendererObj.getStringWidth(s) + 4, this.mc.fontRendererObj.FONT_HEIGHT + 2);
            GL11.glEnable(3553);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.fontRendererObj.drawString(s, 20, 20 + yOffset, -1);
            yOffset += this.mc.fontRendererObj.FONT_HEIGHT + 2;
         }

         this.finishAlpha();
      }
   }

   public static String getButtonName(int keyCode) {
      switch (keyCode) {
         case -100:
            return I18n.format("key.desc.lmb", new Object[0]);
         case -99:
            return I18n.format("key.desc.rmb", new Object[0]);
         default:
            return GameSettings.getKeyDisplayString(keyCode);
      }
   }
}
