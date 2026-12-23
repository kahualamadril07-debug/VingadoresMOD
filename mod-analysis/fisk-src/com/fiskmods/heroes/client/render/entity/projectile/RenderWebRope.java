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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import javax.vecmath.Point3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;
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
      if (entity.getShooter() instanceof EntityLivingBase) {
         EntityLivingBase shooter = (EntityLivingBase)entity.getShooter();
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
            boolean isFirstPerson = this.field_76990_c.field_78733_k.field_74320_O == 0 && target == Minecraft.func_71410_x().field_71439_g;
            Tessellator tessellator = Tessellator.field_78398_a;
            Vec3 src = Vectors.getPosition(entity, partialTicks).func_72441_c(0.0, entity.field_70131_O / 2.0F, 0.0);
            double targetPosX = SHRenderHelper.interpolate(target.field_70165_t, target.field_70169_q);
            double targetPosY = SHRenderHelper.interpolate(target.field_70163_u, target.field_70167_r);
            double targetPosZ = SHRenderHelper.interpolate(target.field_70161_v, target.field_70166_s);
            if (entity.hookedEntity != null) {
               Vec3 pos = Vectors.getPosition(entity.hookedEntity, partialTicks);
               double dx = targetPosX - pos.field_72450_a;
               double dz = targetPosZ - pos.field_72449_c;
               Vec3 var46 = Vec3.func_72443_a(0.0, 0.0, -(entity.hookedEntity.field_70130_N + entity.field_70130_N) / 3.0F);
               var46.func_72442_b(yawOffset = -((float)(Math.atan2(dz, dx) + (Math.PI / 2))));
               src = Vectors.add(var46, pos);
               src.field_72448_b = src.field_72448_b + entity.hookedEntity.field_70131_O / 2.0F;
               if (entity.hookedEntity instanceof EntityPlayer) {
                  src.field_72448_b = src.field_72448_b + (Vectors.getOffset((EntityPlayer)entity.hookedEntity) - Vars.SCALE.get(entity.hookedEntity) * 1.62F);
               }
            }

            if (target == shooter) {
               if (isFirstPerson) {
                  EntityPlayerSP player = (EntityPlayerSP)shooter;
                  float f9 = shooter.func_70678_g(partialTicks);
                  float f10 = MathHelper.func_76126_a(MathHelper.func_76129_c(f9) * (float) Math.PI);
                  float pitch = SHRenderHelper.interpolate(target.field_70125_A, target.field_70127_C);
                  float yaw = SHRenderHelper.interpolate(target.field_70177_z, target.field_70126_B);
                  pitch -= (pitch - SHRenderHelper.interpolate(player.field_71155_g, player.field_71164_i)) * 0.1F;
                  yaw -= (yaw - SHRenderHelper.interpolate(player.field_71154_f, player.field_71163_h)) * 0.1F;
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
                     double dx = src.field_72450_a - targetPosX;
                     double dy = src.field_72448_b - targetPosY;
                     double dz = src.field_72449_c - targetPosZ;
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
                  Vec3 v = Vec3.func_72443_a(p.x, p.y, p.z);
                  if (shooter.func_70093_af() && !FiskHeroes.proxy.isClientPlayer(shooter)) {
                     v.field_72448_b -= 2.0F * scale;
                  }

                  float yaw = SHRenderHelper.interpolate(shooter.field_70761_aq, shooter.field_70760_ar);
                  v.func_72442_b(-((float)Math.toRadians(yaw)));
                  targetPosX += v.field_72450_a;
                  targetPosY += v.field_72448_b - 1.41F * scale * 16.0F;
                  targetPosZ += v.field_72449_c;
               }
            } else {
               targetPosY = SHRenderHelper.interpolate(target.field_70163_u, target.field_70167_r) + target.field_70131_O / 2.0F;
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

            x = src.field_72450_a - RenderManager.field_78725_b;
            y = src.field_72448_b - RenderManager.field_78726_c;
            z = src.field_72449_c - RenderManager.field_78723_d;
            GL11.glPushMatrix();
            GL11.glTranslatef((float)(x - src.field_72450_a), (float)(y - src.field_72448_b), (float)(z - src.field_72449_c));
            renderRope(entity, ropeTexture, src, Vec3.func_72443_a(targetPosX, targetPosY, targetPosZ), alpha);
            GL11.glPopMatrix();
         }
      }

      if (entity.field_70254_i || entity.hookedEntity != null) {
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

         Tessellator tessellator = Tessellator.field_78398_a;
         float grapple = SHRenderHelper.interpolate(entity.grappleTimer, entity.prevGrappleTimer);
         float in = FiskMath.lerp(6.0F, entity.hookedEntity != null ? -5.0F : -2.0F, grapple) * 0.0625F;
         float w = FiskMath.lerp(0.125F, 0.25F, grapple);
         if (FiskHeroes.proxy.isClientPlayer(entity.hookedEntity) && this.field_76990_c.field_78733_k.field_74320_O == 0) {
            GL11.glDisable(2884);
         }

         RenderHelper.func_74519_b();
         TextureUtil.func_152777_a(false, false, 1.0F);
         GL11.glEnable(2896);
         GL11.glEnable(32826);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
         baseTexture.render(() -> renderBase(entity, tessellator, dir, w, in));
         GL11.glDisable(32826);
         TextureUtil.func_147945_b();
         GL11.glPopMatrix();
         RenderHelper.func_74519_b();
      }

      SHRenderHelper.finishRenderHero(false);
   }

   public static void renderBase(EntityWebRope entity, Tessellator tessellator, ForgeDirection dir, float w, float in) {
      tessellator.func_78382_b();
      if (entity.hookedEntity != null) {
         tessellator.func_78375_b(0.0F, 1.0F, 0.0F);
      } else {
         tessellator.func_78375_b(dir.offsetX, dir.offsetY, dir.offsetZ);
      }

      tessellator.func_78374_a(-w, 0.0, in, 0.0, 0.5);
      tessellator.func_78374_a(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.func_78374_a(0.0, w, in, 0.5, 0.0);
      tessellator.func_78374_a(-w, w, in, 0.0, 0.0);
      tessellator.func_78374_a(w, 0.0, in, 1.0, 0.5);
      tessellator.func_78374_a(w, w, in, 1.0, 0.0);
      tessellator.func_78374_a(0.0, w, in, 0.5, 0.0);
      tessellator.func_78374_a(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.func_78374_a(-w, 0.0, in, 0.0, 0.5);
      tessellator.func_78374_a(-w, -w, in, 0.0, 1.0);
      tessellator.func_78374_a(0.0, -w, in, 0.5, 1.0);
      tessellator.func_78374_a(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.func_78374_a(0.0, -w, in, 0.5, 1.0);
      tessellator.func_78374_a(w, -w, in, 1.0, 1.0);
      tessellator.func_78374_a(w, 0.0, in, 1.0, 0.5);
      tessellator.func_78374_a(0.0, 0.0, 0.0, 0.5, 0.5);
      tessellator.func_78381_a();
   }

   public static void renderRope(EntityWebRope entity, TexturePair texture, Vec3 src, Vec3 dst, float alpha) {
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      Tessellator tessellator = Tessellator.field_78398_a;
      float tension = 1.0F - SHRenderHelper.interpolate(entity.tension, entity.prevTension);
      int segments = tension <= 0.001 ? 1 : 24;
      Vec3 mid;
      if (src.field_72448_b > dst.field_72448_b) {
         mid = Vec3.func_72443_a(src.field_72450_a, FiskMath.lerp(src.field_72448_b, dst.field_72448_b, tension * 2.0F), src.field_72449_c);
      } else {
         mid = Vec3.func_72443_a(dst.field_72450_a, FiskMath.lerp(dst.field_72448_b, src.field_72448_b, tension * 2.0F), dst.field_72449_c);
      }

      if (RenderManager.field_85095_o) {
         GL11.glDisable(3553);
         tessellator.func_78371_b(3);
         tessellator.func_78378_d(16711680);
         tessellator.func_78377_a(src.field_72450_a, src.field_72448_b, src.field_72449_c);
         tessellator.func_78377_a(mid.field_72450_a, mid.field_72448_b, mid.field_72449_c);
         tessellator.func_78377_a(dst.field_72450_a, dst.field_72448_b, dst.field_72449_c);
         tessellator.func_78381_a();
         tessellator.func_78371_b(3);
         tessellator.func_78378_d(16776960);
         tessellator.func_78377_a(src.field_72450_a, src.field_72448_b, src.field_72449_c);
         tessellator.func_78377_a(dst.field_72450_a, dst.field_72448_b, dst.field_72449_c);
         tessellator.func_78381_a();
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
         double d = v0.func_72438_d(v1);
         float maxV = (float)(minV + d * 2.0 / s);
         GL11.glPushMatrix();
         GL11.glTranslatef((float)v0.field_72450_a, (float)v0.field_72448_b, (float)v0.field_72449_c);
         SHRenderHelper.faceVec(v0, v1);
         tessellator.func_78382_b();
         tessellator.func_78369_a(1.0F, 1.0F, 1.0F, alpha);
         tessellator.func_78374_a(-w, o, 0.0, 0.0, minV);
         tessellator.func_78374_a(-w, o, d, 0.0, maxV);
         tessellator.func_78374_a(w, o, d, 0.25, maxV);
         tessellator.func_78374_a(w, o, 0.0, 0.25, minV);
         tessellator.func_78374_a(w, -o, d, 0.5, maxV);
         tessellator.func_78374_a(-w, -o, d, 0.75, maxV);
         tessellator.func_78374_a(-w, -o, 0.0, 0.75, minV);
         tessellator.func_78374_a(w, -o, 0.0, 0.5, minV);
         tessellator.func_78374_a(o, w, d, 0.25, maxV);
         tessellator.func_78374_a(o, -w, d, 0.5, maxV);
         tessellator.func_78374_a(o, -w, 0.0, 0.5, minV);
         tessellator.func_78374_a(o, w, 0.0, 0.25, minV);
         tessellator.func_78374_a(-o, -w, 0.0, 0.75, minV);
         tessellator.func_78374_a(-o, -w, d, 0.75, maxV);
         tessellator.func_78374_a(-o, w, d, 1.0, maxV);
         tessellator.func_78374_a(-o, w, 0.0, 1.0, minV);
         tessellator.func_78374_a(o, -o, 0.0, 0.0625, 0.0);
         tessellator.func_78374_a(-o, -o, 0.0, 0.0625, 0.0);
         tessellator.func_78374_a(-o, o, 0.0, 0.0625, 0.0);
         tessellator.func_78374_a(o, o, 0.0, 0.0625, 0.0);
         tessellator.func_78374_a(-o, o, d, 0.0625, 0.0);
         tessellator.func_78374_a(-o, -o, d, 0.0625, 0.0);
         tessellator.func_78374_a(o, -o, d, 0.0625, 0.0);
         tessellator.func_78374_a(o, o, d, 0.0625, 0.0);
         tessellator.func_78381_a();
         GL11.glPopMatrix();
         minV = maxV;
      }
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.render((EntityWebRope)entity, x, y, z, f, partialTicks);
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }
}
