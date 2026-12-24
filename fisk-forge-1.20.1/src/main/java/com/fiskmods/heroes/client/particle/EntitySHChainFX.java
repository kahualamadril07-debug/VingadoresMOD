package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHChainFX extends EntitySHCloudSmokeFX {
   private final LivingEntity caster;
   private final Entity grabbed;
   private final Vec3 srcVec;
   private final float progress;

   public EntitySHChainFX(Level world, LivingEntity caster, Entity grabbed, Vec3 src, float progress, ParticleColor[] color) {
      super(world, color, caster.getX(), caster.getBoundingBox().minY + caster.height / 2.0F, caster.getZ(), 0.0, 0.0, 0.0);
      this.caster = caster;
      this.grabbed = grabbed;
      this.srcVec = src;
      this.progress = progress;
      this.particleScale = (float)(this.particleScale * 0.35);
      this.getDeltaMovement().x *= 0.25;
      this.getDeltaMovement().y *= 0.25;
      this.getDeltaMovement().z *= 0.25;
      this.particleMaxAge /= 2;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      if (this.particleAge >= 2) {
         this.particleAlpha = 1.2F - (this.particleAge + ClientRenderHandler.renderTick) / this.particleMaxAge * 0.6F;
         super.renderParticle(tessellator, partialTicks, f, f1, f2, f3, f4);
      }
   }

   @Override
   public void onUpdate() {
      Vec3 v = null;
      if (Vars.TELEKINESIS.get(this.caster)) {
         Vec3 dest = Vectors.centerOf(this.grabbed);
         Vec3 mid = Vectors.getOffsetCoords(this.caster, 0.0, 0.0, this.srcVec.distanceTo(dest));
         v = Vectors.bez(this.srcVec, mid, dest, this.progress);
      }

      super.onUpdate();
      this.setParticleTextureIndex(10 - this.particleAge);
      if (v != null) {
         this.posX = this.lastTickPosX = v.x;
         this.posY = this.lastTickPosY = v.y;
         this.posZ = this.lastTickPosZ = v.z;
      } else {
         this.posX = this.lastTickPosX;
         this.posY = this.lastTickPosY;
         this.posZ = this.lastTickPosZ;
      }
   }
}
