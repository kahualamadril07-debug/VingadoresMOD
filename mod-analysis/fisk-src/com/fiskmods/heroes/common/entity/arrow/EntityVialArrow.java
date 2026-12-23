package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.item.ItemTrickArrow;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityVialArrow extends EntityTrickArrow {
   public EntityVialArrow(World world) {
      super(world);
   }

   public EntityVialArrow(World world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityVialArrow(World world, EntityLivingBase shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityVialArrow(World world, EntityLivingBase shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (this.getArrowId() > 0) {
         EntityLivingBase shooter = null;
         if (this.getShooter() instanceof EntityLivingBase) {
            shooter = (EntityLivingBase)this.getShooter();
         }

         if (!this.field_70170_p.field_72995_K) {
            ItemStack potionDamage = ItemTrickArrow.getItem(this.getArrowItem());
            if (potionDamage != null) {
               List list = Items.field_151068_bn.func_77832_l(potionDamage);
               if (list != null && !list.isEmpty()) {
                  AxisAlignedBB aabb = this.field_70121_D.func_72314_b(4.0, 2.0, 4.0);
                  List list1 = this.field_70170_p.func_72872_a(EntityLivingBase.class, aabb);
                  if (list1 != null && !list1.isEmpty()) {
                     for (EntityLivingBase entity : list1) {
                        double dist = this.func_70068_e(entity);
                        if (dist < 16.0) {
                           double amount = 1.0 - Math.sqrt(dist) / 4.0;
                           if (entity == mop.field_72308_g) {
                              amount = 1.0;
                           }

                           for (PotionEffect effect : list) {
                              int id = effect.func_76456_a();
                              if (Potion.field_76425_a[id].func_76403_b()) {
                                 Potion.field_76425_a[id].func_76402_a(shooter, entity, effect.func_76458_c(), amount);
                              } else {
                                 int duration = (int)(amount * effect.func_76459_b() + 0.5);
                                 if (duration > 20) {
                                    entity.func_70690_d(new PotionEffect(id, duration, effect.func_76458_c()));
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               this.field_70170_p
                  .func_72926_e(
                     2002,
                     (int)Math.round(this.field_70165_t),
                     (int)Math.round(this.field_70163_u),
                     (int)Math.round(this.field_70161_v),
                     potionDamage.func_77960_j()
                  );
            }
         }
      }

      ItemTrickArrow.setItem(this.getArrowItem(), null);
      this.setArrowId(0);
      if (this.getArrowItem().func_77942_o() && this.getArrowItem().func_77978_p().func_82582_d()) {
         this.getArrowItem().func_77982_d(null);
      }

      super.onImpact(mop);
   }
}
