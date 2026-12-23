package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.gui.HudElementDeathMessages;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.util.FiskMath;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

public enum BountyTagRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.func_71410_x();

   BountyTagRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (Minecraft.func_71382_s()) {
         FiskTagMatch match = FiskTagSession.get(this.mc.field_71441_e).map(FiskTagSession::getMatch).orElse(null);
         if (match != null && match.getGamemode() == Gamemode.BOUNTYHUNT) {
            Entity target = FTPlayerData.getData(this.mc.field_71439_g).getBountyEntity();
            if (target != null && target.func_70089_S() && target != this.mc.field_71451_h && !target.func_98034_c(this.mc.field_71439_g)) {
               double d0 = FiskMath.lerp(this.mc.field_71451_h.field_70169_q, this.mc.field_71451_h.field_70165_t, event.partialTicks);
               double d1 = FiskMath.lerp(this.mc.field_71451_h.field_70167_r, this.mc.field_71451_h.field_70163_u, event.partialTicks);
               double d2 = FiskMath.lerp(this.mc.field_71451_h.field_70166_s, this.mc.field_71451_h.field_70161_v, event.partialTicks);
               ScoreTeam team;
               if (target.func_145770_h(d0, d1, d2) && target instanceof EntityLivingBase && (team = ScoreTeam.get((EntityLivingBase)target)) != null) {
                  double x = FiskMath.lerp(target.field_70169_q, target.field_70165_t, event.partialTicks);
                  double y = FiskMath.lerp(target.field_70167_r, target.field_70163_u, event.partialTicks) + target.field_70131_O + 0.3F;
                  double z = FiskMath.lerp(target.field_70166_s, target.field_70161_v, event.partialTicks);
                  float dist = this.getDistance(x, y, z, this.mc.field_71451_h, event.partialTicks);
                  float fov = FiskMath.lerp(
                     SHReflection.fovModifierHandPrevField.get(this.mc.field_71460_t),
                     SHReflection.fovModifierHandField.get(this.mc.field_71460_t),
                     event.partialTicks
                  );
                  float scale = MathHelper.func_76129_c(dist * 32.0F) / 500.0F * (1.0F + (fov - 1.0F) / 2.0F);
                  Optional<FiskTagConfig> config = FTMapData.get(this.mc.field_71441_e).config();
                  String text = String.format(Locale.ROOT, "%.1f m", dist);
                  int color = config.map(team::fromConfig).map(FTTeam::getUIColor).orElse(-1);
                  float size = 8.0F;
                  y += scale * (size + 4.0F);
                  GL11.glPushMatrix();
                  GL11.glEnable(3042);
                  GL11.glDisable(2896);
                  GL11.glDisable(2929);
                  GL11.glBlendFunc(770, 771);
                  GL11.glAlphaFunc(516, 0.003921569F);
                  GL11.glShadeModel(7425);
                  GL11.glTranslated(
                     x - TileEntityRendererDispatcher.field_147554_b,
                     y - TileEntityRendererDispatcher.field_147555_c,
                     z - TileEntityRendererDispatcher.field_147552_d
                  );
                  GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(-RenderManager.field_78727_a.field_78735_i, 0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(RenderManager.field_78727_a.field_78732_j, 1.0F, 0.0F, 0.0F);
                  GL11.glScalef(-scale, -scale, scale);
                  GL11.glTranslatef(-(size - 4.0F + this.mc.field_71466_p.func_78256_a(text)) / 2.0F, 0.0F, 0.0F);
                  this.mc.func_110434_K().func_110577_a(HudElementDeathMessages.TYPE_ICONS);
                  GL11.glPushMatrix();
                  GL11.glTranslatef(size / 12.0F, size / 12.0F, 0.0F);
                  this.drawIcon(size, scale, color, 180);
                  GL11.glEnable(2929);
                  this.drawIcon(size, scale, color, 255);
                  GL11.glPopMatrix();
                  GL11.glTranslatef(4.0F + size, -this.mc.field_71466_p.field_78288_b / 2 + 0.5F, 0.0F);
                  GL11.glDisable(2929);
                  this.mc.field_71466_p.func_78276_b(text, 0, 0, -2130706433);
                  GL11.glEnable(2929);
                  this.mc.field_71466_p.func_78276_b(text, 0, 0, -1);
                  GL11.glShadeModel(7424);
                  GL11.glAlphaFunc(516, 0.1F);
                  GL11.glBlendFunc(770, 771);
                  GL11.glEnable(3553);
                  GL11.glEnable(2896);
                  GL11.glDisable(3042);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                  GL11.glPopMatrix();
                  RenderHelper.func_74518_a();
                  this.mc.field_71460_t.func_78483_a(event.partialTicks);
               }
            }
         }
      }
   }

   private void drawIcon(float size, float scale, int color, int alpha) {
      Tessellator tessellator = Tessellator.field_78398_a;
      float outlineThickness = Math.min(20.0F * scale, size / 10.0F);
      float u0 = 0.6666667F;
      tessellator.func_78382_b();
      tessellator.func_78384_a(0, alpha);

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            tessellator.func_78373_b(i * outlineThickness, j * outlineThickness, 0.0);
            tessellator.func_78374_a(-size, size, 0.0, 0.6666667F, 1.0);
            tessellator.func_78374_a(size, size, 0.0, 1.0, 1.0);
            tessellator.func_78374_a(size, -size, 0.0, 1.0, 0.0);
            tessellator.func_78374_a(-size, -size, 0.0, 0.6666667F, 0.0);
            tessellator.func_78373_b(0.0, 0.0, 0.0);
         }
      }

      float zLevel = -0.1F;
      tessellator.func_78384_a(color, alpha);
      tessellator.func_78374_a(-size, size, -0.1F, 0.6666667F, 1.0);
      tessellator.func_78374_a(size, size, -0.1F, 1.0, 1.0);
      tessellator.func_78374_a(size, -size, -0.1F, 1.0, 0.0);
      tessellator.func_78374_a(-size, -size, -0.1F, 0.6666667F, 0.0);
      tessellator.func_78381_a();
   }

   private float getDistance(double x, double y, double z, Entity entity2, float partialTicks) {
      float dx = (float)(x - FiskMath.lerp(entity2.field_70169_q, entity2.field_70165_t, partialTicks));
      float dy = (float)(y - FiskMath.lerp(entity2.field_70167_r, entity2.field_70163_u, partialTicks) - entity2.func_70047_e());
      float dz = (float)(z - FiskMath.lerp(entity2.field_70166_s, entity2.field_70161_v, partialTicks));
      return MathHelper.func_76129_c(dx * dx + dy * dy + dz * dz);
   }
}
