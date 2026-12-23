package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityIcicle extends EntityThrowable implements IPiercingProjectile {
   private DamageProfile damageProfile = DamageProfiles.ICICLE;

   public EntityIcicle(World world) {
      super(world);
   }

   public EntityIcicle(World world, EntityLivingBase entity, DamageProfile profile) {
      super(world, entity);
      this.damageProfile = profile;
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      if (this.field_70173_aa > 200) {
         this.func_70106_y();
      }
   }

   protected float func_70185_h() {
      return 0.025F;
   }

   protected float func_70182_d() {
      return 4.0F;
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.field_70170_p, mop)) {
         if (!this.field_70170_p.field_72995_K) {
            if (mop.field_72313_a == MovingObjectType.ENTITY) {
               this.field_70170_p.func_72960_a(this, (byte)17);
               if (this.field_70146_Z.nextBoolean()) {
                  mop.field_72308_g.field_70172_ad = 0;
               }

               this.damageProfile.apply(mop.field_72308_g, this.func_85052_h(), ModDamageSources.causeIcicleDamage(this, this.func_85052_h()), false);
            }

            this.func_70106_y();
         } else if (mop.field_72313_a == MovingObjectType.BLOCK) {
            this.field_70165_t = mop.field_72307_f.field_72450_a;
            this.field_70163_u = mop.field_72307_f.field_72448_b;
            this.field_70161_v = mop.field_72307_f.field_72449_c;
            this.func_70103_a((byte)17);
         }

         this.func_85030_a(SHSounds.ENTITY_ICICLE_IMPACT.toString(), 1.0F, 0.9F + this.field_70146_Z.nextFloat() * 0.1F);
      }
   }

   public void shatter() {
      this.func_85030_a(SHSounds.ENTITY_ICICLE_IMPACT.toString(), 1.0F, 0.9F + this.field_70146_Z.nextFloat() * 0.1F);
      if (!this.field_70170_p.field_72995_K) {
         this.field_70170_p.func_72960_a(this, (byte)17);
         this.func_70106_y();
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_70103_a(byte b) {
      if (b == 17 && this.field_70170_p.field_72995_K) {
         for (int i = 0; i < 8; i++) {
            EntityFX fx = new EntityDiggingFX(
               this.field_70170_p, this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0, 0.0, 0.0, Blocks.field_150432_aD, 0, 0
            );
            fx.func_70538_b(1.0F, 1.0F, 1.0F);
            SHParticlesClient.spawnParticleClient(fx, 16.0);
         }
      }

      super.func_70103_a(b);
   }

   @Override
   public boolean canPierceDurability(EntityLivingBase entity) {
      return false;
   }
}
