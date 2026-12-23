package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityFireBlast extends EntityThrowable implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.FIREBALL;
   private float blastRadius;

   public EntityFireBlast(World world) {
      super(world);
   }

   public EntityFireBlast(World world, EntityLivingBase entity, DamageProfile profile, float radius) {
      super(world, entity);
      this.damageProfile = profile;
      this.blastRadius = radius;
   }

   protected float func_70185_h() {
      return 0.01F;
   }

   protected float func_70182_d() {
      return 1.5F;
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.blastRadius = nbt.func_74760_g("BlastRadius");
      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74776_a("BlastRadius", this.blastRadius);
      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70173_aa > 1200) {
         this.func_70106_y();
      }

      if (this.field_70170_p.field_72995_K) {
         float f = 0.1F;
         float spread = 0.2F;

         for (int i = 0; i < 2; i++) {
            SHParticleType.FLAME_BALL
               .spawn(
                  this.field_70169_q + (this.field_70146_Z.nextFloat() - 0.5F) * f,
                  this.field_70167_r + (this.field_70146_Z.nextFloat() - 0.5F) * f,
                  this.field_70166_s + (this.field_70146_Z.nextFloat() - 0.5F) * f,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread
               );
            SHParticleType.BIG_SMOKE
               .spawn(
                  this.field_70169_q + (this.field_70146_Z.nextFloat() - 0.5F) * f,
                  this.field_70167_r + (this.field_70146_Z.nextFloat() - 0.5F) * f,
                  this.field_70166_s + (this.field_70146_Z.nextFloat() - 0.5F) * f,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread
               );
         }
      }
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.field_70170_p, mop)) {
         Vec3 v = mop.field_72307_f;
         if (v == null) {
            v = Vectors.centerOf(this);
         }

         if (!this.field_70170_p.field_72995_K) {
            float dmg = this.damageProfile.damage();
            if (mop.field_72308_g != null) {
               this.damageProfile.apply(mop.field_72308_g, this.func_85052_h(), ModDamageSources.causeFireballDamage(this, this.func_85052_h()), false);
            }

            int r = MathHelper.func_76143_f(this.blastRadius);
            int x = MathHelper.func_76128_c(v.field_72450_a);
            int y = MathHelper.func_76128_c(v.field_72448_b);
            int z = MathHelper.func_76128_c(v.field_72449_c);

            for (int x1 = -r; x1 <= r; x1++) {
               for (int y1 = -r; y1 <= r; y1++) {
                  for (int z1 = -r; z1 <= r; z1++) {
                     if (v.func_72445_d(x + x1 + 0.5, y + y1 + 0.5, z + z1 + 0.5) < this.blastRadius * this.blastRadius) {
                        Block block = this.field_70170_p.func_147439_a(x + x1, y + y1, z + z1);
                        if (block == ModBlocks.iceLayer) {
                           this.field_70170_p.func_147468_f(x + x1, y + y1, z + z1);
                        }
                     }
                  }
               }
            }

            for (Entity entity : Vectors.getEntitiesNear(Entity.class, this.field_70170_p, v.field_72450_a, v.field_72448_b, v.field_72449_c, this.blastRadius)) {
               if (entity != this.func_85052_h() && entity != mop.field_72308_g) {
                  float f = FiskMath.getScaledDistance(v, Vectors.centerOf(entity), this.blastRadius);
                  this.damageProfile
                     .apply(entity, this.func_85052_h(), ModDamageSources.causeFireballDamage(this, this.func_85052_h()), Math.max(dmg * f, 1.0F) / dmg, false);
               }
            }

            if (mop.field_72313_a == MovingObjectType.ENTITY) {
               this.field_70170_p.func_72960_a(this, (byte)17);
            }

            this.func_70106_y();
         } else {
            this.field_70165_t = v.field_72450_a;
            this.field_70163_u = v.field_72448_b;
            this.field_70161_v = v.field_72449_c;
            this.func_70103_a((byte)17);
         }

         this.func_85030_a(SHSounds.ENTITY_FIREBALL_EXPLODE.toString(), 1.5F, 0.9F);
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_70103_a(byte b) {
      if (b == 17 && this.field_70170_p.field_72995_K) {
         float spread = 1.5F;
         float spread1 = 0.5F;

         for (int i = 0; i < 60; i++) {
            SHParticleType.SHORT_FLAME
               .spawn(
                  this.field_70165_t + (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  this.field_70163_u + (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  this.field_70161_v + (this.field_70146_Z.nextFloat() - 0.5F) * spread,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread1,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread1,
                  (this.field_70146_Z.nextFloat() - 0.5F) * spread1
               );
         }

         this.field_70170_p.func_72869_a("largeexplode", this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0, 0.0, 0.0);
      }

      super.func_70103_a(b);
   }
}
