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
import net.minecraftforge.fml.eventhandler.SubscribeEvent;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.RenderHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.client.compat.TileEntityRendererDispatcher;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import com.fiskmods.heroes.client.compat.GL11;

public enum BountyTagRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getMinecraft();

   BountyTagRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (Minecraft.isGuiEnabled()) {
         FiskTagMatch match = FiskTagSession.get(this.mc.theWorld).map(FiskTagSession::getMatch).orElse(null);
         if (match != null && match.getGamemode() == Gamemode.BOUNTYHUNT) {
            Entity target = FTPlayerData.getData(this.mc.thePlayer).getBountyEntity();
            if (target != null && target.isEntityAlive() && target != this.mc.renderViewEntity && !target.isInvisibleToPlayer(this.mc.thePlayer)) {
               double d0 = FiskMath.lerp(this.mc.renderViewEntity.prevPosX, this.mc.renderViewEntity.posX, event.partialTicks);
               double d1 = FiskMath.lerp(this.mc.renderViewEntity.prevPosY, this.mc.renderViewEntity.posY, event.partialTicks);
               double d2 = FiskMath.lerp(this.mc.renderViewEntity.prevPosZ, this.mc.renderViewEntity.posZ, event.partialTicks);
               ScoreTeam team;
               if (target.isInRangeToRender3d(d0, d1, d2) && target instanceof LivingEntity && (team = ScoreTeam.get((LivingEntity)target)) != null) {
                  double x = FiskMath.lerp(target.prevPosX, target.posX, event.partialTicks);
                  double y = FiskMath.lerp(target.prevPosY, target.posY, event.partialTicks) + target.height + 0.3F;
                  double z = FiskMath.lerp(target.prevPosZ, target.posZ, event.partialTicks);
                  float dist = this.getDistance(x, y, z, this.mc.renderViewEntity, event.partialTicks);
                  float fov = FiskMath.lerp(
                     SHReflection.fovModifierHandPrevField.get(this.mc.entityRenderer),
                     SHReflection.fovModifierHandField.get(this.mc.entityRenderer),
                     event.partialTicks
                  );
                  float scale = Mth.sqrt_float(dist * 32.0F) / 500.0F * (1.0F + (fov - 1.0F) / 2.0F);
                  Optional<FiskTagConfig> config = FTMapData.get(this.mc.theWorld).config();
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
                     x - TileEntityRendererDispatcher.staticPlayerX,
                     y - TileEntityRendererDispatcher.staticPlayerY,
                     z - TileEntityRendererDispatcher.staticPlayerZ
                  );
                  GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
                  GL11.glRotatef(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
                  GL11.glScalef(-scale, -scale, scale);
                  GL11.glTranslatef(-(size - 4.0F + this.mc.fontRendererObj.getStringWidth(text)) / 2.0F, 0.0F, 0.0F);
                  this.mc.getTextureManager().bindTexture(HudElementDeathMessages.TYPE_ICONS);
                  GL11.glPushMatrix();
                  GL11.glTranslatef(size / 12.0F, size / 12.0F, 0.0F);
                  this.drawIcon(size, scale, color, 180);
                  GL11.glEnable(2929);
                  this.drawIcon(size, scale, color, 255);
                  GL11.glPopMatrix();
                  GL11.glTranslatef(4.0F + size, -this.mc.fontRendererObj.FONT_HEIGHT / 2 + 0.5F, 0.0F);
                  GL11.glDisable(2929);
                  this.mc.fontRendererObj.drawString(text, 0, 0, -2130706433);
                  GL11.glEnable(2929);
                  this.mc.fontRendererObj.drawString(text, 0, 0, -1);
                  GL11.glShadeModel(7424);
                  GL11.glAlphaFunc(516, 0.1F);
                  GL11.glBlendFunc(770, 771);
                  GL11.glEnable(3553);
                  GL11.glEnable(2896);
                  GL11.glDisable(3042);
                  GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                  GL11.glPopMatrix();
                  RenderHelper.disableStandardItemLighting();
                  this.mc.entityRenderer.disableLightmap(event.partialTicks);
               }
            }
         }
      }
   }

   private void drawIcon(float size, float scale, int color, int alpha) {
      Tessellator tessellator = Tessellator.instance;
      float outlineThickness = Math.min(20.0F * scale, size / 10.0F);
      float u0 = 0.6666667F;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(0, alpha);

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            tessellator.setTranslation(i * outlineThickness, j * outlineThickness, 0.0);
            tessellator.addVertexWithUV(-size, size, 0.0, 0.6666667F, 1.0);
            tessellator.addVertexWithUV(size, size, 0.0, 1.0, 1.0);
            tessellator.addVertexWithUV(size, -size, 0.0, 1.0, 0.0);
            tessellator.addVertexWithUV(-size, -size, 0.0, 0.6666667F, 0.0);
            tessellator.setTranslation(0.0, 0.0, 0.0);
         }
      }

      float zLevel = -0.1F;
      tessellator.setColorRGBA_I(color, alpha);
      tessellator.addVertexWithUV(-size, size, -0.1F, 0.6666667F, 1.0);
      tessellator.addVertexWithUV(size, size, -0.1F, 1.0, 1.0);
      tessellator.addVertexWithUV(size, -size, -0.1F, 1.0, 0.0);
      tessellator.addVertexWithUV(-size, -size, -0.1F, 0.6666667F, 0.0);
      tessellator.draw();
   }

   private float getDistance(double x, double y, double z, Entity entity2, float partialTicks) {
      float dx = (float)(x - FiskMath.lerp(entity2.prevPosX, entity2.posX, partialTicks));
      float dy = (float)(y - FiskMath.lerp(entity2.prevPosY, entity2.posY, partialTicks) - entity2.getEyeHeight());
      float dz = (float)(z - FiskMath.lerp(entity2.prevPosZ, entity2.posZ, partialTicks));
      return Mth.sqrt_float(dx * dx + dy * dy + dz * dz);
   }
}
