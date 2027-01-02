package com.fiskmods.fisktag.client.gui;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.render.weapon.WeaponRenderer;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.proxy.ClientProxyFT;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.client.hud.HudElement;
import com.fiskmods.heroes.client.pack.json.model.TblModelBase;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/**
 * Port fiel de HudElementDeathMessages (fisktag 1.7.10): feed de mortes da partida.
 * NOTA (1.21.1): a silhueta da arma usa o renderSilhouette do port (SilhouetteShader via
 * RegisterShadersEvent, lote F9k) recebendo a pose da GUI; o ícone de tipo de dano usa blits
 * do GuiGraphics com tint via shader color (no 1.7 eram quads com outline).
 */
public class HudElementDeathMessages extends HudElement {
   public static final ResourceLocation TYPE_ICONS = ResourceLocation.fromNamespaceAndPath("fisktag", "textures/gui/icons.png");
   private static final int TICKS = 400;
   private static final int TICKS_FADEOUT = 40;
   private static final int TICKS_FADEIN = 6;
   private static final int MAX_COUNT = 8;
   private final List<HudElementDeathMessages.DeathMessage> messages = new ArrayList<>();

   public HudElementDeathMessages(Minecraft mc) {
      super(mc);
   }

   @Override
   public boolean preRender(ElementType type, int width, int height, int mouseX, int mouseY, float partialTicks) {
      if (type != ElementType.HOTBAR) {
         return true;
      }

      float scale = 1.0F;
      float padding = 20.0F;
      this.setupAlpha();
      this.graphics.pose().pushPose();
      if (this.mc.options.guiScale().get() == 0) {
         scale *= 0.75F;
         this.graphics.pose().scale(scale, scale, 1.0F);
      }

      float y = padding;

      for (int i = this.messages.size() - 1; i >= 0; i--) {
         HudElementDeathMessages.DeathMessage message = this.messages.get(i);
         float t = FiskMath.curve(message.getTimer());
         this.graphics.pose().pushPose();
         this.graphics.pose().translate(width / scale - padding, message.finished ? y : y * t, 0.0F);
         message.render();
         this.graphics.pose().popPose();
         y += message.finished ? 18 : 18 * t;
      }

      this.graphics.pose().popPose();
      this.finishAlpha();
      return true;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isPaused()) {
         for (int i = 0; i < this.messages.size(); i++) {
            HudElementDeathMessages.DeathMessage message = this.messages.get(i);
            if (i + 8 < this.messages.size()) {
               message.exit();
            }

            if (message.tick()) {
               this.messages.remove(i);
               i--;
            }
         }
      }
   }

   public void add(LivingEntity attacker, LivingEntity target, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon) {
      this.messages.add(new HudElementDeathMessages.DeathMessage(attacker, target, damageType, weapon));
   }

   public static void addMessage(LivingEntity attacker, LivingEntity target, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon) {
      ClientProxyFT.GUI_OVERLAY.hudDeathMessages.add(attacker, target, damageType, weapon);
   }

   private static int argb(int rgb, int alpha) {
      return (alpha << 24) | (rgb & 0xFFFFFF);
   }

   private class DeathMessage {
      private float timer;
      private float prevTimer;
      private boolean finished;
      private int ticks;
      private final LivingEntity attacker;
      private final LivingEntity target;
      private final FTPlayerData.FTDamageType damageType;
      private final FiskTagWeapon weapon;

      public DeathMessage(LivingEntity attacker, LivingEntity target, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon) {
         this.attacker = attacker;
         this.target = target;
         this.damageType = damageType;
         this.weapon = weapon;
      }

      private float getTimer() {
         return SHRenderHelper.interpolate(this.timer, this.prevTimer);
      }

      private boolean tick() {
         this.prevTimer = this.timer;
         this.ticks++;
         if (this.ticks > 400) {
            this.exit();
         }

         if (this.finished) {
            if (this.timer >= 0.0F && (this.timer -= 0.025F) < 0.0F) {
               return true;
            }
         } else if (this.timer < 1.0F) {
            this.timer += 0.16666667F;
         }

         return this.timer < 0.0F;
      }

      private void exit() {
         this.finished = true;
      }

      private void render() {
         String s = this.target.getName().getString();
         int x = -HudElementDeathMessages.this.stringWidth(s);
         float f = this.getTimer();
         int transparency = Math.round(255.0F * f) & 0xFF;
         String attackerName = this.attacker.getName().getString();
         int gap = 7;
         int iconX = x;
         int iconGap;
         if (this.weapon != null) {
            WeaponRenderer renderer = WeaponRenderer.get(this.weapon);
            TblModelBase model;
            if (renderer != null && (model = renderer.getModel()) != null) {
               AABB size = model.getBounds();
               float scale = 0.6F;
               float x1 = x + (float)(size.minZ * scale - gap);
               float y1 = (float)(4.0 - size.minY * scale - (size.maxY - size.minY) / 2.0 * scale);
               iconGap = (int)((size.maxX - size.minZ) * scale + gap * 2);
               scale *= 16.0F;
               HudElementDeathMessages.this.graphics.pose().pushPose();
               HudElementDeathMessages.this.graphics.pose().translate(x1, y1, 0.0F);
               HudElementDeathMessages.this.graphics.pose().scale(scale, scale, scale);
               HudElementDeathMessages.this.graphics.pose().mulPose(new org.joml.Quaternionf().setAngleAxis((float)(-Math.PI / 2.0), 0.0F, 1.0F, 0.0F));
               renderer.renderSilhouette(HudElementDeathMessages.this.mc.player, this.weapon.create(), 10066329, f, HudElementDeathMessages.this.graphics.pose());
               HudElementDeathMessages.this.graphics.pose().popPose();
            } else {
               iconGap = gap;
            }
         } else {
            iconGap = 12;
            float outlineThickness = 0.5F;
            float u0 = this.damageType.ordinal() / 3.0F;
            float u1 = u0 + 0.33333334F;
            float y = HudElementDeathMessages.this.fontHeight() / 2.0F;
            float w = iconGap / 2.0F;
            iconX -= iconGap;
            int su = (int)(u0 * 256.0F);
            int sw = (int)((u1 - u0) * 256.0F);
            float cr = (7039851 >> 16 & 0xFF) / 255.0F;
            float cg = (7039851 >> 8 & 0xFF) / 255.0F;
            float cb = (7039851 & 0xFF) / 255.0F;

            for (int i = -1; i <= 1; i++) {
               for (int j = -1; j <= 1; j++) {
                  RenderSystem.setShaderColor(cr, cg, cb, f * f * f);
                  HudElementDeathMessages.this.graphics.blit(
                     TYPE_ICONS, (int)(iconX - w + i * outlineThickness), (int)(y - w + j * outlineThickness), (int)(w * 2), (int)(w * 2), su, 0, sw, 256, 256, 256
                  );
               }
            }

            RenderSystem.setShaderColor(0.0F, 0.0F, 0.0F, f);
            HudElementDeathMessages.this.graphics.blit(TYPE_ICONS, (int)(iconX - w), (int)(y - w), (int)(w * 2), (int)(w * 2), su, 0, sw, 256, 256, 256);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }

         int x2 = iconX - iconGap - HudElementDeathMessages.this.stringWidth(attackerName);
         int y = -1;
         int h = 10;
         int pad = 6;
         int padY = 3;
         HudElementDeathMessages.this.graphics.fill(pad, y - padY, x2 - pad, y + padY + h, argb(0, Math.round(0.3F * f * 255.0F)));
         if (transparency > 4) {
            HudElementDeathMessages.this.drawString(s, x, 0, this.getColor(this.target) | transparency << 24);
            HudElementDeathMessages.this.drawString(attackerName, x2, 0, this.getColor(this.attacker) | transparency << 24);
         }
      }

      private int getColor(LivingEntity entity) {
         return ScoreTeam.optional(entity).map(FTTeam::getUIColor, 16777215);
      }
   }
}
