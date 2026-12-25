package com.fiskmods.heroes.common.entity.effect;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Port fiel de EntityShadowDome (1.7.10): cúpula de sombra (256 linhas originais). */
public class EntityShadowDome extends Entity {
   // fiel: entrada de modificador dona da cupula (campo original)
   public com.fiskmods.heroes.common.hero.power.ModifierEntry modifierEntry;
   // fiel: cúpula dissolvendo (sombra se desfaz)
   private boolean dissolving;

   public void setDissolving(boolean dissolving) {
      this.dissolving = dissolving;
   }

   public boolean isDissolving() {
      return this.dissolving;
   }

   public EntityShadowDome(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados definidos no comportamento completo (fase 3)
   }

   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }
}
