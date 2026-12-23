package com.fiskmods.heroes.client.render.entity.projectile;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.CameraHandler;
import com.fiskmods.heroes.client.model.ModelHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.render.Mocap;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderPropSpellcasting;
import com.fiskmods.heroes.common.Matrix;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntitySpellWhip;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import java.util.Random;
import java.util.function.DoubleUnaryOperator;
import javax.vecmath.Point3f;
import net.minecraft.client.EntityPlayerSP;
import net.minecraft.client.model.HumanoidModel;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderSpellWhip extends Render {
   public RenderSpellWhip() {
   }

   public void doRender(EntitySpellWhip entity, double x, double y, double z, float entityYaw, float partialTicks) {
      LivingEntity caster = entity.casterEntity;
      if (caster != null) {
         HeroIteration iter = HeroTracker.iter(caster);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(caster);
         boolean isFirstPerson = isClientPlayer && this.renderManager.options.thirdPersonView == 0;
         float time = entity.ticksExisted + partialTicks;
         Entity target = entity.getTarget();
         int hex = HeroRenderProp.getHex(HeroTracker.iter(caster), caster, RenderPropSpellcasting.class, t -> t.colorWhip, 16730112);
         double srcX = SHRenderHelper.interpolate(caster.posX, caster.lastTickPosX);
         double srcY = SHRenderHelper.interpolate(caster.posY, caster.lastTickPosY) + Vectors.getOffset(caster);
         double srcZ = SHRenderHelper.interpolate(caster.posZ, caster.lastTickPosZ);
         double dstX;
         double dstY;
         double dstZ;
         if (target != null) {
            dstX = SHRenderHelper.interpolate(target.posX, target.prevPosX);
            dstY = SHRenderHelper.interpolate(target.posY, target.prevPosY) + target.height / 2.0F;
            dstZ = SHRenderHelper.interpolate(target.posZ, target.prevPosZ);
            if (target instanceof Player) {
               dstY += Vectors.getOffset((Player)target) - Vars.SCALE.get(target) * 1.62F;
            }
         } else {
            dstX = SHRenderHelper.interpolate(entity.posX, entity.prevPosX);
            dstY = SHRenderHelper.interpolate(entity.posY, entity.prevPosY);
            dstZ = SHRenderHelper.interpolate(entity.posZ, entity.prevPosZ);
         }

         float yawOffset = 0.0F;
         Tessellator tessellator = Tessellator.instance;
         ModelBiped biped = null;
         Matrix m = null;
         Vec3 v;
         if (isFirstPerson) {
            EntityPlayerSP player = (EntityPlayerSP)caster;
            float swingProgress = caster.getSwingProgress(partialTicks);
            float f = Mth.sin(Mth.sqrt_float(swingProgress) * (float) Math.PI);
            float pitch = SHRenderHelper.interpolate(caster.rotationPitch, caster.prevRotationPitch);
            float yaw = SHRenderHelper.interpolate(caster.rotationYaw, caster.prevRotationYaw);
            pitch -= (pitch - SHRenderHelper.interpolate(player.renderArmPitch, player.prevRenderArmPitch)) * 0.1F;
            yaw -= (yaw - SHRenderHelper.interpolate(player.renderArmYaw, player.prevRenderArmYaw)) * 0.1F;
            Point3f p = new Point3f(-0.3F, -0.15F, 0.4F);
            m = new Matrix();
            m.rotate(-yaw + Math.toDegrees(f * 0.5F), 0.0, 1.0, 0.0);
            m.rotate(pitch, 1.0, 0.0, 0.0);
            CameraHandler.orient(m, partialTicks);
            m.transform(p);
            v = Vectors.fromPoint(p);
         } else {
            LivingEntity owner = SHHelper.filterDuplicate(caster);
            biped = ModelHelper.getModel(owner);
            yawOffset = SHRenderHelper.interpolate(caster.renderYawOffset, caster.prevRenderYawOffset);
            Mocap.setup(caster, m = new Matrix(), Vars.SCALE.interpolate(caster), srcX, srcY -= 0.21F * caster.height / 1.8F, srcZ, partialTicks);
            Point3f offset = new Point3f(-0.5F, 8.0F, -2.0F);
            v = Mocap.orient(
               caster,
               biped,
               BodyPart.RIGHT_ARM,
               offset,
               m,
               yawOffset,
               (isFirstPerson ? 1.0F : Vars.SCALE.interpolate(caster)) / 16.0F,
               owner == caster ? isClientPlayer : FiskHeroes.proxy.isClientPlayer(owner)
            );
         }

         srcX += v.xCoord;
         srcY += v.yCoord;
         srcZ += v.zCoord;
         float pull = 1.0F - SHRenderHelper.interpolate(entity.whipPull, entity.prevWhipPull);
         float stretch = SHRenderHelper.interpolate(entity.stretch, entity.prevStretch);
         if (pull < 1.0F) {
            dstX = FiskMath.lerp(srcX, dstX, pull);
            dstY = FiskMath.lerp(srcY, dstY, pull);
            dstZ = FiskMath.lerp(srcZ, dstZ, pull);
         }

         x = dstX - RenderManager.renderPosX;
         y = dstY - RenderManager.renderPosY;
         z = dstZ - RenderManager.renderPosZ;
         double dx = srcX - dstX;
         double dy = srcY - dstY;
         double dz = srcZ - dstZ;
         float segments = 16.0F;
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         GL11.glBlendFunc(770, 32772);
         SHRenderHelper.setLighting(15728880);
         Random rand = new Random();
         Random randPrev = new Random();
         DoubleUnaryOperator func = d -> d + (SHRenderHelper.interpolate(rand.nextDouble(), randPrev.nextDouble()) - 0.5) * 0.2 * pull;

         for (int i = 0; i < 3; i++) {
            tessellator.startDrawing(3);
            tessellator.setColorOpaque_I(hex);
            rand.setSeed(16430735 * i + entity.ticksExisted * 20);
            randPrev.setSeed(16430735 * i + (entity.ticksExisted - 1) * 20);

            for (int j = 0; j <= segments; j++) {
               float f1 = j / segments;
               double y1 = FiskMath.lerp((f1 * f1 * f1 + f1) * 0.5, f1, stretch);
               if (i != 0 && j != segments) {
                  tessellator.addVertex(x + func.applyAsDouble(dx) * f1, y + func.applyAsDouble(dy) * y1, z + func.applyAsDouble(dz) * f1);
               } else {
                  tessellator.addVertex(x + dx * f1, y + dy * y1, z + dz * f1);
               }
            }

            tessellator.draw();
         }

         SHRenderHelper.resetLighting();
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3553);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
      }
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }

   public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntitySpellWhip)entity, x, y, z, entityYaw, partialTicks);
   }
}
