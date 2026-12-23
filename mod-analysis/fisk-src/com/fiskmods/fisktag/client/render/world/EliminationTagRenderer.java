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
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

public enum EliminationTagRenderer {
   INSTANCE;

   private final Minecraft mc = Minecraft.func_71410_x();

   EliminationTagRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      if (Minecraft.func_71382_s()) {
         FiskTagMatch match = FiskTagSession.get(this.mc.field_71441_e).map(FiskTagSession::getMatch).orElse(null);
         if (match != null && match.getGamemode() == Gamemode.RESURGENCE) {
            Optional<FiskTagConfig> config = FTMapData.get(this.mc.field_71441_e).config();
            List<EliminationTagRenderer.PlayerEntry> list = EliminationTagRenderer.PlayerEntry.list(this.mc.field_71441_e, match);
            if (!list.isEmpty()) {
               int maxRed = list.stream().filter(t -> ScoreTeam.RED.isMember(t.entity)).mapToInt(t -> t.eliminations.size()).max().orElse(0);
               int maxBlue = list.stream().filter(t -> ScoreTeam.BLUE.isMember(t.entity)).mapToInt(t -> t.eliminations.size()).max().orElse(0);
               double d0 = FiskMath.lerp(this.mc.field_71451_h.field_70169_q, this.mc.field_71451_h.field_70165_t, event.partialTicks);
               double d1 = FiskMath.lerp(this.mc.field_71451_h.field_70167_r, this.mc.field_71451_h.field_70163_u, event.partialTicks);
               double d2 = FiskMath.lerp(this.mc.field_71451_h.field_70166_s, this.mc.field_71451_h.field_70161_v, event.partialTicks);
               float zLevel = -0.1F;
               GL11.glPushMatrix();
               GL11.glEnable(3042);
               GL11.glDisable(2896);
               GL11.glBlendFunc(770, 771);
               GL11.glAlphaFunc(516, 0.003921569F);
               GL11.glTranslated(
                  -TileEntityRendererDispatcher.field_147554_b, -TileEntityRendererDispatcher.field_147555_c, -TileEntityRendererDispatcher.field_147552_d
               );
               GL11.glShadeModel(7425);

               for (EliminationTagRenderer.PlayerEntry e : list) {
                  ScoreTeam team;
                  if (e.entity != this.mc.field_71451_h
                     && !e.entity.func_98034_c(this.mc.field_71439_g)
                     && e.entity.func_145770_h(d0, d1, d2)
                     && (team = ScoreTeam.get(e.entity)) != null) {
                     Tessellator tessellator = Tessellator.field_78398_a;
                     double x = FiskMath.lerp(e.entity.field_70169_q, e.entity.field_70165_t, event.partialTicks);
                     double y = FiskMath.lerp(e.entity.field_70167_r, e.entity.field_70163_u, event.partialTicks) + e.entity.field_70131_O + 0.3F;
                     double z = FiskMath.lerp(e.entity.field_70166_s, e.entity.field_70161_v, event.partialTicks);
                     float dist = this.getDistance(x, y, z, this.mc.field_71451_h, event.partialTicks);
                     float fov = FiskMath.lerp(
                        SHReflection.fovModifierHandPrevField.get(this.mc.field_71460_t),
                        SHReflection.fovModifierHandField.get(this.mc.field_71460_t),
                        event.partialTicks
                     );
                     float scale = MathHelper.func_76129_c(dist * 32.0F) / 500.0F * (1.0F + (fov - 1.0F) / 2.0F);
                     int color = config.map(team::fromConfig).map(FTTeam::getGameColor).orElse(-1);
                     boolean mvp = e.eliminations.size() == (ScoreTeam.get(e.entity) == ScoreTeam.RED ? maxRed : maxBlue);
                     boolean highlight = mvp && team.getMembers2(this.mc.field_71441_e).count() > 1L;
                     float head = 4.0F;
                     float w = 10 * e.eliminations.size() / 2.0F + 0.5F;
                     float h = head + 1.0F;
                     int a0 = 80;
                     int a1 = 140;
                     int i = 0;
                     y += scale * (head + 2.0F);
                     if (e.entity.func_142014_c(this.mc.field_71439_g)) {
                        y += 0.3F;
                     }

                     GL11.glPushMatrix();
                     GL11.glTranslated(x, y, z);
                     GL11.glNormal3f(0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(-RenderManager.field_78727_a.field_78735_i, 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(RenderManager.field_78727_a.field_78732_j, 1.0F, 0.0F, 0.0F);
                     GL11.glScalef(-scale, -scale, scale);
                     if (mvp) {
                        String s = I18n.func_135052_a("fisktag.ingame.gamemode.resurgence.mvp", new Object[0]);
                        int j = this.mc.field_71466_p.func_78256_a(s);
                        this.mc.field_71466_p.func_78261_a(s, -j / 2, -4 - (int)head - this.mc.field_71466_p.field_78288_b, -1);
                        if (highlight) {
                           GL11.glDisable(2929);
                           this.mc.field_71466_p.func_78261_a(s, -j / 2, -4 - (int)head - this.mc.field_71466_p.field_78288_b, -2130706433);
                        }
                     }

                     GL11.glDisable(3553);
                     tessellator.func_78382_b();
                     if (AngelicaCompat.isLoaded()) {
                        tessellator.func_78384_a(0, 96);
                        tessellator.func_78377_a(-w, h, 0.2F);
                        tessellator.func_78377_a(w, h, 0.2F);
                        tessellator.func_78377_a(w, -h, 0.2F);
                        tessellator.func_78377_a(-w, -h, 0.2F);
                        w += 6.0F;
                        h = 6.0F;
                        tessellator.func_78384_a(color, 80);
                        tessellator.func_78377_a(-w, h, 0.1F);
                        tessellator.func_78377_a(w, h, 0.1F);
                        tessellator.func_78377_a(w, -h, 0.1F);
                        tessellator.func_78377_a(-w, -h, 0.1F);
                     } else {
                        tessellator.func_78384_a(0, 96);
                        tessellator.func_78377_a(-w, h, 0.2F);
                        tessellator.func_78377_a(w, h, 0.2F);
                        tessellator.func_78377_a(w, -h, 0.2F);
                        tessellator.func_78377_a(-w, -h, 0.2F);
                        w += 20.0F;
                        h = 6.0F;
                        tessellator.func_78384_a(color, 0);
                        tessellator.func_78377_a(-w, h, 0.1F);
                        tessellator.func_78384_a(color, 80);
                        tessellator.func_78377_a(0.0, h, 0.1F);
                        tessellator.func_78377_a(0.0, -h, 0.1F);
                        tessellator.func_78384_a(color, 0);
                        tessellator.func_78377_a(-w, -h, 0.1F);
                        tessellator.func_78384_a(color, 80);
                        tessellator.func_78377_a(0.0, h, 0.1F);
                        tessellator.func_78384_a(color, 0);
                        tessellator.func_78377_a(w, h, 0.1F);
                        tessellator.func_78377_a(w, -h, 0.1F);
                        tessellator.func_78384_a(color, 80);
                        tessellator.func_78377_a(0.0, -h, 0.1F);
                     }

                     tessellator.func_78381_a();
                     GL11.glEnable(3553);

                     for (EliminationMap.Elimination elim : e.eliminations) {
                        GL11.glPushMatrix();
                        GL11.glTranslatef(10.0F * (i - (e.eliminations.size() - 1) / 2.0F), 0.0F, 0.0F);
                        GL11.glDisable(2929);
                        EntityPlayer player = elim.get(this.mc.field_71441_e);
                        if (player instanceof AbstractClientPlayer) {
                           float texW = 0.015625F;
                           float texH = 0.03125F;
                           this.mc.func_110434_K().func_110577_a(((AbstractClientPlayer)player).func_110306_p());
                           head = 4.0F;
                           if (highlight) {
                              tessellator.func_78382_b();
                              tessellator.func_78384_a(13421772, 140);
                              tessellator.func_78374_a(-head, head, 0.0, 8.0F * texW, 16.0F * texH);
                              tessellator.func_78374_a(head, head, 0.0, 16.0F * texW, 16.0F * texH);
                              tessellator.func_78374_a(head, -head, 0.0, 16.0F * texW, 8.0F * texH);
                              tessellator.func_78374_a(-head, -head, 0.0, 8.0F * texW, 8.0F * texH);
                              head *= 1.125F;
                              tessellator.func_78374_a(-head, head, -0.1F, 40.0F * texW, 16.0F * texH);
                              tessellator.func_78374_a(head, head, -0.1F, 48.0F * texW, 16.0F * texH);
                              tessellator.func_78374_a(head, -head, -0.1F, 48.0F * texW, 8.0F * texH);
                              tessellator.func_78374_a(-head, -head, -0.1F, 40.0F * texW, 8.0F * texH);
                              tessellator.func_78381_a();
                           }

                           GL11.glEnable(2929);
                           head = 4.0F;
                           tessellator.func_78382_b();
                           tessellator.func_78384_a(-1, 200);
                           tessellator.func_78374_a(-head, head, 0.0, 8.0F * texW, 16.0F * texH);
                           tessellator.func_78374_a(head, head, 0.0, 16.0F * texW, 16.0F * texH);
                           tessellator.func_78374_a(head, -head, 0.0, 16.0F * texW, 8.0F * texH);
                           tessellator.func_78374_a(-head, -head, 0.0, 8.0F * texW, 8.0F * texH);
                           head *= 1.125F;
                           tessellator.func_78374_a(-head, head, -0.1F, 40.0F * texW, 16.0F * texH);
                           tessellator.func_78374_a(head, head, -0.1F, 48.0F * texW, 16.0F * texH);
                           tessellator.func_78374_a(head, -head, -0.1F, 48.0F * texW, 8.0F * texH);
                           tessellator.func_78374_a(-head, -head, -0.1F, 40.0F * texW, 8.0F * texH);
                           tessellator.func_78381_a();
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
               RenderHelper.func_74518_a();
               this.mc.field_71460_t.func_78483_a(event.partialTicks);
            }
         }
      }
   }

   private float getDistance(double x, double y, double z, Entity entity2, float partialTicks) {
      float dx = (float)(x - FiskMath.lerp(entity2.field_70169_q, entity2.field_70165_t, partialTicks));
      float dy = (float)(y - FiskMath.lerp(entity2.field_70167_r, entity2.field_70163_u, partialTicks) - entity2.func_70047_e());
      float dz = (float)(z - FiskMath.lerp(entity2.field_70166_s, entity2.field_70161_v, partialTicks));
      return MathHelper.func_76129_c(dx * dx + dy * dy + dz * dz);
   }

   private static class PlayerEntry {
      private final EntityLivingBase entity;
      private final Collection<EliminationMap.Elimination> eliminations;

      public PlayerEntry(EntityLivingBase entity, Collection<EliminationMap.Elimination> eliminations) {
         this.entity = entity;
         this.eliminations = eliminations;
      }

      public static List<EliminationTagRenderer.PlayerEntry> list(World world, FiskTagMatch match) {
         return world.field_72996_f
            .stream()
            .filter(t -> t instanceof EntityLivingBase)
            .map(t -> new EliminationTagRenderer.PlayerEntry((EntityLivingBase)t, match.getEliminations().get(t)))
            .filter(t -> t.eliminations.size() > 0)
            .collect(Collectors.toList());
      }
   }
}
