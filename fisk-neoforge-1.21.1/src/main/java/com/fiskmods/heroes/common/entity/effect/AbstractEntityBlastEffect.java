package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de AbstractEntityBlastEffect (1.7.10): efeitos de explosao (LightningShot/EnergyDischarge fieis). */
public abstract class AbstractEntityBlastEffect extends AbstractEntityCastEffect {
   protected AbstractEntityBlastEffect(EntityType<?> type, Level level) {
      super(type, level);
   }
}
