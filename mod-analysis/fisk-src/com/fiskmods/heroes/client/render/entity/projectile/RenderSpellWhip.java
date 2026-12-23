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
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderSpellWhip extends Render {
   public RenderSpellWhip() {
   }

   public void doRender(EntitySpellWhip entity, double x, double y, double z, float entityYaw, float partialTicks) {
      EntityLivingBase caster = entity.casterEntity;
      if (caster != null) {
         HeroIteration iter = HeroTracker.iter(caster);
         boolean isClientPlayer = FiskHeroes.proxy.isClientPlayer(caster);
         boolean isFirstPerson = isClientPlayer && this.field_76990_c.field_78733_k.field_74320_O == 0;
         float time = entity.field_70173_aa + partialTicks;
         Entity target = entity.getTarget();
         int hex = HeroRenderProp.getHex(HeroTracker.iter(caster), caster, RenderPropSpellcasting.class, t -> t.colorWhip, 16730112);
         double srcX = SHRenderHelper.interpolate(caster.field_70165_t, caster.field_70142_S);
         double srcY = SHRenderHelper.interpolate(caster.field_70163_u, caster.field_70137_T) + Vectors.getOffset(caster);
         double srcZ = SHRenderHelper.interpolate(caster.field_70161_v, caster.field_70136_U);
         double dstX;
         double dstY;
         double dstZ;
         if (target != null) {
            dstX = SHRenderHelper.interpolate(target.field_70165_t, target.field_70169_q);
            dstY = SHRenderHelper.interpolate(target.field_70163_u, target.field_70167_r) + target.field_70131_O / 2.0F;
            dstZ = SHRenderHelper.interpolate(target.field_70161_v, target.field_70166_s);
            if (target instanceof EntityPlayer) {
               dstY += Vectors.getOffset((EntityPlayer)target) - Vars.SCALE.get(target) * 1.62F;
            }
         } else {
            dstX = SHRenderHelper.interpolate(entity.field_70165_t, entity.field_70169_q);
            dstY = SHRenderHelper.interpolate(entity.field_70163_u, entity.field_70167_r);
            dstZ = SHRenderHelper.interpolate(entity.field_70161_v, entity.field_70166_s);
         }

         float yawOffset = 0.0F;
         Tessellator tessellator = Tessellator.field_78398_a;
         ModelBiped biped = null;
         Matrix m = null;
         Vec3 v;
         if (isFirstPerson) {
            EntityPlayerSP player = (EntityPlayerSP)caster;
            float swingProgress = caster.func_70678_g(partialTicks);
            float f = MathHelper.func_76126_a(MathHelper.func_76129_c(swingProgress) * (float) Math.PI);
            float pitch = SHRenderHelper.interpolate(caster.field_70125_A, caster.field_70127_C);
            float yaw = SHRenderHelper.interpolate(caster.field_70177_z, caster.field_70126_B);
            pitch -= (pitch - SHRenderHelper.interpolate(player.field_71155_g, player.field_71164_i)) * 0.1F;
            yaw -= (yaw - SHRenderHelper.interpolate(player.field_71154_f, player.field_71163_h)) * 0.1F;
            Point3f p = new Point3f(-0.3F, -0.15F, 0.4F);
            m = new Matrix();
            m.rotate(-yaw + Math.toDegrees(f * 0.5F), 0.0, 1.0, 0.0);
            m.rotate(pitch, 1.0, 0.0, 0.0);
            CameraHandler.orient(m, partialTicks);
            m.transform(p);
            v = Vectors.fromPoint(p);
         } else {
            EntityLivingBase owner = SHHelper.filterDuplicate(caster);
            biped = ModelHelper.getModel(owner);
            yawOffset = SHRenderHelper.interpolate(caster.field_70761_aq, caster.field_70760_ar);
            Mocap.setup(caster, m = new Matrix(), Vars.SCALE.interpolate(caster), srcX, srcY -= 0.21F * caster.field_70131_O / 1.8F, srcZ, partialTicks);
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

         srcX += v.field_72450_a;
         srcY += v.field_72448_b;
         srcZ += v.field_72449_c;
         float pull = 1.0F - SHRenderHelper.interpolate(entity.whipPull, entity.prevWhipPull);
         float stretch = SHRenderHelper.interpolate(entity.stretch, entity.prevStretch);
         if (pull < 1.0F) {
            dstX = FiskMath.lerp(srcX, dstX, pull);
            dstY = FiskMath.lerp(srcY, dstY, pull);
            dstZ = FiskMath.lerp(srcZ, dstZ, pull);
         }

         x = dstX - RenderManager.field_78725_b;
         y = dstY - RenderManager.field_78726_c;
         z = dstZ - RenderManager.field_78723_d;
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
            tessellator.func_78371_b(3);
            tessellator.func_78378_d(hex);
            rand.setSeed(16430735 * i + entity.field_70173_aa * 20);
            randPrev.setSeed(16430735 * i + (entity.field_70173_aa - 1) * 20);

            for (int j = 0; j <= segments; j++) {
               float f1 = j / segments;
               double y1 = FiskMath.lerp((f1 * f1 * f1 + f1) * 0.5, f1, stretch);
               if (i != 0 && j != segments) {
                  tessellator.func_78377_a(x + func.applyAsDouble(dx) * f1, y + func.applyAsDouble(dy) * y1, z + func.applyAsDouble(dz) * f1);
               } else {
                  tessellator.func_78377_a(x + dx * f1, y + dy * y1, z + dz * f1);
               }
            }

            tessellator.func_78381_a();
         }

         SHRenderHelper.resetLighting();
         GL11.glBlendFunc(770, 771);
         GL11.glEnable(3553);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
      }
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return null;
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      this.doRender((EntitySpellWhip)entity, x, y, z, entityYaw, partialTicks);
   }
}
