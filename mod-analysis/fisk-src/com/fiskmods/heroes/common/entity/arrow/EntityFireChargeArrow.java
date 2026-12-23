package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityFireChargeArrow extends EntityTrickArrow {
   public EntityFireChargeArrow(World world) {
      super(world);
   }

   public EntityFireChargeArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityFireChargeArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityFireChargeArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected String getParticleName() {
      return "flame";
   }

   @Override
   protected void spawnTrailingParticles() {
      float f = 0.1F;

      for (int i = 0; i < 2; i++) {
         this.field_70170_p
            .func_72869_a(
               this.getParticleName(),
               this.field_70165_t,
               this.field_70163_u,
               this.field_70161_v,
               (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
               (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f,
               (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f
            );
      }
   }

   public boolean func_70027_ad() {
      return true;
   }

   @Override
   protected boolean isBurningInternal() {
      return false;
   }

   @Override
   protected void handlePostDamageEffects(EntityLivingBase entityHit) {
      SHHelper.ignite(entityHit, 5);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      super.onImpactBlock(mop);
      if (this.getArrowId() > 0) {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
         int x = mop.field_72311_b + dir.offsetX;
         int y = mop.field_72312_c + dir.offsetY;
         int z = mop.field_72309_d + dir.offsetZ;
         if (GriefRules.FIRECHARGEARROW.get()
            && this.field_70170_p.func_147437_c(x, y, z)
            && FiskServerUtils.canEntityEdit(this.getShooter(), x, y, z, mop.field_72310_e, this.getArrowItem())) {
            if (!this.field_70170_p.field_72995_K) {
               this.field_70170_p.func_72908_a(x + 0.5, y + 0.5, z + 0.5, "fire.ignite", 1.0F, this.field_70146_Z.nextFloat() * 0.4F + 0.8F);
               this.field_70170_p.func_147449_b(x, y, z, Blocks.field_150480_ab);
            }

            this.setArrowId(0);
         }
      }
   }
}
