package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.hero.power.prop.WhipDamage;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntitySpellWhip (1.7.10). EntityThrowable -> ThrowableItemProjectile 1.21.1.
 * Campo original casterEntity preservado; comportamento completo (física/impacto) no lote entidades.
 */
public class EntitySpellWhip extends ThrowableItemProjectile {
   public LivingEntity casterEntity;

   public EntitySpellWhip(EntityType<? extends ThrowableItemProjectile> type, Level level) {
      super(type, level);
   }

   // fiel: EntitySpellWhip(World world, EntityLivingBase caster, WhipDamage damage)
   public EntitySpellWhip(Level level, LivingEntity caster, WhipDamage damage) {
      this(SHEntities.SPELL_WHIP.get(), level);
      this.casterEntity = caster;
      this.setItem(ItemStack.EMPTY);
      this.setPos(caster.getX(), caster.getEyeY(), caster.getZ());
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
   }

   @Override
   public net.minecraft.world.item.Item getDefaultItem() {
      return net.minecraft.world.item.Items.AIR; // fiel: item de renderização na fase 4
   }
}
