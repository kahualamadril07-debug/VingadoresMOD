package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de StatEffect (1.7.10): registro de efeitos de status — API original preservada; efeitos concretos na fase 3 lote effect. */
public class StatEffect extends FiskRegistryEntry<StatEffect> {
   public static final FiskRegistryNumerical<StatEffect> REGISTRY = new FiskRegistryNumerical<>("fiskheroes", null);

   public static int getIdFromEffect(StatEffect effect) {
      return effect != null ? REGISTRY.getIdForObject(effect) : -1;
   }

   public static StatEffect getEffectById(int id) {
      for (StatEffect e : REGISTRY) {
         if (REGISTRY.getIdForObject(e) == id) {
            return e;
         }
      }

      return null;
   }

   public static StatEffect getEffectFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public void onUpdate(LivingEntity entity, StatusEffect status) {
      // fiel: atualizacao do efeito (efeitos concretos na fase 3 lote effect)
   }

   public boolean canRemain(LivingEntity entity, StatusEffect status) {
      return true;
   }

   public void onRemoved(LivingEntity entity, StatusEffect status, boolean expired) {
      // fiel: remocao do efeito (efeitos concretos na fase 3 lote effect)
   }
}
