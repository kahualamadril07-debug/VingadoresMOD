package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de EntitySHChainFX (1.7.10): fumaça em cadeia da telecinese (curva de Bezier).
 * bez fiel: quadrática por componente (equivalente às projeções XZ/YX/YZ do original).
 */
public class EntitySHChainFX extends EntitySHCloudSmokeFX {
   private final LivingEntity caster;
   private final Entity grabbed;
   private final Vec3 srcVec;
   private final float progress;

   public EntitySHChainFX(ClientLevel level, LivingEntity caster, Entity grabbed, Vec3 src, float progress, ParticleColor[] color) {
      super(level, color, caster.getX(), caster.getBoundingBox().minY + caster.getBbHeight() / 2.0F, caster.getZ(), 0.0, 0.0, 0.0, null);
      this.caster = caster;
      this.grabbed = grabbed;
      this.srcVec = src;
      this.progress = progress;
      this.quadSize = (float) (this.quadSize * 0.35);
      this.xd *= 0.25;
      this.yd *= 0.25;
      this.zd *= 0.25;
      this.lifetime /= 2;
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      if (this.age >= 2) {
         this.alpha = 1.2F - (this.age + ClientRenderHandler.renderTick) / this.lifetime * 0.6F;
         super.render(buffer, camera, partialTicks);
      }
   }

   @Override
   public void tick() {
      Vec3 v = null;
      if (Vars.TELEKINESIS.get(this.caster)) {
         Vec3 dest = Vectors.centerOf(this.grabbed);
         Vec3 mid = Vectors.getOffsetCoords(this.caster, 0.0, 0.0, this.srcVec.distanceTo(dest));
         v = bez(this.srcVec, mid, dest, this.progress);
      }

      super.tick();
      this.setSpriteFromAtlas(10 - this.age);
      if (v != null) {
         this.x = v.x;
         this.xo = v.x;
         this.y = v.y;
         this.yo = v.y;
         this.z = v.z;
         this.zo = v.z;
      } else {
         this.x = this.xo;
         this.y = this.yo;
         this.z = this.zo;
      }
   }

   // fiel: Vectors.bez quadrático do original
   private static Vec3 bez(Vec3 a, Vec3 b, Vec3 c, float t) {
      double u = 1.0 - t;
      return new Vec3(
         u * u * a.x + 2.0 * u * t * b.x + t * t * c.x,
         u * u * a.y + 2.0 * u * t * b.y + t * t * c.y,
         u * u * a.z + 2.0 * u * t * b.z + t * t * c.z
      );
   }
}
