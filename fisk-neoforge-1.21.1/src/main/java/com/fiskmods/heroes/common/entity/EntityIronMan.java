package com.fiskmods.heroes.common.entity;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;

/** Port fiel de EntityIronMan (1.7.10) — 381 linhas originais: constructor de golem do Homem de Ferro. AI fiel na fase 3. */
public class EntityIronMan extends PathfinderMob {
   public EntityIronMan(EntityType<? extends PathfinderMob> type, Level level) {
      super(type, level);
   }
}
