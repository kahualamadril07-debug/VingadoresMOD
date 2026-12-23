package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class EntityPufferfishArrow extends EntityTrickArrow {
   public EntityPufferfishArrow(World world) {
      super(world);
   }

   public EntityPufferfishArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityPufferfishArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityPufferfishArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causePufferfishDamage(this, entity);
   }

   @Override
   protected void handlePostDamageEffects(EntityLivingBase entityHit) {
      super.handlePostDamageEffects(entityHit);
      if (this.field_70146_Z.nextFloat() < 0.33) {
         entityHit.func_70690_d(new PotionEffect(Potion.field_76436_u.field_76415_H, 80, 0));
      }
   }

   @Override
   protected void onImpactBlock(MovingObjectPosition mop) {
      float velocity = MathHelper.func_76133_a(
         this.field_70159_w * this.field_70159_w + this.field_70181_x * this.field_70181_x + this.field_70179_y * this.field_70179_y
      );
      boolean flag = true;
      if (velocity > 0.25F) {
         ForgeDirection dir = ForgeDirection.getOrientation(mop.field_72310_e);
         Block block = this.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d);
         if (block.func_149688_o() != Material.field_151579_a) {
            block.func_149670_a(this.field_70170_p, this.xTile, this.yTile, this.zTile, this);
         }

         if (block.func_149668_a(this.field_70170_p, mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) != null
            && this.field_70170_p.func_147437_c(mop.field_72311_b + dir.offsetX, mop.field_72312_c + dir.offsetY, mop.field_72309_d + dir.offsetZ)) {
            float f = 0.5F;
            this.field_70159_w = this.field_70159_w * ((1 - Math.abs(dir.offsetX) * 2) * f);
            this.field_70181_x = this.field_70181_x * ((1 - Math.abs(dir.offsetY) * 2) * f);
            this.field_70179_y = this.field_70179_y * ((1 - Math.abs(dir.offsetZ) * 2) * f);
            this.field_70249_b = 7;
            flag = false;
            float f1 = velocity * 0.125F;
            float f2 = velocity * 0.1F;

            for (int i = 0; i < 20; i++) {
               this.field_70170_p
                  .func_72869_a(
                     "iconcrack_" + Item.func_150891_b(Items.field_151115_aP) + "_3",
                     mop.field_72307_f.field_72450_a + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f1,
                     mop.field_72307_f.field_72448_b + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f1,
                     mop.field_72307_f.field_72449_c + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f1,
                     (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f2,
                     (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f2,
                     (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * f2
                  );
            }
         }
      }

      this.func_85030_a(SHSounds.ENTITY_ARROW_PUFFERFISH_FLOP.toString(), 1.0F, 1.0F);
      if (flag) {
         super.onImpactBlock(mop);
      }
   }
}
