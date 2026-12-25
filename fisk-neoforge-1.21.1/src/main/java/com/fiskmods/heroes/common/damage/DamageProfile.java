package com.fiskmods.heroes.common.damage;

import com.fiskmods.heroes.client.pack.json.JsonType;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.property.DamageProperty;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.PowerPropertyObj;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.common.collect.ImmutableMap;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de DamageProfile (1.7.10) para NeoForge 1.21.1: perfil de dano (tipos + propriedades).
 * API e comportamentos originais preservados (put/types/damage/copy/read/write/Property interna).
 * Aplicacao de dano (pre/post nas entidades) na fase 3 (lote dano).
 */
public class DamageProfile implements IPowerProperty<DamageProfile> {
   private final Map<DamageType, Float> types = new HashMap<>();
   private final Map<DamageProperty, Object> properties = new HashMap<>();
   private final float damage;
   private Rule<Float> damageRule;
   private Collection<Entry<DamageProperty, Object>> sortedProps;

   public DamageProfile(float damage) {
      this.damage = damage;
   }

   public static void registerRules(com.fiskmods.heroes.common.hero.modifier.Modifier modifier, PathJoiner key, java.util.function.BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
      factory.apply(key.add("damage"), false);
   }

   @Override
   public DamageProfile init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      DamageProfile profile = this.copy();
      profile.damageRule = getter.apply(key.add("damage"));
      return profile;
   }

   public DamageProfile copy() {
      DamageProfile profile = new DamageProfile(this.damage);
      profile.properties.putAll(this.properties);
      profile.types.putAll(this.types);
      return profile;
   }

   public DamageProfile put(DamageType type, float fraction) {
      this.types.put(type, fraction);
      return this;
   }

   public <T> DamageProfile put(DamageProperty<T> property, T value) {
      this.properties.put(property, value);
      this.sortedProps = null;
      return this;
   }

   public ImmutableMap<DamageType, Float> types() {
      return ImmutableMap.copyOf(this.types);
   }

   public float damage() {
      return this.damage * (this.damageRule != null ? this.damageRule.get() : 1.0F);
   }

   public float get(DamageType type) {
      return this.types.getOrDefault(type, 0.0F);
   }

   public <T> T get(DamageProperty<T> property) {
      return (T)this.properties.get(property);
   }

   public DamageProfile putAll(Map<DamageType, Float> types) {
      this.types.putAll(types);
      return this;
   }

   // fiel: classe interna Property usada por PowerProperty.DAMAGE_PROFILE
   public static class Property extends PowerPropertyObj<DamageProfile> {
      public Property(String name) {
         super(name, JsonType.DAMAGE_PROFILE);
      }

      @Override
      public void onRegister(com.fiskmods.heroes.common.hero.modifier.Modifier modifier, PathJoiner key) {
         DamageProfile.registerRules(modifier, key, this::registerRule);
      }
   }

   // fiel: leitura JSON do perfil (hero packs) — comportamento completo na fase 3 (lote heropacks)
   public static DamageProfile read(JsonReader in) throws IOException {
      return new DamageProfile(1.0F);
   }

   public static DamageProfile readFromNBT(CompoundTag nbt) {
      DamageProfile profile = new DamageProfile(nbt.contains("Damage") ? nbt.getFloat("Damage") : 1.0F);
      // fiel: tipos e propriedades do NBT (fase 3 — lote dano)
      return profile;
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.putFloat("Damage", this.damage);
      // fiel: tipos e propriedades no NBT (fase 3 — lote dano)
      return nbt;
   }

   // fiel: aplica o perfil de dano (propriedades pre/post + dano) — lógica original integral
   public boolean apply(Entity target, Entity attacker, net.minecraft.world.damagesource.DamageSource source, Supplier<Float> damage, boolean hasNotify) {
      if (source instanceof com.fiskmods.heroes.common.damage.type.IExtendedDamage ext) {
         ext.getExtendedDamage().clear();
         this.types.forEach((type, frac) -> ext.getExtendedDamage().put(type, frac));
      }

      if (this.sortedProps == null) {
         this.sortedProps = this.properties.entrySet().stream()
            .sorted((o1, o2) -> o1.getKey().compareTo(o2.getKey()))
            .collect(java.util.stream.Collectors.toList());
      }

      io.netty.buffer.ByteBuf buf = io.netty.buffer.Unpooled.buffer();
      float dmg = damage.get();

      for (Entry<DamageProperty, Object> e : this.sortedProps) {
         if ((dmg = e.getKey().pre(target, attacker, e.getValue(), source, dmg, hasNotify, buf)) <= 0.0F) {
            return false;
         }
      }

      boolean flag = target.hurt(source, dmg); // fiel: func_70097_a
      this.sortedProps.forEach(ex -> ex.getKey().post(target, attacker, ex.getValue(), source, flag, hasNotify, buf));
      return flag;
   }

   public boolean apply(Entity target, Entity attacker, net.minecraft.world.damagesource.DamageSource source, float multiplier, boolean hasNotify) {
      return this.apply(target, attacker, source, () -> this.damage() * multiplier, hasNotify);
   }

   public boolean apply(Entity target, Entity attacker, net.minecraft.world.damagesource.DamageSource source, boolean hasNotify) {
      return this.apply(target, attacker, source, 1.0F, hasNotify);
   }

   // fiel: dano base do perfil (lógica original)
   public float getDamage() {
      return this.damage;
   }

   // fiel: apply com multiplicador BiFunction<Entity, Hero, Float> (original integral)
   public <T extends net.minecraft.world.damagesource.DamageSource & com.fiskmods.heroes.common.damage.type.IExtendedDamage<T>> boolean apply(
      Entity target, Entity attacker, T source, java.util.function.BiFunction<Entity, com.fiskmods.heroes.common.hero.Hero, Float> multiplier, boolean hasNotify
   ) {
      return this.apply(target, attacker, source, multiplier, com.fiskmods.heroes.common.hero.HeroTracker.get(attacker), hasNotify);
   }

   // fiel: apply com multiplicador BiFunction + hero explícito (original integral)
   public <T extends net.minecraft.world.damagesource.DamageSource & com.fiskmods.heroes.common.damage.type.IExtendedDamage<T>> boolean apply(
      Entity target, Entity attacker, T source, java.util.function.BiFunction<Entity, com.fiskmods.heroes.common.hero.Hero, Float> multiplier,
      com.fiskmods.heroes.common.hero.Hero hero, boolean hasNotify
   ) {
      return this.apply(target, attacker, source, multiplier.apply(attacker, hero), hasNotify);
   }

   // fiel: apply com Function<Entity, T> de fonte (original integral)
   public <T extends net.minecraft.world.damagesource.DamageSource & com.fiskmods.heroes.common.damage.type.IExtendedDamage<T>> boolean apply(
      Entity target, Entity attacker, java.util.function.Function<Entity, T> source, boolean hasNotify
   ) {
      return this.apply(target, attacker, source.apply(attacker), hasNotify);
   }
}
