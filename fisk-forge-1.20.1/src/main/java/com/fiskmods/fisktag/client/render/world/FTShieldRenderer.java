package com.fiskmods.fisktag.client.render.world;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.render.shader.ShieldShader;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.hero.modifier.FTModifiers;
import com.fiskmods.fisktag.common.interaction.InteractionPlaceShield;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import com.mojang.blaze3d.platform.GlStateManager;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.culling.Frustrum;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import com.fiskmods.heroes.common.compat.ForgeDirection;
import org.lwjgl.opengl.GL11;

public enum FTShieldRenderer {
   INSTANCE;

   private static final int[] ROT_MATRIX = new int[]{0, 0, 0, 2, 1, -1, 0};
   private final Minecraft mc = Minecraft.getMinecraft();
   private final ICamera camera = new Frustrum();

   FTShieldRenderer() {
   }

   @SubscribeEvent
   public void onRenderWorldLast(RenderWorldLastEvent event) {
      FiskTagMatch match = FiskTagSession.get(this.mc.theWorld).map(FiskTagSession::getMatch).orElse(null);
      if (match != null) {
         this.camera
            .setPosition(TileEntityRendererDispatcher.staticPlayerX, TileEntityRendererDispatcher.staticPlayerY, TileEntityRendererDispatcher.staticPlayerZ);
         this.mc.entityRenderer.enableLightmap(event.partialTicks);
         RenderHelper.enableStandardItemLighting();
         SHRenderHelper.setupRenderLightning();
         GL11.glTranslated(
            -TileEntityRendererDispatcher.staticPlayerX, -TileEntityRendererDispatcher.staticPlayerY, -TileEntityRendererDispatcher.staticPlayerZ
         );
         GL11.glDisable(2884);
         LivingEntity player = RenderManager.instance.livingPlayer;
         if (!match.shields.isEmpty()) {
            ShieldShader shader = SHResourceHandler.getShieldShader();
            if (shader != null) {
               shader.start();
               shader.setTime((this.mc.thePlayer.ticksExisted + event.partialTicks) / 20.0F);
            }

            for (ShieldBarrier shield : match.shields) {
               if (this.camera.isBoundingBoxInFrustum(shield.getRenderBounds())) {
                  float h = shield.getHeight() / 2.0F;
                  GL11.glPushMatrix();
                  GL11.glTranslatef((float)shield.pos.xCoord, (float)shield.pos.yCoord + h, (float)shield.pos.zCoord);
                  GL11.glRotatef(90 * ROT_MATRIX[shield.facing.ordinal()], 0.0F, 1.0F, 0.0F);
                  this.drawShield(shield, shield.getColor(this.mc.theWorld), shader, event.partialTicks);
                  GL11.glPopMatrix();
               }
            }

            if (shader != null) {
               shader.stop();
            }

            if (player != null && !this.mc.gameSettings.hideGUI) {
               GL11.glDisable(2929);
               GL11.glBlendFunc(770, 771);

               for (ShieldBarrier shield : match.shields) {
                  if (this.camera.isBoundingBoxInFrustum(shield.getRenderBounds())) {
                     double dist = shield.getDistanceSqToEntity(player);
                     double range = 64.0;
                     if (!(dist > range * range)) {
                        float h = shield.getHeight() / 2.0F;
                        GL11.glPushMatrix();
                        GL11.glTranslatef((float)shield.pos.xCoord, (float)shield.pos.yCoord + h * 2.5F, (float)shield.pos.zCoord);
                        this.renderHealth(shield, shield.getUIColor(this.mc.theWorld), event.partialTicks);
                        GL11.glPopMatrix();
                     }
                  }
               }

               GL11.glEnable(2929);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }

         if (player != null
            && player.getHeldItem() == null
            && player instanceof Player
            && FTPlayerData.getData((Player)player).shieldCooldown <= 0) {
            MovingObjectPosition mop = this.mc.objectMouseOver;
            Hero hero = HeroTracker.get(player);
            ModifierEntry e;
            if (hero != null && (e = hero.getEnabledModifier(player, FTModifiers.SHIELD)) != null) {
               if (mop == null || mop.typeOfHit != MovingObjectType.BLOCK || mop.sideHit != 1) {
                  float r = 3.0F;
                  Vec3 look = player.getLook(event.partialTicks);
                  Vec3 src = Vectors.getPosition(player, event.partialTicks)
                     .addVector(look.xCoord * 3.0, look.yCoord * 3.0 + Vectors.getOffset(player), look.zCoord * 3.0);
                  Vec3 dst = src.addVector(0.0, -e.get(PowerProperty.MAX_HEIGHT), 0.0);
                  mop = player.worldObj.rayTraceBlocks(src, dst, false, false, true);
               }

               if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK && mop.sideHit == 1) {
                  int color = ScoreTeam.optional(player).map(FTTeam::getGameColor, 16777215);
                  this.drawPreview(
                     player,
                     e,
                     color,
                     mop.hitVec.xCoord,
                     mop.hitVec.yCoord + 0.5,
                     mop.hitVec.zCoord,
                     event.partialTicks
                  );
               }
            }
         }

         GL11.glEnable(2884);
         SHRenderHelper.finishRenderLightning();
         RenderHelper.disableStandardItemLighting();
         this.mc.entityRenderer.disableLightmap(event.partialTicks);
      }
   }

   private void drawPreview(LivingEntity entity, ModifierEntry e, int color, double x, double y, double z, float partialTicks) {
      Tessellator tessellator = Tessellator.instance;
      ForgeDirection dir = InteractionPlaceShield.getFacing(entity);
      float w = e.get(PowerProperty.MAX_WIDTH) / 2.0F;
      float h = e.get(PowerProperty.MAX_HEIGHT);
      float t = entity.ticksExisted + partialTicks;
      int a = Math.round(80.0F + 20.0F * Mth.sin((float) Math.PI * t / 10.0F));
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 32772);
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(color, a);
      tessellator.addVertex(x - dir.offsetZ * w, y + h, z - dir.offsetX * w);
      tessellator.addVertex(x + dir.offsetZ * w, y + h, z + dir.offsetX * w);
      tessellator.addVertex(x + dir.offsetZ * w, y - 0.5, z + dir.offsetX * w);
      tessellator.addVertex(x - dir.offsetZ * w, y - 0.5, z - dir.offsetX * w);
      tessellator.draw();
   }

   private void renderHealth(ShieldBarrier shield, int color, float partialTicks) {
      Tessellator tessellator = Tessellator.instance;
      FontRenderer fontRenderer = RenderManager.instance.getFontRenderer();
      float scale = 0.0125F;
      float opacity = 0.3F;
      int h = 30;
      if (shield.healthDisplayTicks > 0) {
         float t = shield.healthDisplayTicks - partialTicks;
         t = FiskMath.animate(t, 60.0F, 0.0F, 10.0F, 4.0F);
         opacity += 0.7F * FiskMath.curve(t);
      }

      GL11.glNormal3f(0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(RenderManager.instance.playerViewX, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(-scale, -scale, scale);
      shield.getRenderer().render(0.0F, -h / 2, 0.0F, h, color, opacity);
   }

   private void drawShield(ShieldBarrier shield, int color, ShieldShader shader, float partialTicks) {
      Tessellator tessellator = Tessellator.instance;
      float w = shield.getWidth() / 2.0F;
      float h = shield.getHeight() / 2.0F;
      float t = SHRenderHelper.interpolate(shield.timer, shield.prevTimer);
      float opacity = 1.0F;
      if (shield.isDestroyed()) {
         opacity *= t;
      } else {
         double c4 = Math.PI * 2.0 / 3.0;
         opacity *= (float)(t == 0.0F ? 0.0 : (t == 1.0F ? 1.0 : Math.pow(2.0, -10.0F * t) * Math.sin((t * 10.0F - 0.75) * c4) + 1.0));
         opacity *= 0.4F + 0.6F * shield.getHealth() / shield.getMaxHealth();
         t = Math.min(t * 3.0F, 1.0F);
         w *= t * t * t;
      }

      if (shield.damageFlash > 0) {
         t = (shield.damageFlash - partialTicks) / 6.0F;
         opacity *= 1.0F - 0.2F * Mth.sin((float) Math.PI * t * 3.0F) - 0.2F * Mth.sin((float) Math.PI * t);
      }

      float bx = 0.3F;
      float by = 0.5F;
      float indent = 0.3F;
      float xbendLength = Mth.sqrt_float(bx * bx * w * w + indent * indent) / w;
      float ybendLength = Mth.sqrt_float(by * by * h * h + indent * indent) / h;
      float totU = 2.0F + xbendLength * 2.0F;
      float totV = 2.0F + ybendLength * 2.0F;
      float ux = xbendLength / totU;
      float uy = ybendLength / totV;
      bx++;
      by++;
      if (shader != null) {
         shader.setAR(w / h * totU / totV);
         shader.setSize(5.0F * h);
      }

      int a = Math.round(255.0F * opacity);
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_I(color, a);
      tessellator.addVertexWithUV(-w, h, 0.0, ux, 1.0F - uy);
      tessellator.addVertexWithUV(w, h, 0.0, 1.0F - ux, 1.0F - uy);
      tessellator.addVertexWithUV(w, -h, 0.0, 1.0F - ux, uy);
      tessellator.addVertexWithUV(-w, -h, 0.0, ux, uy);
      tessellator.addVertexWithUV(-w * bx, h, indent, 0.0, 1.0F - uy);
      tessellator.addVertexWithUV(-w, h, 0.0, ux, 1.0F - uy);
      tessellator.addVertexWithUV(-w, -h, 0.0, ux, uy);
      tessellator.addVertexWithUV(-w * bx, -h, indent, 0.0, uy);
      tessellator.addVertexWithUV(w * bx, h, indent, 1.0, 1.0F - uy);
      tessellator.addVertexWithUV(w, h, 0.0, 1.0F - ux, 1.0F - uy);
      tessellator.addVertexWithUV(w, -h, 0.0, 1.0F - ux, uy);
      tessellator.addVertexWithUV(w * bx, -h, indent, 1.0, uy);
      tessellator.addVertexWithUV(-w, h, 0.0, ux, 1.0F - uy);
      tessellator.addVertexWithUV(w, h, 0.0, 1.0F - ux, 1.0F - uy);
      tessellator.addVertexWithUV(w, h * by, indent, 1.0F - ux, 1.0);
      tessellator.addVertexWithUV(-w, h * by, indent, ux, 1.0);
      tessellator.addVertexWithUV(-w, -h, 0.0, ux, uy);
      tessellator.addVertexWithUV(w, -h, 0.0, 1.0F - ux, uy);
      tessellator.addVertexWithUV(w, -h * by, indent, 1.0F - ux, 0.0);
      tessellator.addVertexWithUV(-w, -h * by, indent, ux, 0.0);
      tessellator.draw();
      tessellator.startDrawing(4);
      tessellator.setColorRGBA_I(color, a);
      tessellator.addVertexWithUV(-w, h, 0.0, ux, 1.0F - uy);
      tessellator.addVertexWithUV(-w * bx, h, indent, 0.0, 1.0F - uy);
      tessellator.addVertexWithUV(-w, h * by, indent, ux, 1.0);
      tessellator.addVertexWithUV(w, h, 0.0, 1.0F - ux, 1.0F - uy);
      tessellator.addVertexWithUV(w * bx, h, indent, 1.0, 1.0F - uy);
      tessellator.addVertexWithUV(w, h * by, indent, 1.0F - ux, 1.0);
      tessellator.addVertexWithUV(-w, -h, 0.0, ux, uy);
      tessellator.addVertexWithUV(-w * bx, -h, indent, 0.0, uy);
      tessellator.addVertexWithUV(-w, -h * by, indent, ux, 0.0);
      tessellator.addVertexWithUV(w, -h, 0.0, 1.0F - ux, uy);
      tessellator.addVertexWithUV(w * bx, -h, indent, 1.0, uy);
      tessellator.addVertexWithUV(w, -h * by, indent, 1.0F - ux, 0.0);
      tessellator.draw();
   }
}
