package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.SHHelper;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntitySonicWave extends EntityThrowable implements INonSolid {
   private DamageProfile damageProfile = DamageProfiles.SONIC_WAVES;
   private float knockback;
   private boolean breakGlass;

   public EntitySonicWave(World world) {
      super(world);
   }

   public EntitySonicWave(World world, EntityLivingBase entity, DamageProfile profile, float knockback, boolean breakGlass) {
      super(world, entity);
      this.func_70105_a(0.25F, 0.25F);
      this.func_70012_b(entity.field_70165_t, entity.field_70163_u + entity.func_70047_e(), entity.field_70161_v, entity.field_70177_z, entity.field_70125_A);
      this.knockback = knockback;
      this.breakGlass = breakGlass;
      this.damageProfile = profile;
      this.field_70163_u -= 0.2;
      this.field_70158_ak = true;
      this.func_70107_b(this.field_70165_t, this.field_70163_u, this.field_70161_v);
      this.field_70129_M = 0.0F;
      float f = 0.4F;
      this.field_70159_w = -MathHelper.func_76126_a(this.field_70177_z / 180.0F * (float) Math.PI)
         * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI)
         * f;
      this.field_70179_y = MathHelper.func_76134_b(this.field_70177_z / 180.0F * (float) Math.PI)
         * MathHelper.func_76134_b(this.field_70125_A / 180.0F * (float) Math.PI)
         * f;
      this.field_70181_x = -MathHelper.func_76126_a((this.field_70125_A + this.func_70183_g()) / 180.0F * (float) Math.PI) * f;
      this.func_70186_c(this.field_70159_w, this.field_70181_x, this.field_70179_y, this.func_70182_d(), 1.0F);
   }

   public EntitySonicWave(World world, EntityLivingBase entity, DamageProfile profile, float knockback) {
      this(world, entity, profile, knockback, true);
   }

   public boolean func_70027_ad() {
      return false;
   }

   protected float func_70185_h() {
      return 0.0F;
   }

   protected float func_70182_d() {
      return 1.0F;
   }

   public void func_70037_a(NBTTagCompound nbt) {
      super.func_70037_a(nbt);
      this.knockback = nbt.func_74760_g("Knockback");
      this.breakGlass = nbt.func_74767_n("CanBreakGlass");
      if (nbt.func_150297_b("DamageProfile", 10)) {
         this.damageProfile = DamageProfile.readFromNBT(nbt.func_74775_l("DamageProfile"));
      }
   }

   public void func_70014_b(NBTTagCompound nbt) {
      super.func_70014_b(nbt);
      nbt.func_74776_a("Knockback", this.knockback);
      nbt.func_74757_a("CanBreakGlass", this.breakGlass);
      if (this.damageProfile != null) {
         nbt.func_74782_a("DamageProfile", this.damageProfile.writeToNBT(new NBTTagCompound()));
      }
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      float radius = this.getRadius(0.0F);
      if (this.field_70173_aa < this.getMaxTicksExisted() - 4) {
         AxisAlignedBB aabb = this.field_70121_D.func_72314_b(radius, radius, radius);
         List<Entity> list = this.field_70170_p.func_72839_b(this.func_85052_h(), aabb);
         if (!this.field_70170_p.field_72995_K) {
            int minX = MathHelper.func_76128_c(aabb.field_72340_a);
            int maxX = MathHelper.func_76128_c(aabb.field_72336_d + 1.0);
            int minY = MathHelper.func_76128_c(aabb.field_72338_b);
            int maxY = MathHelper.func_76128_c(aabb.field_72337_e + 1.0);
            int minZ = MathHelper.func_76128_c(aabb.field_72339_c);
            int maxZ = MathHelper.func_76128_c(aabb.field_72334_f + 1.0);
            if (this.field_70170_p.func_72904_c(minX, minY, minZ, maxX, maxY, maxZ)) {
               for (int x = minX; x < maxX; x++) {
                  for (int y = minY; y < maxY; y++) {
                     for (int z = minZ; z < maxZ; z++) {
                        Block block = this.field_70170_p.func_147439_a(x, y, z);
                        if (block.func_149688_o() == Material.field_151592_s
                           && this.breakGlass
                           && (!(this.func_85052_h() instanceof EntityPlayer) || ((EntityPlayer)this.func_85052_h()).func_82247_a(x, y, z, 0, null))
                           && GriefRules.CANARYCRY.get()
                           && this.field_70146_Z.nextInt(10 * MathHelper.func_76143_f(this.func_70011_f(x + 0.5, y + 0.5, z + 0.5))) == 0) {
                           this.field_70170_p.func_147480_a(x, y, z, true);
                        }
                     }
                  }
               }
            }
         }

         if (!list.isEmpty()) {
            for (Entity entity : list) {
               if (entity instanceof EntityThrownShield) {
                  EntityThrownShield shield = (EntityThrownShield)entity;
                  if (!this.field_70170_p.field_72995_K) {
                     EntityItem entityitem = new EntityItem(this.field_70170_p);
                     entityitem.func_70012_b(shield.field_70165_t, shield.field_70163_u, shield.field_70161_v, 0.0F, 0.0F);
                     entityitem.func_92058_a(shield.getShieldItem());
                     this.field_70170_p.func_72838_d(entityitem);
                  }

                  shield.func_70106_y();
               }

               if (entity instanceof EntityIcicle) {
                  ((EntityIcicle)entity).shatter();
               }
            }

            if (!this.field_70170_p.field_72995_K) {
               for (Entity entity : list) {
                  if (!(entity instanceof EntitySonicWave)) {
                     boolean flag = false;
                     if (entity instanceof EntityLivingBase) {
                        if (entity != this.func_85052_h()) {
                           float f = 1.0F - (float)this.field_70173_aa / this.getMaxTicksExisted() * 0.6F;
                           this.damageProfile.apply(entity, this.func_85052_h(), ModDamageSources.SOUND.apply(this.func_85052_h()), f, false);
                           flag = true;
                        }
                     } else {
                        flag = true;
                     }

                     if (flag) {
                        float mass = entity.field_70130_N * entity.field_70130_N * entity.field_70131_O;
                        float f = this.knockback / MathHelper.func_76129_c(mass) * (1.0F - (float)this.field_70173_aa / this.getMaxTicksExisted());
                        entity.field_70159_w = entity.field_70159_w + (this.field_70165_t - this.field_70169_q) * f;
                        entity.field_70181_x = entity.field_70181_x + (this.field_70163_u - this.field_70167_r) * f;
                        entity.field_70179_y = entity.field_70179_y + (this.field_70161_v - this.field_70166_s) * f;
                     }
                  }
               }
            }
         }
      }

      if (this.field_70173_aa >= this.getMaxTicksExisted()) {
         this.func_70106_y();
      }
   }

   public float getRadius(float partialTicks) {
      float f = this.field_70173_aa + partialTicks;
      return Math.max(f / (4.0F + f * f / 20.0F) - 0.25F, 0.125F);
   }

   public float getOpacity(float partialTicks) {
      float ticks = this.field_70173_aa + partialTicks;
      int max = this.getMaxTicksExisted();
      return 0.2F * (1.0F - ticks / max);
   }

   public int getMaxTicksExisted() {
      return 15;
   }

   protected void func_70184_a(MovingObjectPosition mop) {
      if (!SHHelper.shouldIgnoreCollision(this.field_70170_p, mop)) {
         if (mop.field_72308_g == null) {
            this.func_70106_y();
         }
      }
   }
}
