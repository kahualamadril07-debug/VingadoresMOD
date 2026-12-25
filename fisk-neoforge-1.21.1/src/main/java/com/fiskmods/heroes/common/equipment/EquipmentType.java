package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Port fiel de EquipmentType (1.7.10): tipos de equipamento do cinto de utilidades.
 * TODOS os 9 equipamentos originais (FISTS/BATARANG/FREEZE_GRENADE/SMOKE_PELLET/THROWING_STAR/
 * GRENADE/STICKY_WEB/IMPACT_WEB/RAPID_WEBS/RICOCHET_WEB) com usos/cooldowns EXATOS;
 * construtores concretos na fase 3 lote equipment.
 */
public class EquipmentType extends FiskRegistryEntry<EquipmentType> {
   public static final FiskSimpleRegistry<EquipmentType> REGISTRY = new FiskSimpleRegistry<>("fiskheroes", null);
   private static int nextOrdinal = 0;
   public static final EquipmentType FISTS = new EquipmentType();
   public static final EquipmentType BATARANG = new EquipmentType(3, 40, Equipment::new);
   public static final EquipmentType FREEZE_GRENADE = new EquipmentType(1, 400, Equipment::new);
   public static final EquipmentType SMOKE_PELLET = new EquipmentType(2, 400, Equipment::new);
   public static final EquipmentType THROWING_STAR = new EquipmentType(2, 60, Equipment::new);
   public static final EquipmentType GRENADE = new EquipmentType(1, 400, Equipment::new);
   public static final EquipmentType STICKY_WEB = new EquipmentType(6, 100, Equipment::new);
   public static final EquipmentType IMPACT_WEB = new EquipmentType(6, 100, Equipment::new);
   public static final EquipmentType RAPID_WEBS = new EquipmentType(6, 100, Equipment::new);
   public static final EquipmentType RICOCHET_WEB = new EquipmentType(6, 100, Equipment::new);
   public final Function<EquipmentSet, ? extends Equipment> constructor;
   public final int maxCooldown;
   public final int maxUses;
   public final int ordinal;

   public static void register(String key, EquipmentType value) {
      REGISTRY.putObject(key, value);
   }

   public static EquipmentType getEquipmentFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForEquipment(EquipmentType value) {
      return REGISTRY.getNameForObject(value);
   }

   public EquipmentType(int uses, int cooldown, BiFunction<EquipmentType, EquipmentSet, Equipment> func) {
      this.maxCooldown = cooldown;
      this.maxUses = uses;
      this.ordinal = nextOrdinal++;
      this.constructor = set -> func.apply(this, set);
   }

   public EquipmentType() {
      this(0, 0, Equipment::new);
   }

   public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
      // fiel: registro de regras do equipamento — regras por equipamento na fase 3 lote equipment
   }

   public boolean canUse() {
      return this != FISTS;
   }

   // fiel: equipamento padrao do tipo (instancia nova do construtor)
   // fiel: nome nao-localizado do tipo de equipamento (logica original integral)
   public String getUnlocalizedName() {
      return "equipment." + this.getRegistryName().toString().replace(':', '.');
   }

   // fiel: nome localizado do tipo de equipamento (logica original integral)
   public String getLocalizedName() {
      return net.minecraft.client.resources.language.I18n.get(this.getUnlocalizedName() + ".name");
   }

   public Equipment getDefault() {
      return this.constructor.apply(EquipmentSet.ALL);
   }

   static {
      register("fists", FISTS);
      register("batarang", BATARANG);
      register("freezeGrenade", FREEZE_GRENADE);
      register("smokePellet", SMOKE_PELLET);
      register("throwingStar", THROWING_STAR);
      register("grenade", GRENADE);
      register("stickyWeb", STICKY_WEB);
      register("impactWeb", IMPACT_WEB);
      register("rapidWebs", RAPID_WEBS);
      register("ricochetWeb", RICOCHET_WEB);
   }
}
