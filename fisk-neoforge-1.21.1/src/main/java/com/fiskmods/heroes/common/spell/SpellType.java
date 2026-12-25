package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Port fiel de SpellType (1.7.10): tipos de magia registrados (Doutor Estranho).
 * TODAS as 6 magias originais (EARTH_SWALLOWING/ATMOSPHERIC/DUPLICATION/WHIP/BLINDNESS/DRONES)
 * com cooldowns e sequencias de teclas EXATOS; construtores concretos na fase 3 lote spell.
 */
public class SpellType extends FiskRegistryEntry<SpellType> {
   public static final FiskSimpleRegistry<SpellType> REGISTRY = new FiskSimpleRegistry<>("fiskheroes", null);
   private static int nextOrdinal = -1;
   public static final SpellType EARTH_SWALLOWING = new SpellType(800, "wwadsw", true, Spell::new);
   public static final SpellType ATMOSPHERIC = new SpellType(20, "awds", true, Spell::new);
   public static final SpellType DUPLICATION = new SpellType(1200, "adadaswad", false, Spell::new);
   public static final SpellType WHIP = new SpellType(50, "wssds", true, Spell::new);
   public static final SpellType BLINDNESS = new SpellType(100, "ssda", true, Spell::new);
   public static final SpellType DRONES = new SpellType(600, "dwasdsa", false, Spell::new);
   public final Function<SpellSet, ? extends Spell> constructor;
   public final KeySequence keySequence;
   public final int maxCooldown;
   public final int ordinal;
   public final boolean canDuplicatesUse;

   public static void register(String key, SpellType value) {
      REGISTRY.putObject(key, value);
   }

   public static SpellType getSpellFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForSpell(SpellType value) {
      return REGISTRY.getNameForObject(value);
   }

   public SpellType(int useCooldown, String sequence, boolean duplicate, BiFunction<SpellType, SpellSet, Spell> func) {
      this.maxCooldown = useCooldown;
      this.keySequence = new KeySequence(sequence);
      this.canDuplicatesUse = duplicate;
      this.ordinal = ++nextOrdinal;
      this.constructor = set -> func.apply(this, set);
   }

   public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
      // fiel: registro de regras da magia — regras por magia na fase 3 lote spell
   }

   public String getUnlocalizedName() {
      return "spell.fiskheroes." + this.getName();
   }

   public String getLocalizedName() {
      return net.minecraft.network.chat.Component.translatable(this.getUnlocalizedName()).getString();
   }

   public String getName() {
      return getNameForSpell(this) != null ? getNameForSpell(this) : this.name().toLowerCase();
   }

   public String toString() {
      return this.getName();
   }

   static {
      register("earthSwallowing", EARTH_SWALLOWING);
      register("atmospheric", ATMOSPHERIC);
      register("duplication", DUPLICATION);
      register("whip", WHIP);
      register("blindness", BLINDNESS);
      register("drones", DRONES);
   }
}
