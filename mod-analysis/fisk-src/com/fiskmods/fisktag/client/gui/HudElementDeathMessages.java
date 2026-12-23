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
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import org.lwjgl.opengl.GL11;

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
      if (this.mc.field_71474_y.field_74335_Z == 0) {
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
      if (!this.mc.func_147113_T()) {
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

   public void add(EntityLivingBase attacker, EntityLivingBase target, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon) {
      this.messages.add(new HudElementDeathMessages.DeathMessage(attacker, target, damageType, weapon));
   }

   public static void addMessage(EntityLivingBase attacker, EntityLivingBase target, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon) {
      ClientProxyFT.GUI_OVERLAY.hudDeathMessages.add(attacker, target, damageType, weapon);
   }

   private class DeathMessage {
      private float timer;
      private float prevTimer;
      private boolean finished;
      private int ticks;
      private final EntityLivingBase attacker;
      private final EntityLivingBase target;
      private final FTPlayerData.FTDamageType damageType;
      private final FiskTagWeapon weapon;

      public DeathMessage(EntityLivingBase attacker, EntityLivingBase target, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon) {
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
         Tessellator tessellator = Tessellator.field_78398_a;
         String s = this.target.func_70005_c_();
         int x = -HudElementDeathMessages.this.mc.field_71466_p.func_78256_a(s);
         float f = this.getTimer();
         int transparency = Math.round(255.0F * f) & 0xFF;
         if (transparency > 4) {
            HudElementDeathMessages.this.func_73731_b(HudElementDeathMessages.this.mc.field_71466_p, s, x, 0, this.getColor(this.target) | transparency << 24);
         }

         int gap = 7;
         if (this.weapon != null) {
            WeaponRenderer renderer = WeaponRenderer.get(this.weapon);
            TblModelBase model;
            if (renderer != null && (model = renderer.getModel()) != null) {
               AxisAlignedBB size = model.getBounds();
               float scale = 0.6F;
               float x1 = x + (float)(size.field_72339_c * scale - gap);
               float y1 = (float)(4.0 - size.field_72338_b * scale - (size.field_72337_e - size.field_72338_b) / 2.0 * scale);
               gap = (int)((size.field_72334_f - size.field_72339_c) * scale + gap * 2);
               scale *= 16.0F;
               GL11.glPushMatrix();
               GL11.glTranslatef(x1, y1, HudElementDeathMessages.this.field_73735_i);
               GL11.glScalef(scale, scale, scale);
               GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
               GL11.glDisable(2896);
               GL11.glDisable(2884);
               renderer.renderSilhouette(HudElementDeathMessages.this.mc.field_71439_g, this.weapon.create(), 10066329, f);
               GL11.glEnable(2884);
               GL11.glDisable(2896);
               GL11.glPopMatrix();
            }
         } else {
            gap = 12;
            float outlineThickness = 0.5F;
            float u0 = this.damageType.ordinal() / 3.0F;
            float u1 = u0 + 0.33333334F;
            float y = HudElementDeathMessages.this.mc.field_71466_p.field_78288_b / 2.0F;
            float w = gap / 2.0F;
            x -= gap;
            HudElementDeathMessages.this.mc.func_110434_K().func_110577_a(HudElementDeathMessages.TYPE_ICONS);
            tessellator.func_78382_b();
            tessellator.func_78384_a(7039851, Math.round(f * f * f * 255.0F));

            for (int i = -1; i <= 1; i++) {
               for (int j = -1; j <= 1; j++) {
                  tessellator.func_78373_b(i * outlineThickness, j * outlineThickness, 0.0);
                  tessellator.func_78374_a(x - w, y + w, HudElementDeathMessages.this.field_73735_i, u0, 1.0);
                  tessellator.func_78374_a(x + w, y + w, HudElementDeathMessages.this.field_73735_i, u1, 1.0);
                  tessellator.func_78374_a(x + w, y - w, HudElementDeathMessages.this.field_73735_i, u1, 0.0);
                  tessellator.func_78374_a(x - w, y - w, HudElementDeathMessages.this.field_73735_i, u0, 0.0);
                  tessellator.func_78373_b(0.0, 0.0, 0.0);
               }
            }

            tessellator.func_78384_a(0, Math.round(f * 255.0F));
            tessellator.func_78374_a(x - w, y + w, HudElementDeathMessages.this.field_73735_i, u0, 1.0);
            tessellator.func_78374_a(x + w, y + w, HudElementDeathMessages.this.field_73735_i, u1, 1.0);
            tessellator.func_78374_a(x + w, y - w, HudElementDeathMessages.this.field_73735_i, u1, 0.0);
            tessellator.func_78374_a(x - w, y - w, HudElementDeathMessages.this.field_73735_i, u0, 0.0);
            tessellator.func_78381_a();
         }

         x -= gap + HudElementDeathMessages.this.mc.field_71466_p.func_78256_a(s = this.attacker.func_70005_c_());
         if (transparency > 4) {
            HudElementDeathMessages.this.func_73731_b(HudElementDeathMessages.this.mc.field_71466_p, s, x, 0, this.getColor(this.attacker) | transparency << 24);
         }

         int y = -1;
         int h = 10;
         int pad = 6;
         int padY = 3;
         HudElementDeathMessages.this.field_73735_i = HudElementDeathMessages.this.field_73735_i - 100.0F;
         tessellator.func_78382_b();
         tessellator.func_78369_a(0.0F, 0.0F, 0.0F, 0.3F * f);
         tessellator.func_78377_a(pad, y + padY + h, HudElementDeathMessages.this.field_73735_i);
         tessellator.func_78377_a(pad, y - padY, HudElementDeathMessages.this.field_73735_i);
         tessellator.func_78377_a(x - pad, y - padY, HudElementDeathMessages.this.field_73735_i);
         tessellator.func_78377_a(x - pad, y + padY + h, HudElementDeathMessages.this.field_73735_i);
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         tessellator.func_78381_a();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
         HudElementDeathMessages.this.field_73735_i = HudElementDeathMessages.this.field_73735_i + 100.0F;
      }

      private int getColor(EntityLivingBase entity) {
         return ScoreTeam.optional(entity).map(FTTeam::getUIColor, 16777215);
      }
   }
}
