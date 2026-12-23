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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import com.fiskmods.heroes.client.compat.GL11;

public class HudElementDeathMessages extends HudElement {
   public static final ResourceLocation TYPE_ICONS = new ResourceLocation("fisktag", "textures/gui/icons.png");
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

      int w = 200;
      int h = 18;
      float scale = 1.0F;
      float padding = 20.0F;
      this.setupAlpha();
      GL11.glPushMatrix();
      if (this.mc.gameSettings.guiScale == 0) {
         scale *= 0.75F;
         GL11.glScalef(scale, scale, scale);
      }

      float y = padding;

      for (int i = this.messages.size() - 1; i >= 0; i--) {
         HudElementDeathMessages.DeathMessage message = this.messages.get(i);
         float t = FiskMath.curve(message.getTimer());
         GL11.glPushMatrix();
         GL11.glTranslatef(width / scale - padding, message.finished ? y : y * t, 0.0F);
         message.render(type, mouseX, mouseY, partialTicks);
         GL11.glPopMatrix();
         y += message.finished ? h : h * t;
      }

      GL11.glPopMatrix();
      this.finishAlpha();
      return true;
   }

   @Override
   public void updateTick() {
      if (!this.mc.isGamePaused()) {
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

      private void render(ElementType type, int mouseX, int mouseY, float partialTicks) {
         Tessellator tessellator = Tessellator.instance;
         String s = this.target.getCommandSenderName();
         int x = -HudElementDeathMessages.this.mc.fontRendererObj.getStringWidth(s);
         float f = this.getTimer();
         int transparency = Math.round(255.0F * f) & 0xFF;
         if (transparency > 4) {
            HudElementDeathMessages.this.drawString(HudElementDeathMessages.this.mc.fontRendererObj, s, x, 0, this.getColor(this.target) | transparency << 24);
         }

         int gap = 7;
         if (this.weapon != null) {
            WeaponRenderer renderer = WeaponRenderer.get(this.weapon);
            TblModelBase model;
            if (renderer != null && (model = renderer.getModel()) != null) {
               AABB size = model.getBounds();
               float scale = 0.6F;
               float x1 = x + (float)(size.minZ * scale - gap);
               float y1 = (float)(4.0 - size.minY * scale - (size.maxY - size.minY) / 2.0 * scale);
               gap = (int)((size.maxZ - size.minZ) * scale + gap * 2);
               scale *= 16.0F;
               GL11.glPushMatrix();
               GL11.glTranslatef(x1, y1, HudElementDeathMessages.this.zLevel);
               GL11.glScalef(scale, scale, scale);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glDisable(2896);
               GL11.glDisable(2884);
               renderer.renderSilhouette(HudElementDeathMessages.this.mc.thePlayer, this.weapon.create(), 10066329, f);
               GL11.glEnable(2884);
               GL11.glDisable(2896);
               GL11.glPopMatrix();
            }
         } else {
            gap = 12;
            float outlineThickness = 0.5F;
            float u0 = this.damageType.ordinal() / 3.0F;
            float u1 = u0 + 0.33333334F;
            float y = HudElementDeathMessages.this.mc.fontRendererObj.FONT_HEIGHT / 2.0F;
            float w = gap / 2.0F;
            x -= gap;
            HudElementDeathMessages.this.mc.getTextureManager().bindTexture(HudElementDeathMessages.TYPE_ICONS);
            tessellator.startDrawingQuads();
            tessellator.setColorRGBA_I(7039851, Math.round(f * f * f * 255.0F));

            for (int i = -1; i <= 1; i++) {
               for (int j = -1; j <= 1; j++) {
                  tessellator.setTranslation(i * outlineThickness, j * outlineThickness, 0.0);
                  tessellator.addVertexWithUV(x - w, y + w, HudElementDeathMessages.this.zLevel, u0, 1.0);
                  tessellator.addVertexWithUV(x + w, y + w, HudElementDeathMessages.this.zLevel, u1, 1.0);
                  tessellator.addVertexWithUV(x + w, y - w, HudElementDeathMessages.this.zLevel, u1, 0.0);
                  tessellator.addVertexWithUV(x - w, y - w, HudElementDeathMessages.this.zLevel, u0, 0.0);
                  tessellator.setTranslation(0.0, 0.0, 0.0);
               }
            }

            tessellator.setColorRGBA_I(0, Math.round(f * 255.0F));
            tessellator.addVertexWithUV(x - w, y + w, HudElementDeathMessages.this.zLevel, u0, 1.0);
            tessellator.addVertexWithUV(x + w, y + w, HudElementDeathMessages.this.zLevel, u1, 1.0);
            tessellator.addVertexWithUV(x + w, y - w, HudElementDeathMessages.this.zLevel, u1, 0.0);
            tessellator.addVertexWithUV(x - w, y - w, HudElementDeathMessages.this.zLevel, u0, 0.0);
            tessellator.draw();
         }

         x -= gap + HudElementDeathMessages.this.mc.fontRendererObj.getStringWidth(s = this.attacker.getCommandSenderName());
         if (transparency > 4) {
            HudElementDeathMessages.this.drawString(HudElementDeathMessages.this.mc.fontRendererObj, s, x, 0, this.getColor(this.attacker) | transparency << 24);
         }

         int y = -1;
         int h = 10;
         int pad = 6;
         int padY = 3;
         HudElementDeathMessages.this.zLevel = HudElementDeathMessages.this.zLevel - 100.0F;
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_F(0.0F, 0.0F, 0.0F, 0.3F * f);
         tessellator.addVertex(pad, y + padY + h, HudElementDeathMessages.this.zLevel);
         tessellator.addVertex(pad, y - padY, HudElementDeathMessages.this.zLevel);
         tessellator.addVertex(x - pad, y - padY, HudElementDeathMessages.this.zLevel);
         tessellator.addVertex(x - pad, y + padY + h, HudElementDeathMessages.this.zLevel);
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         tessellator.draw();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         HudElementDeathMessages.this.zLevel = HudElementDeathMessages.this.zLevel + 100.0F;
      }

      private int getColor(LivingEntity entity) {
         return ScoreTeam.optional(entity).map(FTTeam::getUIColor, 16777215);
      }
   }
}
