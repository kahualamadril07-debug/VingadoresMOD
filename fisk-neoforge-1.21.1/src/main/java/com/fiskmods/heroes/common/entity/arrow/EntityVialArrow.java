// Port fiel de EntityVialArrow (1.7.10): flecha frasco — espalha efeitos da poção em área no impacto.
// NOTA (1.21.1): setItem(stack, null) do port é no-op (limpeza parcial via CUSTOM_DATA); flag 2002 -> levelEvent.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.common.item.ItemTrickArrow;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class EntityVialArrow extends EntityTrickArrow {
   public EntityVialArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void onImpact(HitResult mop) {
      if (this.getArrowId() > 0) {
         LivingEntity shooter = this.getShooter() instanceof LivingEntity living ? living : null;
         EntityHitResult entityHit = mop instanceof EntityHitResult e ? e : null;

         if (!this.level().isClientSide()) {
            ItemStack potionDamage = ItemTrickArrow.getItem(this.getArrowItem());
            PotionContents contents = potionDamage != null ? potionDamage.get(DataComponents.POTION_CONTENTS) : null;
            if (contents != null) {
               List<MobEffectInstance> list = new ArrayList<>();
               contents.getAllEffects().forEach(list::add);
               if (list != null && !list.isEmpty()) {
                  AABB aabb = this.getBoundingBox().inflate(4.0, 2.0, 4.0);
                  List<LivingEntity> list1 = this.level().getEntitiesOfClass(LivingEntity.class, aabb);
                  if (list1 != null && !list1.isEmpty()) {
                     for (LivingEntity entity : list1) {
                        double dist = this.distanceToSqr(entity);
                        if (dist < 16.0) {
                           double amount = 1.0 - Math.sqrt(dist) / 4.0;
                           if (entity == (entityHit != null ? entityHit.getEntity() : null)) {
                              amount = 1.0;
                           }

                           for (MobEffectInstance effect : list) {
                              MobEffect mobEffect = effect.getEffect().value();
                              if (mobEffect.getCategory() == MobEffectCategory.HARMFUL) {
                                 // NOTA: assinatura 1.21.1 tem 5 args (effectEntity, attacker, target, amplifier, proximity)
                                 mobEffect.applyInstantenousEffect(shooter, shooter, entity, effect.getAmplifier(), amount);
                              } else {
                                 int duration = (int)(amount * effect.getDuration() + 0.5);
                                 if (duration > 20) {
                                    entity.addEffect(new MobEffectInstance(effect.getEffect(), duration, effect.getAmplifier()));
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               this.level().levelEvent(2002, this.blockPosition(), contents.getColor());
            }
         }
      }

      ItemTrickArrow.setItem(this.getArrowItem(), null);
      this.setArrowId(0);
      ItemStack arrowItem = this.getArrowItem();
      if (arrowItem != null && arrowItem.has(DataComponents.CUSTOM_DATA) && arrowItem.get(DataComponents.CUSTOM_DATA).copyTag().isEmpty()) {
         arrowItem.remove(DataComponents.CUSTOM_DATA);
      }

      super.onImpact(mop);
   }
}
