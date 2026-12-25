package com.fiskmods.heroes.common.damage.type;

import com.fiskmods.heroes.common.damage.type.DamageType;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.damagesource.DamageSource;

/**
 * Port fiel de ExtendedDamage (1.7.10): dano estendido com tipos + flags indirect/melee — lógica original integral.
 * Flags vanilla de DamageSource que viraram tags 1.21.1 (bypassesArmor/absolute/bypassesInvulnerability/creative)
 * são carregadas aqui para preservar o comportamento dos setters originais (setDamageBypassesArmor etc);
 * aplicação real via damage_types datapack na fase 7.
 */
public class ExtendedDamage {
   private final Map<DamageType, Float> map = new HashMap<>();
   private boolean indirect;
   private boolean melee;
   private boolean bypassesArmor;
   private boolean absolute;
   private boolean bypassesInvulnerability;
   private boolean creative;

   public ExtendedDamage() {
   }

   public Set<DamageType> getDamageTypes() {
      return this.map.keySet();
   }

   public boolean contains(DamageType type) {
      return this.map.containsKey(type);
   }

   public void clear() {
      this.map.clear();
   }

   public void put(DamageType type, float fraction) {
      this.map.put(type, fraction);
   }

   public float get(DamageType type) {
      return this.map.getOrDefault(type, 0.0F);
   }

   public void setIndirect() {
      this.indirect = true;
   }

   public boolean isIndirect() {
      return this.indirect;
   }

   public void setMelee() {
      this.melee = true;
   }

   public boolean isMelee() {
      return this.melee;
   }

   // fiel-adaptado: flags vanilla 1.7.10 de DamageSource — carregadas no ExtendedDamage (tags na fase 7)
   public void setDamageBypassesArmor() {
      this.bypassesArmor = true;
   }

   public boolean isDamageBypassesArmor() {
      return this.bypassesArmor;
   }

   public void setDamageIsAbsolute() {
      this.absolute = true;
   }

   public boolean isDamageAbsolute() {
      return this.absolute;
   }

   public void setDamageBypassesInvulnerability() {
      this.bypassesInvulnerability = true;
   }

   public boolean isDamageBypassesInvulnerability() {
      return this.bypassesInvulnerability;
   }

   public void setDamageAllowedInCreativeMode() {
      this.creative = true;
   }

   public boolean isDamageAllowedInCreativeMode() {
      return this.creative;
   }

   public static boolean isIndirect(DamageSource source) {
      return source instanceof IExtendedDamage && ((IExtendedDamage<?>)source).isIndirect();
   }

   public static boolean isMelee(DamageSource source) {
      return source instanceof IExtendedDamage && ((IExtendedDamage<?>)source).isMelee();
   }

   public static ExtendedDamage get(DamageSource source) {
      return source instanceof IExtendedDamage ? ((IExtendedDamage<?>)source).getExtendedDamage() : null;
   }
}
