package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de HudElementGunAmmo (1.7.10): contador e icone da bala da arma em mao.
 * Adaptacao 1.21.1: RenderItem/IIcon viram GuiGraphics.renderItem do item do componente.
 */
public class HudElementGunAmmo extends HudElement {
   private Bullet prevBullet;
   private int prevAmmo;
   private int highlight;

   public HudElementGunAmmo(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type == ElementType.HOTBAR) {
         ItemStack stack = this.mc.player.getMainHandItem();
         if (!stack.isEmpty() && stack.getItem() instanceof IGun) {
            int ammo = IReloadableWeapon.getAmmo(stack);
            int max = ((IReloadableWeapon)stack.getItem()).getMaxAmmo(stack);
            Bullet bullet = ammo > 0 ? IGun.getBulletType(stack) : null;
            String s = ChatFormatting.DARK_GRAY + "/" + ChatFormatting.GRAY + max;
            int w = this.stringWidth(s) + 19;
            int x = width / 2 - w / 2;
            int y = height / 2 + 26;
            this.setupAlpha();
            float alpha = 0.4F + 0.6F * Mth.clamp((this.highlight - partialTicks) / 10.0F, 0.0F, 1.0F);
            if (bullet == null) {
               bullet = new Bullet();
               this.glColor(0.5F, 0.5F, 0.5F, alpha * 0.6F);
            } else {
               this.glColor(1.0F, 1.0F, 1.0F, alpha);
            }

            if (bullet.getCasing() != null && bullet.getCasing().getItem() != null) {
               this.graphics.renderItem(new ItemStack(bullet.getCasing().getItem()), x, y);
            }

            if (bullet.getTip() != null && bullet.getTip().getItem() != null) {
               this.graphics.renderItem(new ItemStack(bullet.getTip().getItem()), x, y);
            }

            this.resetColor();
            int opacity = Math.max(Math.round(255.0F * alpha), 4);
            this.drawString(
               (ammo > 0 ? ChatFormatting.YELLOW : ChatFormatting.RED) + String.valueOf(ammo) + s,
               x + 17 - this.stringWidth(String.valueOf(ammo)),
               y + 18 - this.fontHeight(),
               16777215 | opacity << 24
            );
            this.finishAlpha();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }

      return true;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         ItemStack stack = this.mc.player.getMainHandItem();
         if (!stack.isEmpty() && stack.getItem() instanceof IGun) {
            int ammo = IReloadableWeapon.getAmmo(stack);
            Bullet bullet = ammo > 0 ? IGun.getBulletType(stack) : null;
            if (!Objects.equals(bullet, this.prevBullet) || ammo > this.prevAmmo || ammo == 0) {
               this.highlight = 30;
               this.prevBullet = bullet;
            } else if (this.highlight > 0) {
               this.highlight--;
            }

            this.prevAmmo = ammo;
         } else {
            this.highlight = 0;
            this.prevBullet = null;
         }
      }
   }
}
