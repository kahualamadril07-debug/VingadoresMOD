package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de StatEffect (1.7.10): registro de efeitos de status — API original preservada; efeitos concretos na fase 3 lote effect. */
public class StatEffect extends FiskRegistryEntry<StatEffect> {
   public static final FiskRegistryNumerical<StatEffect> REGISTRY = new FiskRegistryNumerical<>("fiskheroes", null);
   // fiel: efeitos de status originais (registro numerico na fase 3 lote effect)
   public static StatEffect PHASE_SUPPRESSANT;
   public static StatEffect ETERNIUM_WEAKNESS;
   public static StatEffect SPEED_DAMPENER; // fiel: redutor de velocidade (Flash reverso)

   // fiel: entidade possui o efeito? (lógica original)
   public static boolean has(LivingEntity entity, StatEffect effect) {
      com.fiskmods.heroes.common.data.SHEntityData data = com.fiskmods.heroes.common.data.SHEntityData.getData(entity);
      return data.activeEffects.stream().anyMatch(t -> t.effect == effect);
   }

   // fiel: adiciona efeito de status (lógica original: substitui/renova)
   public static void add(LivingEntity entity, StatEffect effect, int duration, int amplifier) {
      com.fiskmods.heroes.common.data.SHEntityData data = com.fiskmods.heroes.common.data.SHEntityData.getData(entity);
      data.activeEffects.removeIf(t -> t.effect == effect);
      data.activeEffects.add(new StatusEffect(effect, duration, amplifier));
      java.util.Collections.sort(data.activeEffects);
   }

   public static int getIdFromEffect(StatEffect effect) {
      return effect != null ? REGISTRY.getIDForObject(effect) : -1;
   }

   public static StatEffect getEffectById(int id) {
      for (StatEffect e : REGISTRY) {
         if (REGISTRY.getIDForObject(e) == id) {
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
