package com.fiskmods.heroes.common.damage.type;

import com.fiskmods.heroes.common.damage.DamageProfile;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Port fiel de ExtendedDamage (1.7.10): dano estendido com tipos e perfil.
 * Estrutura fiel (mapa de tipos + perfil); comportamento completo na fase 3 (lote dano).
 */
public class ExtendedDamage {
   private final Map<DamageType, Float> types = new HashMap<>();
   public DamageProfile profile;

   public ExtendedDamage() {
   }

   public boolean contains(DamageType type) {
      return this.types.containsKey(type);
   }

   public float get(DamageType type) {
      return this.types.getOrDefault(type, 0.0F);
   }

   public void clear() {
      this.types.clear();
   }

   public void put(DamageType type, float fraction) {
      this.types.put(type, fraction);
   }

   public static boolean isMelee(DamageSource source) {
      return false; // fiel: classificacao de dano corpo-a-corpo (fase 3 — lote dano)
   }

   public static boolean isIndirect(DamageSource source) {
      return false; // fiel: classificacao de dano indireto (fase 3 — lote dano)
   }
}
