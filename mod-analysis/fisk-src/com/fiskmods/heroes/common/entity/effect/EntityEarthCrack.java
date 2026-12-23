package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityEarthCrack extends Entity implements IEntityAdditionalSpawnData {
   public EntityLivingBase caster;
   public EntityLivingBase target;
   private DamageProfile damageProfile = DamageProfiles.EARTH_CRACK;

   public EntityEarthCrack(World world) {
      super(world);
      this.field_70145_X = true;
      this.field_70155_l = 10.0;
      this.field_70158_ak = true;
      this.field_70156_m = false;
      this.func_70105_a(0.1F, 0.1F);
   }

   public EntityEarthCrack(World world, EntityLivingBase caster, EntityLivingBase target, DamageProfile profile) {
      this(world);
      this.caster = caster;
      this.target = target;
      int x = MathHelper.func_76128_c(target.field_70165_t);
      int y = MathHelper.func_76128_c(target.field_70163_u) - 1;
      int z = MathHelper.func_76128_c(target.field_70161_v);
      Block block = null;

      while (
         y > 0
            && (
               (block = this.field_70170_p.func_147439_a(x, y, z)).isAir(this.field_70170_p, x, y, z)
                  || !block.isSideSolid(this.field_70170_p, x, y, z, ForgeDirection.UP)
            )
      ) {
         y--;
      }

      if (block != null) {
         y = (int)(y + block.func_149669_A());
      }

      this.func_70107_b(x + 0.5, y, z + 0.5);
      this.damageProfile = profile;
   }

   public void func_70071_h_() {
      if (this.target != null) {
         int ticks = 60;
         this.target.field_70159_w = this.target.field_70179_y = 0.0;
         if (this.field_70173_aa < ticks / 2.5F) {
            this.target.field_70181_x = this.target.field_70181_x + (0.075 + 0.04 * FiskMath.curveCrests(Math.min(this.field_70173_aa * 2.5F / ticks, 1.0F)));
         } else if (this.field_70173_aa < ticks - 5) {
            this.target.field_70181_x *= 0.9;
            this.target.field_70181_x += 0.075;
         } else {
            this.target.field_70181_x -= 0.65;
            this.target.field_70143_R = 0.0F;
         }
      }

      if (this.field_70173_aa > 60 || this.target != null && this.target.field_70128_L) {
         if (this.target != null && !this.target.field_70128_L && !this.field_70170_p.field_72995_K) {
            if (this.target instanceof EntityCreeper) {
               SHReflection.creeperExplode((EntityCreeper)this.target);
            } else {
               this.target.field_70172_ad = 0;
               this.damageProfile.apply(this.target, SHHelper.filterDuplicate(this.caster), ModDamageSources.EARTH_CRACK, false);
               this.func_85030_a("random.fizz", 2.0F, 1.5F);
            }
         }

         this.func_70106_y();
      }
   }

   @SideOnly(Side.CLIENT)
   public float func_70053_R() {
      return 0.0F;
   }

   public boolean func_70027_ad() {
      return false;
   }

   public boolean shouldRenderInPass(int pass) {
      return pass == 1;
   }

   public boolean func_70039_c(NBTTagCompound nbttagcompound) {
      return false;
   }

   public void func_70037_a(NBTTagCompound nbttagcompound) {
   }

   public void func_70014_b(NBTTagCompound nbttagcompound) {
   }

   protected void func_70088_a() {
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.caster != null ? this.caster.func_145782_y() : -1);
      buf.writeInt(this.target != null ? this.target.func_145782_y() : -1);
   }

   public void readSpawnData(ByteBuf buf) {
      Entity entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.caster = (EntityLivingBase)entity;
      }

      entity = this.field_70170_p.func_73045_a(buf.readInt());
      if (entity instanceof EntityLivingBase) {
         this.target = (EntityLivingBase)entity;
      }
   }
}
