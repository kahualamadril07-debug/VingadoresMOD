// Port fiel de EntityThrowingStar (1.7.10): estrela ninja (Batarang menor).
package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityThrowingStar extends EntityBatarang {
   public EntityThrowingStar(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
      this.setSize(0.15F, 0.15F);
      this.damageProfile = DamageProfiles.THROWING_STARS;
   }

   @Override
   public float getVelocityFactor() {
      return 2.5F;
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return ModDamageSources.causeThrowingStarDamage(this, this.getShooter());
   }
}
