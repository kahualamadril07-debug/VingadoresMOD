package com.fiskmods.heroes.client.render.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrailLightning;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public enum EffectTrail implements Effect {
   INSTANCE;

   EffectTrail() {
   }

   @Override
   public void doRender(Effect.Entry e, EntityLivingBase anchor, boolean isClientPlayer, boolean isFirstPerson, float partialTicks) {
      try {
         if (anchor instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)anchor;
            JsonTrail trail = SpeedsterHelper.getJsonTrail(player);
            if (trail != null) {
               float scale = player.field_70131_O / 1.8F;
               Vec3 playerPos = Vectors.getPosition(player, partialTicks).func_72441_c(0.0, Vectors.getOffset(player) - 1.62F * scale, 0.0);
               GL11.glPushMatrix();
               GL11.glTranslatef(0.0F, (float)Vectors.getOffset(player) - (1.62F - (isFirstPerson ? 0.0F : 0.21F)) * scale, 0.0F);
               if (trail.lightning != null) {
                  LinkedList<EntitySpeedBlur> list = TrailHandler.getTrail(player);
                  JsonTrailLightning lightning = trail.lightning.get();
                  if (list.size() > 0) {
                     float space = player.field_70131_O / lightning.getDensity().intValue();
                     float differ = lightning.getDiffer() * scale;
                     float opacity = lightning.getOpacity();
                     Vec3 color = trail.lightning.getVecColor(player);
                     SHRenderHelper.setupRenderLightning();

                     for (int i = 0; i < lightning.getDensity(); i++) {
                        float yOffset = i * space;
                        if (!isFirstPerson) {
                           EntitySpeedBlur blur = list.getLast();
                           EntitySpeedBlur first = list.getFirst();
                           if (blur.lightningFactor != null && first.lightningFactor != null) {
                              Vec3 start = blur.func_70666_h(partialTicks)
                                 .func_72444_a(blur.getLightningPosVector(i))
                                 .func_72441_c(0.0, yOffset + first.getLightningOffsetY(i) * differ, 0.0);
                              Vec3 end = playerPos.func_72444_a(blur.getLightningPosVector(i))
                                 .func_72441_c(0.0, yOffset + blur.getLightningOffsetY(i) * differ, 0.0);
                              float alphaStart = 1.0F - (blur.progress + partialTicks) / blur.trail.fade.intValue();
                              float alphaEnd = 1.0F - (blur.progress - 1 + partialTicks) / blur.trail.fade.intValue();
                              SHRenderHooks.drawLightningLine(start, end, 5.0F, 1.0F, color, scale, alphaStart * opacity, alphaEnd * opacity);
                           }
                        }

                        for (int j = 0; j < list.size() - 1; j++) {
                           EntitySpeedBlur prev = list.get(j);
                           EntitySpeedBlur next = list.get(j + 1);
                           if (prev.lightningFactor != null && next.lightningFactor != null) {
                              Vec3 start = playerPos.func_72444_a(prev.getLightningPosVector(i))
                                 .func_72441_c(0.0, yOffset + prev.getLightningOffsetY(i) * differ, 0.0);
                              Vec3 end = playerPos.func_72444_a(next.getLightningPosVector(i))
                                 .func_72441_c(0.0, yOffset + next.getLightningOffsetY(i) * differ, 0.0);
                              float alphaStart = 1.0F - (prev.progress + partialTicks) / prev.trail.fade.intValue();
                              float alphaEnd = 1.0F - (next.progress + partialTicks) / next.trail.fade.intValue();
                              SHRenderHooks.drawLightningLine(start, end, 5.0F, 1.0F, color, scale, alphaStart * opacity, alphaEnd * opacity);
                           }
                        }
                     }

                     SHRenderHelper.finishRenderLightning();
                  }
               }

               if (!isFirstPerson) {
                  List<LightningData> list = TrailHandler.getLightningData(player);
                  if (list.size() > 0) {
                     float opacity = trail.flicker != null ? trail.flicker.get().getOpacity() : 1.0F;
                     SHRenderHelper.setupRenderLightning();

                     for (LightningData data : list) {
                        float progress = 1.0F - (data.progress + partialTicks) / 4.0F;
                        GL11.glPushMatrix();
                        GL11.glTranslated(data.pos.field_72450_a, data.pos.field_72448_b - 0.21F * scale, data.pos.field_72449_c);
                        SHRenderHooks.renderLightning(data.lightning, progress * opacity);
                        GL11.glPopMatrix();
                     }

                     SHRenderHelper.finishRenderLightning();
                  }
               }

               if (trail.particles != null) {
                  LinkedList<EntitySpeedBlur> list = TrailHandler.getTrail(player);
                  if (list.size() > 0) {
                     float space = player.field_70131_O / trail.particles.getDensity().intValue();
                     float differ = trail.particles.getDiffer() * scale;
                     float size = trail.particles.getScale() * scale * 2.0F;
                     Tessellator tessellator = Tessellator.field_78398_a;
                     MC.func_110434_K().func_110577_a(trail.particles.getTexture());
                     GL11.glEnable(32826);
                     GL11.glEnable(3042);
                     GL11.glAlphaFunc(516, 0.003921569F);

                     for (int i = 0; i < trail.particles.getDensity(); i++) {
                        float yOffset = i * space + player.field_70131_O / 2.0F;

                        for (EntitySpeedBlur entity : list) {
                           Vec3 v = playerPos.func_72444_a(entity.getParticlePosVector(i)).func_72441_c(0.0, yOffset + entity.particleFactor[i] * differ, 0.0);
                           float progress = 1.0F - (entity.progress + partialTicks) / Math.max(entity.trail.fade, trail.particles.getFade());
                           GL11.glPushMatrix();
                           GL11.glTranslated(v.field_72450_a, v.field_72448_b, v.field_72449_c);
                           GL11.glRotatef(180.0F - RenderManager.field_78727_a.field_78735_i, 0.0F, 1.0F, 0.0F);
                           GL11.glRotatef(-RenderManager.field_78727_a.field_78732_j, 1.0F, 0.0F, 0.0F);
                           GL11.glColor4f(1.0F, 1.0F, 1.0F, progress * trail.particles.getOpacity());
                           tessellator.func_78382_b();
                           tessellator.func_78375_b(0.0F, 1.0F, 0.0F);
                           tessellator.func_78374_a(-size, -size, 0.0, 0.0, 1.0);
                           tessellator.func_78374_a(size, -size, 0.0, 1.0, 1.0);
                           tessellator.func_78374_a(size, size, 0.0, 1.0, 0.0);
                           tessellator.func_78374_a(-size, size, 0.0, 0.0, 0.0);
                           tessellator.func_78381_a();
                           GL11.glPopMatrix();
                        }
                     }

                     GL11.glDisable(3042);
                     GL11.glDisable(32826);
                  }
               }

               GL11.glPopMatrix();
            }
         }
      } catch (Exception e1) {
         e1.printStackTrace();
      }
   }

   @Override
   public void onUpdate(Effect.Entry e, EntityLivingBase anchor) {
      if (anchor instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)anchor;
         if (TrailHandler.getTrail(player).isEmpty() && TrailHandler.getLightningData(player).isEmpty()) {
            e.markForDeletion();
         }
      } else {
         e.markForDeletion();
      }
   }
}
