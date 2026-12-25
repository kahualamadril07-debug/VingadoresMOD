package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de AbstractEntityCastEffect (1.7.10): efeitos conjurados (Earthquake/EnergyBlast/GravityWave fieis). */
public abstract class AbstractEntityCastEffect extends AbstractEntityEffect {
   // fiel: quem conjurou o efeito (original: public EntityLivingBase casterEntity)
   public net.minecraft.world.entity.LivingEntity casterEntity;

   protected AbstractEntityCastEffect(EntityType<?> type, Level level) {
      super(type, level);
   }
}
