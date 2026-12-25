package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Port fiel de EntitySHSpellWaveFX (1.7.10): onda circular de feitiço.
 * O desenho próprio do Tessellator vira BufferBuilder POSITION_COLOR próprio
 * (não passa pelo sheet), com faceVec por Quaternionf como no BulletProjectileRenderer.
 */
public class EntitySHSpellWaveFX extends TextureSheetParticle {
   public EntitySHSpellWaveFX(ClientLevel level, double x, double y, double z, Vec3 motion, float[] color) {
      super(level, x, y, z, 0.0, 0.0, 0.0);
      this.xd = motion.x * 1.5;
      this.yd = motion.y * 1.5;
      this.zd = motion.z * 1.5;
      this.rCol = color[0];
      this.gCol = color[1];
      this.bCol = color[2];
      this.lifetime = 30;
      this.hasPhysics = false;
   }

   @Override
   public void render(com.mojang.blaze3d.vertex.VertexConsumer buffer, Camera camera, float partialTicks) {
      PoseStack pose = new PoseStack();
      float x = (float) (Mth.lerp(partialTicks, this.xo, this.x) - camera.getPosition().x);
      float y = (float) (Mth.lerp(partialTicks, this.yo, this.y) - camera.getPosition().y);
      float z = (float) (Mth.lerp(partialTicks, this.zo, this.z) - camera.getPosition().z);
      float f5 = (this.age + partialTicks) / this.lifetime;
      float opacity = 0.4F * FiskMath.curve(1.0F - f5);
      float radius = f5 + f5 * (1.0F + f5) * 10.0F;
      float radius1 = f5 + f5 * (1.0F + f5) * 5.0F;
      float corners = 36.0F;

      pose.pushPose();
      pose.translate(x, y + this.bbHeight / 2.0F, z);
      // fiel: faceVec(prevPos, pos) — plano perpendicular ao movimento
      Vector3f dir = new Vector3f((float) (this.x - this.xo), (float) (this.y - this.yo), (float) (this.z - this.zo));
      if (dir.lengthSquared() > 0.0F) {
         pose.mulPose(new Quaternionf().rotateTo(new Vector3f(0.0F, 0.0F, 1.0F), dir.normalize()));
      }

      Matrix4f matrix = pose.last().pose();
      BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
      float[] pr = new float[]{0.0F, 0.0F};
      float[] pr1 = new float[]{0.0F, 0.0F};

      for (int i = 0; i <= corners; i++) {
         float rot = -((float) Math.toRadians(360.0F / corners * i));
         float[] r = new float[]{radius * Mth.cos(rot), radius * -Mth.sin(rot)};
         float[] r1 = new float[]{radius1 * Mth.cos(rot), radius1 * -Mth.sin(rot)};
         vertex(builder, matrix, pr1[0], pr1[1], 0.0F, 0.0F);
         vertex(builder, matrix, r1[0], r1[1], 0.0F, 0.0F);
         vertex(builder, matrix, r[0], r[1], 0.0F, opacity);
         vertex(builder, matrix, pr[0], pr[1], 0.0F, opacity);
         pr = r;
         pr1 = r1;
      }

      BufferUploader.drawWithShader(builder.build());
      pose.popPose();
   }

   private void vertex(BufferBuilder builder, Matrix4f matrix, float x, float y, float z, float alpha) {
      float nx = matrix.m00() * x + matrix.m10() * y + matrix.m20() * z + matrix.m30();
      float ny = matrix.m01() * x + matrix.m11() * y + matrix.m21() * z + matrix.m31();
      float nz = matrix.m02() * x + matrix.m12() * y + matrix.m22() * z + matrix.m32();
      builder.addVertex(nx, ny, nz).setColor(this.rCol, this.gCol, this.bCol, alpha);
   }

   @Override
   protected int getLightColor(float partialTicks) {
      return 15728880;
   }

   @Override
   public float getQuadSize(float partialTicks) {
      return 1.0F;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      if (++this.age >= this.lifetime) {
         this.remove();
      }

      this.move(this.xd, this.yd, this.zd);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }
}
