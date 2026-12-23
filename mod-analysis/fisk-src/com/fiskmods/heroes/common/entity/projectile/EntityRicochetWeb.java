package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.DamageProfile;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.EntityDiggingFX;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityRicochetWeb extends AbstractEntityWeb {
   public EntityRicochetWeb(World world) {
      super(world);
   }

   public EntityRicochetWeb(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityRicochetWeb(World world, EntityLivingBase shooter, DamageProfile profile, int side) {
      super(world, shooter, profile, side);
   }

   @Override
   public float getVelocityFactor() {
      return 6.0F;
   }

   @Override
   protected void func_70088_a() {
      this.field_70180_af.func_75682_a(2, (byte)0);
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      if (this.field_70180_af.func_75683_a(2) > 0) {
         super.onImpactBlock(mop);
      } else {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
         Block block = this.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d);
         if (block.func_149688_o() != Material.field_151579_a) {
            block.func_149670_a(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d, this);
         }

         if (block.func_149668_a(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) != null
            && this.field_70170_p.func_147437_c(mop.field_72311_b + dir.offsetX, mop.field_72312_c + dir.offsetY, mop.field_72309_d + dir.offsetZ)) {
            float f = 0.6F;
            this.field_70159_w = this.field_70159_w * ((1 - Math.abs(dir.offsetX) * 2) * f);
            this.field_70181_x = this.field_70181_x * ((1 - Math.abs(dir.offsetY) * 2) * f);
            this.field_70179_y = this.field_70179_y * ((1 - Math.abs(dir.offsetZ) * 2) * f);
            this.field_70165_t = mop.field_72307_f.field_72450_a;
            this.field_70163_u = mop.field_72307_f.field_72448_b;
            this.field_70161_v = mop.field_72307_f.field_72449_c;
            this.field_70249_b = 7;
            if (!this.field_70170_p.field_72995_K) {
               this.field_70180_af.func_75692_b(2, (byte)1);
            } else {
               this.doParticles();
            }
         }

         this.func_85030_a(SHSounds.ENTITY_WEB_BOUNCE.toString(), 1.0F, 0.75F + this.field_70146_Z.nextFloat() * 0.5F);
      }
   }

   @SideOnly(Side.CLIENT)
   private void doParticles() {
      for (int i = 0; i < 4; i++) {
         EntityFX fx = new EntityDiggingFX(
            this.field_70170_p, this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0, 0.0, 0.0, Blocks.field_150321_G, 0, 0
         );
         fx.func_70538_b(1.0F, 1.0F, 1.0F);
         SHParticlesClient.spawnParticleClient(fx, 24.0);
      }
   }
}
