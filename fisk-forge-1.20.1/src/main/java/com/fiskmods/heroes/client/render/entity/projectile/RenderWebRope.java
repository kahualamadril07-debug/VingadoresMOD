package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.CameraHandler;
import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.TexturePair;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.client.render.hero.property.RenderPropWebs;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import javax.vecmath.Point3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.EntityPlayerSP;
import net.minecraft.client.model.HumanoidModel;
import com.mojang.blaze3d.platform.GlStateManager;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.common.compat.ForgeDirection;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderWebRope extends Render {
   public static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/models/web.png");
   public static final ResourceLocation TEXTURE_ROPE = new ResourceLocation("fiskheroes", "textures/models/web_rope.png");

   public RenderWebRope() {
   }

   public void render(EntityWebRope entity, double x, double y, double z, float f, float partialTicks) {
      float alpha = entity.isDetached() ? 1.0F - (entity.ticksDetached + partialTicks) / 60.0F : 1.0F;
      float yawOffset = 0.0F;
      SHRenderHelper.setupRenderHero(false);
      TexturePair baseTexture = TexturePair.of(TEXTURE);
      if (entity.getShooter() instanceof LivingEntity) {
         LivingEntity shooter = (LivingEntity)entity.getShooter();
         Entity target = entity.getAttachment();
         HeroIteration iter = HeroTracker.iter(shooter);
         TexturePair ropeTexture = TexturePair.of(TEXTURE_ROPE);
         if (iter != null) {
            HeroRenderer renderer = HeroRenderer.get(iter, shooter);
            RenderPropWebs prop = renderer.getProp(RenderPropWebs.class, shooter);
            if (prop != null) {
               baseTexture = TexturePair.from(renderer, shooter, prop.textureRopeBase).orElse(baseTexture);
               ropeTexture = TexturePair.from(renderer, shooter, prop.textureRope).orElse(ropeTexture);
            }
         }

         if (target != null) {
            boolean isFirstPerson = this.renderManager.options.thirdPersonView == 0 && target == Minecraft.getMinecraft().thePlayer;
            Tessellator tessellator = Tessellator.instance;
            Vec3 src = Vectors.getPosition(entity, partialTicks).addVector(0.0, entity.height / 2.0F, 0.0);
            double targetPosX = SHRenderHelper.interpolate(target.posX, target.prevPosX);
            double targetPosY = SHRenderHelper.interpolate(target.posY, target.prevPosY);
            double targetPosZ = SHRenderHelper.interpolate(target.posZ, target.prevPosZ);
            if (entity.hookedEntity != null) {
               Vec3 pos = Vectors.getPosition(entity.hookedEntity, partialTicks);
               double dx = targetPosX - pos.xCoord;
               double dz = targetPosZ - pos.zCoord;
               Vec3 var46 = Vec3.createVectorHelper(0.0, 0.0, -(entity.hookedEntity.width + entity.width) / 3.0F);
               var46.rotateAroundY(yawOffset = -((float)(Math.atan2(dz, dx) + (Math.PI / 2))));
               src = Vectors.add(var46, pos);
               src.yCoord = src.yCoord + entity.hookedEntity.height / 2.0F;
               if (entity.hookedEntity instanceof Player) {
                  src.yCoord = src.yCoord + (Vectors.getOffset((Player)entity.hookedEntity) - Vars.SCALE.get(entity.hookedEntity) * 1.62F);
               }
            }

            if (target == shooter) {
               if (isFirstPerson) {
                  EntityPlayerSP player = (EntityPlayerSP)shooter;
                  float f9 = shooter.getSwingProgress(partialTicks);
                  float f10 = Mth.sin(Mth.sqrt_float(f9) * (float) Math.PI);
                  float pitch = SHRenderHelper.interpolate(target.rotationPitch, target.prevRotationPitch);
                  float yaw = SHRenderHelper.interpolate(target.rotationYaw, target.prevRotationYaw);
                  pitch -= (pitch - SHRenderHelper.interpolate(player.renderArmPitch, player.prevRenderArmPitch)) * 0.1F;
                  yaw -= (yaw - SHRenderHelper.interpolate(player.renderArmYaw, player.prevRenderArmYaw)) * 0.1F;
                  Matrix m = new Matrix();
                  Point3f p = new Point3f(-0.3F, -0.15F, 0.4F);
                  m.rotate(-yaw + Math.toDegrees(f10 * 0.5F), 0.0, 1.0, 0.0);
                  m.rotate(pitch, 1.0, 0.0, 0.0);
                  CameraHandler.orient(m, partialTicks);
                  m.transform(p);
                  targetPosX += p.x;
                  targetPosY += p.y + player.eyeHeight - player.getDefaultEyeHeight();
                  targetPosZ += p.z;
               } else {
                  ModelBiped biped = isFirstPerson ? null : ModelHelper.getModel(target);
                  Matrix m = new Matrix();
                  BodyPart part = BodyPart.RIGHT_ARM;
                  Point3f p = new Point3f(-0.5F, -8.0F, 2.0F);
                  if (entity.animation == Animation.SWING_LEFT) {
                     part = BodyPart.LEFT_ARM;
                     p.x *= -1.0F;
                  }

                  p = new Point3f(p.x, -p.y, -p.z);
                  m.scale(-1.0, 1.0, -1.0);
                  Vec3 motion = SHClientUtils.getMotion(shooter);
                  float timer = SHClientUtils.getWebSwingTimer(shooter);
                  float scale = Vars.SCALE.interpolate(shooter);
                  targetPosY += SHClientUtils.getDefaultEyeHeight(shooter, scale) - 0.21F * scale;
                  if (timer > 0.0F) {
                     double dx = src.xCoord - targetPosX;
                     double dy = src.yCoord - targetPosY;
                     double dz = src.zCoord - targetPosZ;
                     ModelHelper.rotateWebSwing(shooter, motion, m, dx, dy, dz, timer, partialTicks);
                  }

                  ModelHelper.applyRotations(shooter, motion, m, partialTicks);
                  m.translate(0.0, 1.41F * scale, 0.0);
                  m.scale(-1.0, -1.0, 1.0);
                  scale /= 16.0F;
                  if (biped != null && part != null) {
                     m = Mocap.capture(part.getPart(biped), m, scale);
                  }

                  p.scale(scale);
                  m.transform(p);
                  Vec3 v = Vec3.createVectorHelper(p.x, p.y, p.z);
                  if (shooter.isSneaking() && !FiskHeroes.proxy.isClientPlayer(shooter)) {
                     v.yCoord -= 2.0F * scale;
                  }

                  float yaw = SHRenderHelper.interpolate(shooter.renderYawOffset, shooter.prevRenderYawOffset);
                  v.rotateAroundY(-((float)Math.toRadians(yaw)));
                  targetPosX += v.xCoord;
                  targetPosY += v.yCoord - 1.41F * scale * 16.0F;
                  targetPosZ += v.zCoord;
               }
            } else {
               targetPosY = SHRenderHelper.interpolate(target.posY, target.prevPosY) + target.height / 2.0F;
            }

            if (entity.isDetached()) {
               if (entity.ticksDetached <= 1) {
                  entity.endX = entity.prevEndX = targetPosX;
                  entity.endY = entity.prevEndY = targetPosY;
                  entity.endZ = entity.prevEndZ = targetPosZ;
               }

               targetPosX = SHRenderHelper.interpolate(entity.endX, entity.prevEndX);
               targetPosY = SHRenderHelper.interpolate(entity.endY, entity.prevEndY);
               targetPosZ = SHRenderHelper.interpolate(entity.endZ, entity.prevEndZ);
            }

            x = src.xCoord - RenderManager.renderPosX;
            y = src.yCoord - RenderManager.renderPosY;
            z = src.zCoord - RenderManager.renderPosZ;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)(x - src.xCoord), (float)(y - src.yCoord), (float)(z - src.zCoord));
            renderRope(entity, ropeTexture, src, Vec3.createVectorHelper(targetPosX, targetPosY, targetPosZ), alpha);
            GL11.glPopMatrix();
         }
      }

      if (entity.inGround || entity.hookedEntity != null) {
         GL11.glPushMatrix();
         GL11.glTranslatef((float)x, (float)y, (float)z);
         ForgeDirection dir = ForgeDirection.getOrientation(entity.blockSide);
         if (entity.hookedEntity != null) {
            GL11.glRotatef((float)Math.toDegrees(yawOffset) + 180.0F, 0.0F, 1.0F, 0.0F);
         } else if (dir.offsetY != 0) {
            GL11.glRotatef(-90 * dir.offsetY, 1.0F, 0.0F, 0.0F);
         } else {
            GL11.glRotatef(90 * new int[]{0, 0, 2, 0, 3, 1}[dir.ordinal()], 0.0F, 1.0F, 0.0F);
         }

         Tessellator tessellator = Tessellator.instance;
         float grapple = SHRenderHelper.interpolate(entity.grappleTimer, entity.prevGrappleTimer);
         float in = FiskMath.lerp(6.0F, entity.hookedEntity != null ? -5.0F : -2.0F, grapple) * 0.0625F;
         float w = FiskMath.lerp(0.125F, 0.25F, grapple);
         if (FiskHeroes.proxy.isClientPlayer(entity.hookedEntity) && this.renderManager.options.thirdPersonView == 0) {
            GL11.glDisable(2884);
         }

         RenderHelper.enableStandardItemLighting();
         TextureUtil.func_152777_a(false, false, 1.0F);
         GL11.glEnable(2896);
         GL11.glEnable(32826);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
         baseTexture.render(() -> renderBase(entity, tessellator, dir, w, in));
         GL11.glDisable(32826);
         TextureUtil.func_147945_b();
         GL11.glPopMatrix();
         RenderHelper.enableStandardItemLighting();
      }

      SHRenderHelper.finishRenderHero(false);
   }

   public static void renderBase(EntityWebRope entity, Tessellator tessellator, ForgeDirection dir, float w, float in) {
      tessellator.startDrawingQuads();
      if (entity.hookedEntity != null) {
         tessellator.setNormal(0.0F, 1.0F, 0.0F);
      } else {
         tessellator.setNormal(dir.offsetX, dir.offsetY, dir.offsetZ);
      }

      tessellator.addVertexWithUV(-w, 0.0, in, 0.0, 0.5);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.addVertexWithUV(0.0, w, in, 0.5, 0.0);
      tessellator.addVertexWithUV(-w, w, in, 0.0, 0.0);
      tessellator.addVertexWithUV(w, 0.0, in, 1.0, 0.5);
      tessellator.addVertexWithUV(w, w, in, 1.0, 0.0);
      tessellator.addVertexWithUV(0.0, w, in, 0.5, 0.0);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.addVertexWithUV(-w, 0.0, in, 0.0, 0.5);
      tessellator.addVertexWithUV(-w, -w, in, 0.0, 1.0);
      tessellator.addVertexWithUV(0.0, -w, in, 0.5, 1.0);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.addVertexWithUV(0.0, -w, in, 0.5, 1.0);
      tessellator.addVertexWithUV(w, -w, in, 1.0, 1.0);
      tessellator.addVertexWithUV(w, 0.0, in, 1.0, 0.5);
      tessellator.addVertexWithUV(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.draw();
   }

   public static void renderRope(EntityWebRope entity, TexturePair texture, Vec3 src, Vec3 dst, float alpha) {
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      Tessellator tessellator = Tessellator.instance;
      float tension = 1.0F - SHRenderHelper.interpolate(entity.tension, entity.prevTension);
      int segments = tension <= 0.001 ? 1 : 24;
      Vec3 mid;
      if (src.yCoord > dst.yCoord) {
         mid = Vec3.createVectorHelper(src.xCoord, FiskMath.lerp(src.yCoord, dst.yCoord, tension * 2.0F), src.zCoord);
      } else {
         mid = Vec3.createVectorHelper(dst.xCoord, FiskMath.lerp(dst.yCoord, src.yCoord, tension * 2.0F), dst.zCoord);
      }

      if (RenderManager.debugBoundingBox) {
         GL11.glDisable(3553);
         tessellator.startDrawing(3);
         tessellator.setColorOpaque_I(16711680);
         tessellator.addVertex(src.xCoord, src.yCoord, src.zCoord);
         tessellator.addVertex(mid.xCoord, mid.yCoord, mid.zCoord);
         tessellator.addVertex(dst.xCoord, dst.yCoord, dst.zCoord);
         tessellator.draw();
         tessellator.startDrawing(3);
         tessellator.setColorOpaque_I(16776960);
         tessellator.addVertex(src.xCoord, src.yCoord, src.zCoord);
         tessellator.addVertex(dst.xCoord, dst.yCoord, dst.zCoord);
         tessellator.draw();
         GL11.glEnable(3553);
      }

      texture.render(() -> renderRope(tessellator, src, mid, dst, segments, alpha));
      GL11.glEnable(2884);
      GL11.glEnable(2896);
   }

   public static void renderRope(Tessellator tessellator, Vec3 src, Vec3 mid, Vec3 dst, int segments, float alpha) {
      double s = 0.5;
      double w = s / 32.0;
      double o = w - w / 2.0;
      float minV = 0.0F;

      for (int i = 0; i < segments; i++) {
         float f1 = (float)i / segments;
         float f2 = (float)(i + 1) / segments;
         Vec3 v0 = Vectors.bez(dst, mid, src, f1);
         Vec3 v1 = Vectors.bez(dst, mid, src, f2);
         double d = v0.distanceTo(v1);
         float maxV = (float)(minV + d * 2.0 / s);
         GL11.glPushMatrix();
         GL11.glTranslatef((float)v0.xCoord, (float)v0.yCoord, (float)v0.zCoord);
         SHRenderHelper.faceVec(v0, v1);
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_F(1.0F, 1.0F, 1.0F, alpha);
         tessellator.addVertexWithUV(-w, o, 0.0, 0.0, minV);
         tessellator.addVertexWithUV(-w, o, d, 0.0, maxV);
         tessellator.addVertexWithUV(w, o, d, 0.25, maxV);
         tessellator.addVertexWithUV(w, o, 0.0, 0.25, minV);
         tessellator.addVertexWithUV(w, -o, d, 0.5, maxV);
         tessellator.addVertexWithUV(-w, -o, d, 0.75, maxV);
         tessellator.addVertexWithUV(-w, -o, 0.0, 0.75, minV);
         tessellator.addVertexWithUV(w, -o, 0.0, 0.5, minV);
         tessellator.addVertexWithUV(o, w, d, 0.25, maxV);
         tessellator.addVertexWithUV(o, -w, d, 0.5, maxV);
         tessellator.addVertexWithUV(o, -w, 0.0, 0.5, minV);
         tessellator.addVertexWithUV(o, w, 0.0, 0.25, minV);
         tessellator.addVertexWithUV(-o, -w, 0.0, 0.75, minV);
         tessellator.addVertexWithUV(-o, -w, d, 0.75, maxV);
         tessellator.addVertexWithUV(-o, w, d, 1.0, maxV);
         tessellator.addVertexWithUV(-o, w, 0.0, 1.0, minV);
         tessellator.addVertexWithUV(o, -o, 0.0, 0.0625, 0.0);
         tessellator.addVertexWithUV(-o, -o, 0.0, 0.0625, 0.0);
         tessellator.addVertexWithUV(-o, o, 0.0, 0.0625, 0.0);
         tessellator.addVertexWithUV(o, o, 0.0, 0.0625, 0.0);
         tessellator.addVertexWithUV(-o, o, d, 0.0625, 0.0);
         tessellator.addVertexWithUV(-o, -o, d, 0.0625, 0.0);
         tessellator.addVertexWithUV(o, -o, d, 0.0625, 0.0);
         tessellator.addVertexWithUV(o, o, d, 0.0625, 0.0);
         tessellator.draw();
         GL11.glPopMatrix();
         minV = maxV;
      }
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntityWebRope)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }
}
