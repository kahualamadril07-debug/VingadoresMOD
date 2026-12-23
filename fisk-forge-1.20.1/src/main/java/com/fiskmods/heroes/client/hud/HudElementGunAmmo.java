package com.fiskmods.heroes.client.hud;

import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.item.weapon.IGun;
import com.fiskmods.heroes.common.item.weapon.IReloadableWeapon;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.RenderItem;
import com.fiskmods.heroes.client.compat.TextureMap;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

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
         ItemStack stack = this.mc.thePlayer.getHeldItem();
         if (stack != null && stack.getItem() instanceof IGun) {
            int ammo = IReloadableWeapon.getAmmo(stack);
            int max = ((IReloadableWeapon)stack.getItem()).getMaxAmmo(stack);
            Bullet bullet = ammo > 0 ? IGun.getBulletType(stack) : null;
            String s = EnumChatFormatting.DARK_GRAY + "/" + EnumChatFormatting.GRAY + max;
            int w = this.mc.fontRendererObj.getStringWidth(s) + 19;
            int x = width / 2 - w / 2;
            int y = height / 2 + 26;
            this.setupAlpha();
            float alpha = 0.4F + 0.6F * Mth.clamp_float((this.highlight - partialTicks) / 10.0F, 0.0F, 1.0F);
            if (bullet == null) {
               bullet = new Bullet();
               GL11.glColor4f(0.5F, 0.5F, 0.5F, alpha * 0.6F);
            } else {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
            }

            if (bullet != null) {
               this.mc.getTextureManager().bindTexture(TextureMap.locationItemsTexture);
               RenderItem.getInstance().renderIcon(x, y, bullet.getCasing().getIcon(), 16, 16);
               RenderItem.getInstance().renderIcon(x, y, bullet.getTip().getIcon(), 16, 16);
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            int opacity = Math.max(Math.round(255.0F * alpha), 4);
            this.mc
               .fontRendererObj
               .drawStringWithShadow(
                  (ammo > 0 ? EnumChatFormatting.YELLOW : EnumChatFormatting.RED) + String.valueOf(ammo) + s,
                  x + 17 - this.mc.fontRendererObj.getStringWidth(String.valueOf(ammo)),
                  y + 18 - this.mc.fontRendererObj.FONT_HEIGHT,
                  16777215 | opacity << 24
               );
            this.finishAlpha();
         }
      }

      return true;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
         ItemStack stack = this.mc.thePlayer.getHeldItem();
         if (stack != null && stack.getItem() instanceof IGun) {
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
