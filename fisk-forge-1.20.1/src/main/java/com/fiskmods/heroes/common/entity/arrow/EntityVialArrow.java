package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.item.ItemTrickArrow;
import java.util.List;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.world.level.level.Level;

public class EntityVialArrow extends EntityTrickArrow {
   public EntityVialArrow(Level world) {
      super(world);
   }

   public EntityVialArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityVialArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityVialArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (this.getArrowId() > 0) {
         LivingEntity shooter = null;
         if (this.getShooter() instanceof LivingEntity) {
            shooter = (LivingEntity)this.getShooter();
         }

         if (!this.worldObj.isRemote) {
            ItemStack potionDamage = ItemTrickArrow.getItem(this.getArrowItem());
            if (potionDamage != null) {
               List list = Items.potionitem.getEffects(potionDamage);
               if (list != null && !list.isEmpty()) {
                  AABB aabb = this.boundingBox.expand(4.0, 2.0, 4.0);
                  List list1 = this.worldObj.getEntitiesWithinAABB(LivingEntity.class, aabb);
                  if (list1 != null && !list1.isEmpty()) {
                     for (LivingEntity entity : list1) {
                        double dist = this.getDistanceSqToEntity(entity);
                        if (dist < 16.0) {
                           double amount = 1.0 - Math.sqrt(dist) / 4.0;
                           if (entity == mop.entityHit) {
                              amount = 1.0;
                           }

                           for (MobEffectInstance effect : list) {
                              int id = effect.getPotionID();
                              if (MobEffect.potionTypes[id].isInstant()) {
                                 MobEffect.potionTypes[id].affectEntity(shooter, entity, effect.getAmplifier(), amount);
                              } else {
                                 int duration = (int)(amount * effect.getDuration() + 0.5);
                                 if (duration > 20) {
                                    entity.addPotionEffect(new MobEffectInstance(id, duration, effect.getAmplifier()));
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               this.worldObj
                  .playAuxSFX(
                     2002,
                     (int)Math.round(this.posX),
                     (int)Math.round(this.posY),
                     (int)Math.round(this.posZ),
                     potionDamage.getMetadata()
                  );
            }
         }
      }

      ItemTrickArrow.setItem(this.getArrowItem(), null);
      this.setArrowId(0);
      if (this.getArrowItem().hasTagCompound() && this.getArrowItem().getTagCompound().hasNoTags()) {
         this.getArrowItem().setTagCompound(null);
      }

      super.onImpact(mop);
   }
}
