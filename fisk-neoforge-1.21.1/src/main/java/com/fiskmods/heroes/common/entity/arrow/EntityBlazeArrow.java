// Port fiel de EntityBlazeArrow (1.7.10): flecha blaze — dano de fogo + calor de metal.
// NOTA (1.21.1): DamageSource.setFireDamage via EntityDamageSourceIndirectSH ("arrow").
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.common.damage.EntityDamageSourceIndirectSH;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.IPiercingProjectile;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierMetalSkin;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class EntityBlazeArrow extends EntityTrickArrow implements IPiercingProjectile {
   public EntityBlazeArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected boolean shouldSpawnParticles() {
      return true;
   }

   @Override
   protected void spawnTrailingParticles() {
      float spread = 0.1F;

      for (int i = 0; i < 3; i++) {
         SHParticleType.SHORT_FLAME
            .spawn(
               this.getX(),
               this.getY(),
               this.getZ(),
               (this.getRandom().nextFloat() - 0.5F) * spread,
               (this.getRandom().nextFloat() - 0.5F) * spread,
               (this.getRandom().nextFloat() - 0.5F) * spread
            );
      }
   }

   @Override
   protected DamageSource getDamageSource(Entity entity) {
      return new EntityDamageSourceIndirectSH("arrow", this, this.getShooter()).setFireDamage();
   }

   @Override
   protected void handlePostDamageEffects(LivingEntity entityHit) {
      ModifierMetalSkin.HeatSource.BLAZE_ARROW.applyHeatWithNotify(entityHit);
      super.handlePostDamageEffects(entityHit);
   }

   @Override
   protected void onImpactEntity(EntityHitResult mop) {
      int i = -1;
      if (mop.getEntity() != null) {
         i = Vars.METAL_HEAT_COOLDOWN.get(mop.getEntity());
         Vars.METAL_HEAT_COOLDOWN.set(mop.getEntity(), (short)1);
      }

      super.onImpactEntity(mop);
      if (i != -1) {
         Vars.METAL_HEAT_COOLDOWN.set(mop.getEntity(), (short)i);
      }
   }

   @Override
   public boolean canPierceDurability(LivingEntity entity) {
      return Modifier.METAL_SKIN.test(entity);
   }
}
