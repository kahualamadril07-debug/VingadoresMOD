package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.EliminationMap;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.compat.AngelicaCompat;
import com.fiskmods.heroes.util.FiskMath;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.AbstractClientPlayer;
import com.mojang.blaze3d.platform.GlStateManager;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

public enum EliminationTagRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.getMinecraft();

   EliminationTagRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (Minecraft.isGuiEnabled()) {
         FiskTagMatch match = FiskTagSession.get(this.mc.theWorld).map(FiskTagSession::getMatch).orElse(null);
         if (match != null && match.getGamemode() == Gamemode.RESURGENCE) {
            Optional<FiskTagConfig> config = FTMapData.get(this.mc.theWorld).config();
            List<EliminationTagRenderer.PlayerEntry> list = EliminationTagRenderer.PlayerEntry.list(this.mc.theWorld, match);
            if (!list.isEmpty()) {
               int maxRed = list.stream().filter(t -> ScoreTeam.RED.isMember(t.entity)).mapToInt(t -> t.eliminations.size()).max().orElse(0);
               int maxBlue = list.stream().filter(t -> ScoreTeam.BLUE.isMember(t.entity)).mapToInt(t -> t.eliminations.size()).max().orElse(0);
               double d0 = FiskMath.lerp(this.mc.renderViewEntity.prevPosX, this.mc.renderViewEntity.posX, event.partialTicks);
               double d1 = FiskMath.lerp(this.mc.renderViewEntity.prevPosY, this.mc.renderViewEntity.posY, event.partialTicks);
               double d2 = FiskMath.lerp(this.mc.renderViewEntity.prevPosZ, this.mc.renderViewEntity.posZ, event.partialTicks);
               float zLevel = -0.1F;
               GL11.glPushMatrix();
               GL11.glEnable(3042);
               GL11.glDisable(2896);
               GL11.glBlendFunc(770, 771);
               GL11.glAlphaFunc(516, 0.003921569F);
               GL11.glTranslated(
                  -TileEntityRendererDispatcher.staticPlayerX, -TileEntityRendererDispatcher.staticPlayerY, -TileEntityRendererDispatcher.staticPlayerZ
               );
               GL11.glShadeModel(7425);

               for (EliminationTagRenderer.PlayerEntry e : list) {
                  ScoreTeam team;
                  if (e.entity != this.mc.renderViewEntity
                     && !e.entity.isInvisibleToPlayer(this.mc.thePlayer)
                     && e.entity.isInRangeToRender3d(d0, d1, d2)
                     && (team = ScoreTeam.get(e.entity)) != null) {
                     Tessellator tessellator = Tessellator.instance;
                     double x = FiskMath.lerp(e.entity.prevPosX, e.entity.posX, event.partialTicks);
                     double y = FiskMath.lerp(e.entity.prevPosY, e.entity.posY, event.partialTicks) + e.entity.height + 0.3F;
                     double z = FiskMath.lerp(e.entity.prevPosZ, e.entity.posZ, event.partialTicks);
                     float dist = this.getDistance(x, y, z, this.mc.renderViewEntity, event.partialTicks);
                     float fov = FiskMath.lerp(
                        SHReflection.fovModifierHandPrevField.get(this.mc.entityRenderer),
                        SHReflection.fovModifierHandField.get(this.mc.entityRenderer),
                        event.partialTicks
                     );
                     float scale = Mth.sqrt_float(dist * 32.0F) / 500.0F * (1.0F + (fov - 1.0F) / 2.0F);
                     int color = config.map(team::fromConfig).map(FTTeam::getGameColor).orElse(-1);
                     boolean mvp = e.eliminations.size() == (ScoreTeam.get(e.entity) == ScoreTeam.RED ? maxRed : maxBlue);
                     boolean highlight = mvp && team.getMembers2(this.mc.theWorld).count() > 1L;
                     float head = 4.0F;
                     float w = 10 * e.eliminations.size() / 2.0F + 0.5F;
                     float h = head + 1.0F;
                     int a0 = 80;
                     int a1 = 140;
                     int i = 0;
                     y += scale * (head + 2.0F);
                     if (e.entity.isOnSameTeam(this.mc.thePlayer)) {
                        y += 0.3F;
                     }

                     GL11.glPushMatrix();
                     GL11.glTranslated(x, y, z);
                     GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
                     GL11.glScalef(-scale, -scale, scale);
                     if (mvp) {
                        String s = I18n.format("fisktag.ingame.gamemode.resurgence.mvp", new Object[0]);
                        int j = this.mc.fontRendererObj.getStringWidth(s);
                        this.mc.fontRendererObj.drawStringWithShadow(s, -j / 2, -4 - (int)head - this.mc.fontRendererObj.FONT_HEIGHT, -1);
                        if (highlight) {
                           GL11.glDisable(2929);
                           this.mc.fontRendererObj.drawStringWithShadow(s, -j / 2, -4 - (int)head - this.mc.fontRendererObj.FONT_HEIGHT, -2130706433);
                        }
                     }

                     GL11.glDisable(3553);
                     tessellator.startDrawingQuads();
                     if (AngelicaCompat.isLoaded()) {
                        tessellator.setColorRGBA_I(0, 96);
                        tessellator.addVertex(-w, h, 0.2F);
                        tessellator.addVertex(w, h, 0.2F);
                        tessellator.addVertex(w, -h, 0.2F);
                        tessellator.addVertex(-w, -h, 0.2F);
                        w += 6.0F;
                        h = 6.0F;
                        tessellator.setColorRGBA_I(color, 80);
                        tessellator.addVertex(-w, h, 0.1F);
                        tessellator.addVertex(w, h, 0.1F);
                        tessellator.addVertex(w, -h, 0.1F);
                        tessellator.addVertex(-w, -h, 0.1F);
                     } else {
                        tessellator.setColorRGBA_I(0, 96);
                        tessellator.addVertex(-w, h, 0.2F);
                        tessellator.addVertex(w, h, 0.2F);
                        tessellator.addVertex(w, -h, 0.2F);
                        tessellator.addVertex(-w, -h, 0.2F);
                        w += 20.0F;
                        h = 6.0F;
                        tessellator.setColorRGBA_I(color, 0);
                        tessellator.addVertex(-w, h, 0.1F);
                        tessellator.setColorRGBA_I(color, 80);
                        tessellator.addVertex(0.0, h, 0.1F);
                        tessellator.addVertex(0.0, -h, 0.1F);
                        tessellator.setColorRGBA_I(color, 0);
                        tessellator.addVertex(-w, -h, 0.1F);
                        tessellator.setColorRGBA_I(color, 80);
                        tessellator.addVertex(0.0, h, 0.1F);
                        tessellator.setColorRGBA_I(color, 0);
                        tessellator.addVertex(w, h, 0.1F);
                        tessellator.addVertex(w, -h, 0.1F);
                        tessellator.setColorRGBA_I(color, 80);
                        tessellator.addVertex(0.0, -h, 0.1F);
                     }

                     tessellator.draw();
                     GL11.glEnable(3553);

                     for (EliminationMap.Elimination elim : e.eliminations) {
                        GL11.glPushMatrix();
                        GL11.glTranslatef(10.0F * (i - (e.eliminations.size() - 1) / 2.0F), 0.0F, 0.0F);
                        GL11.glDisable(2929);
                        Player player = elim.get(this.mc.theWorld);
                        if (player instanceof AbstractClientPlayer) {
                           float texW = 0.015625F;
                           float texH = 0.03125F;
                           this.mc.getTextureManager().bindTexture(((AbstractClientPlayer)player).getLocationSkin());
                           head = 4.0F;
                           if (highlight) {
                              tessellator.startDrawingQuads();
                              tessellator.setColorRGBA_I(13421772, 140);
                              tessellator.addVertexWithUV(-head, head, 0.0, 8.0F * texW, 16.0F * texH);
                              tessellator.addVertexWithUV(head, head, 0.0, 16.0F * texW, 16.0F * texH);
                              tessellator.addVertexWithUV(head, -head, 0.0, 16.0F * texW, 8.0F * texH);
                              tessellator.addVertexWithUV(-head, -head, 0.0, 8.0F * texW, 8.0F * texH);
                              head *= 1.125F;
                              tessellator.addVertexWithUV(-head, head, -0.1F, 40.0F * texW, 16.0F * texH);
                              tessellator.addVertexWithUV(head, head, -0.1F, 48.0F * texW, 16.0F * texH);
                              tessellator.addVertexWithUV(head, -head, -0.1F, 48.0F * texW, 8.0F * texH);
                              tessellator.addVertexWithUV(-head, -head, -0.1F, 40.0F * texW, 8.0F * texH);
                              tessellator.draw();
                           }

                           GL11.glEnable(2929);
                           head = 4.0F;
                           tessellator.startDrawingQuads();
                           tessellator.setColorRGBA_I(-1, 200);
                           tessellator.addVertexWithUV(-head, head, 0.0, 8.0F * texW, 16.0F * texH);
                           tessellator.addVertexWithUV(head, head, 0.0, 16.0F * texW, 16.0F * texH);
                           tessellator.addVertexWithUV(head, -head, 0.0, 16.0F * texW, 8.0F * texH);
                           tessellator.addVertexWithUV(-head, -head, 0.0, 8.0F * texW, 8.0F * texH);
                           head *= 1.125F;
                           tessellator.addVertexWithUV(-head, head, -0.1F, 40.0F * texW, 16.0F * texH);
                           tessellator.addVertexWithUV(head, head, -0.1F, 48.0F * texW, 16.0F * texH);
                           tessellator.addVertexWithUV(head, -head, -0.1F, 48.0F * texW, 8.0F * texH);
                           tessellator.addVertexWithUV(-head, -head, -0.1F, 40.0F * texW, 8.0F * texH);
                           tessellator.draw();
                        }

                        GL11.glPopMatrix();
                        i++;
                     }

                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                     GL11.glPopMatrix();
                  }
               }

               GL11.glShadeModel(7424);
               GL11.glAlphaFunc(516, 0.1F);
               GL11.glBlendFunc(770, 771);
               GL11.glEnable(3553);
               GL11.glEnable(2929);
               GL11.glEnable(2896);
               GL11.glDisable(3042);
               GL11.glPopMatrix();
               RenderHelper.disableStandardItemLighting();
               this.mc.entityRenderer.disableLightmap(event.partialTicks);
            }
         }
      }
   }

   private float getDistance(double x, double y, double z, Entity entity2, float partialTicks) {
      float dx = (float)(x - FiskMath.lerp(entity2.prevPosX, entity2.posX, partialTicks));
      float dy = (float)(y - FiskMath.lerp(entity2.prevPosY, entity2.posY, partialTicks) - entity2.getEyeHeight());
      float dz = (float)(z - FiskMath.lerp(entity2.prevPosZ, entity2.posZ, partialTicks));
      return Mth.sqrt_float(dx * dx + dy * dy + dz * dz);
   }

   private static class PlayerEntry {
      private final LivingEntity entity;
      private final Collection<EliminationMap.Elimination> eliminations;

      public PlayerEntry(LivingEntity entity, Collection<EliminationMap.Elimination> eliminations) {
         this.entity = entity;
         this.eliminations = eliminations;
      }

      public static List<EliminationTagRenderer.PlayerEntry> list(Level world, FiskTagMatch match) {
         return world.loadedEntityList
            .stream()
            .filter(t -> t instanceof LivingEntity)
            .map(t -> new EliminationTagRenderer.PlayerEntry((LivingEntity)t, match.getEliminations().get(t)))
            .filter(t -> t.eliminations.size() > 0)
            .collect(Collectors.toList());
      }
   }
}
