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
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StringUtils;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

public class HudElementKeybinds extends HudElement {
   public HudElementKeybinds(Minecraft mc) {
      super(mc);
   }

   @Override
   public void postRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR && SHClientConfig.showKeys && !this.mc.field_71474_y.field_74330_P) {
         HeroIteration iter = HeroTracker.iter(this.mc.field_71439_g);
         if (iter == null) {
            return;
         }

         boolean flag = StatusEffect.has(this.mc.field_71439_g, StatEffect.TUTRIDIUM_POISON);
         int yOffset = 0;
         this.setupAlpha();
         List<SHKeyBinding> keys = new ArrayList<>();

         for (SHKeyBinding k : SHKeyBinds.KEY_MAPPINGS) {
            if (!k.suitKeyDescription.equals(k.func_151464_g())) {
               keys.add(k);
            }
         }

         if (SHHelper.canEquipWeapon(this.mc.field_71439_g, iter.hero)) {
            keys.add(SHKeyBinds.WEAPON);
         }

         for (SHKeyBinding k : keys) {
            String keyName = getButtonName(k.func_151463_i());
            boolean disabled = flag || k.keyValue.equals("SUPER_SPEED") && !Modifier.SUPER_SPEED.isActive(this.mc.field_71439_g);
            if (!disabled && k.func_151470_d() && k.needsMoreInput()) {
               keyName = keyName
                  + EnumChatFormatting.GRAY
                  + " + "
                  + EnumChatFormatting.YELLOW
                  + (
                     k.hasScroll()
                        ? I18n.func_135052_a("key.desc.scroll", new Object[0])
                        : getButtonName((k.hasLeftClick() ? this.mc.field_71474_y.field_74312_F : this.mc.field_71474_y.field_74313_G).func_151463_i())
                  );
            }

            String s = EnumChatFormatting.YELLOW
               + keyName
               + EnumChatFormatting.GRAY
               + " - "
               + EnumChatFormatting.RESET
               + I18n.func_135052_a(k.suitKeyDescription, new Object[0]);
            if (disabled) {
               s = EnumChatFormatting.STRIKETHROUGH + StringUtils.func_76338_a(s);
            }

            GL11.glColor4f(0.0F, 0.0F, 0.0F, 0.3F);
            GL11.glDisable(3553);
            this.func_73729_b(18, 18 + yOffset, 0, 0, this.mc.field_71466_p.func_78256_a(s) + 4, this.mc.field_71466_p.field_78288_b + 2);
            GL11.glEnable(3553);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            this.mc.field_71466_p.func_78276_b(s, 20, 20 + yOffset, -1);
            yOffset += this.mc.field_71466_p.field_78288_b + 2;
         }

         this.finishAlpha();
      }
   }

   public static String getButtonName(int keyCode) {
      switch (keyCode) {
         case -100:
            return I18n.func_135052_a("key.desc.lmb", new Object[0]);
         case -99:
            return I18n.func_135052_a("key.desc.rmb", new Object[0]);
         default:
            return GameSettings.func_74298_c(keyCode);
      }
   }
}
