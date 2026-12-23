package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.entity.projectile.EntityBatarang;
import com.fiskmods.heroes.common.entity.projectile.EntityFreezeGrenade;
import com.fiskmods.heroes.common.entity.projectile.EntityImpactWeb;
import com.fiskmods.heroes.common.entity.projectile.EntityRapidWeb;
import com.fiskmods.heroes.common.entity.projectile.EntityRicochetWeb;
import com.fiskmods.heroes.common.entity.projectile.EntitySmokePellet;
import com.fiskmods.heroes.common.entity.projectile.EntityStickyWeb;
import com.fiskmods.heroes.common.entity.projectile.EntityThrowingStar;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.resources.language.I18n;

public class EquipmentType extends FiskRegistryEntry<EquipmentType> {
   public static final FiskSimpleRegistry<EquipmentType> REGISTRY = new FiskSimpleRegistry<>("fiskheroes", null);
   private static int nextOrdinal = 0;
   public static final EquipmentType FISTS = new EquipmentType();
   public static final EquipmentType BATARANG = new EquipmentProjectile.Type(3, 40, EntityBatarang::new, DamageProfiles.BATARANG);
   public static final EquipmentType FREEZE_GRENADE = new EquipmentProjectile.Type(1, 400, EntityFreezeGrenade::new, DamageProfiles.FREEZE_GRENADE);
   public static final EquipmentType SMOKE_PELLET = new EquipmentType(2, 400, EquipmentThrowable.create(EntitySmokePellet::new));
   public static final EquipmentType THROWING_STAR = new EquipmentProjectile.Type(2, 60, EntityThrowingStar::new, DamageProfiles.THROWING_STARS);
   public static final EquipmentType GRENADE = new EquipmentGrenade.Type(1, 400);
   public static final EquipmentType STICKY_WEB = new EquipmentStickyWeb.Type(6, 100, EntityStickyWeb::new);
   public static final EquipmentType IMPACT_WEB = new EquipmentProjectileWeb.Type(6, 100, EntityImpactWeb::new, DamageProfiles.IMPACT_WEB);
   public static final EquipmentType RAPID_WEBS = new EquipmentRapidWebs.Type(6, 100, EntityRapidWeb::new, DamageProfiles.IMPACT_WEB);
   public static final EquipmentType RICOCHET_WEB = new EquipmentProjectileWeb.Type(6, 100, EntityRicochetWeb::new, DamageProfiles.IMPACT_WEB);
   public final Function<EquipmentSet, ? extends Equipment> constructor;
   private final Equipment defaultEntry;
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
      this.constructor = t -> func.apply(this, t);
      this.ordinal = ++nextOrdinal;
      EquipmentSet.ALL.add(this.defaultEntry = this.constructor.apply(EquipmentSet.ALL));
   }

   public EquipmentType() {
      this.maxCooldown = 0;
      this.maxUses = 0;
      this.ordinal = 0;
      this.defaultEntry = new Equipment(this, EquipmentSet.ALL);
      this.constructor = t -> this.defaultEntry;
   }

   public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
      factory.apply(key.add("cooldown"), true);
      factory.apply(key.add("uses"), true);
   }

   public boolean canUse() {
      return this != FISTS;
   }

   public Equipment getDefault() {
      return this.defaultEntry;
   }

   public String getUnlocalizedName() {
      return "equipment." + this.getName().replace(':', '.');
   }

   @SideOnly(Side.CLIENT)
   public String getLocalizedName() {
      return Language.translateToLocal(this.getUnlocalizedName() + ".name");
   }

   public String getName() {
      return this.delegate.name();
   }

   @Override
   public String toString() {
      return "Equipment[" + this.getName() + "]";
   }

   static {
      REGISTRY.registerAll(EquipmentType.class, EquipmentType.class);
   }
}
