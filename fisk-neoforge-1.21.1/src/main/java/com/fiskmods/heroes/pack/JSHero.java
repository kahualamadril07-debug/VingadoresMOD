package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.pack.accessor.JSDataManager;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.entity.attribute.AttributeProfile;
import com.fiskmods.heroes.common.entity.attribute.IAttributeProfile;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.SoundOverrides;
import com.fiskmods.heroes.common.hero.WeaponList;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.Tier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.pack.accessor.JSAttributeProfile;
import com.fiskmods.heroes.pack.accessor.JSItem;
import com.fiskmods.heroes.pack.accessor.JSModifier;
import com.fiskmods.heroes.pack.accessor.JSRule;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.fiskmods.heroes.pack.accessor.entity.JSPlayer;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.google.common.base.Preconditions;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonElement;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de JSHero (1.7.10): API JS de definição de herói em heropacks — lógica original integral;
 * engine JS/bindings reais na fase 5; tradução (StatCollector) → Component.
 */
public class JSHero {
   private String name;
   private String version;
   private String[] aliases;
   private Tier tier = Tier.T1;
   private boolean hidden;
   private final String[] armor = new String[4];
   private final List<String> powers = new ArrayList<>();
   private final List<String> equipment = new ArrayList<>();
   private final List<WeaponList.Candidate> primaryEquipment = new ArrayList<>();
   private final IAttributeProfile defaultAttributes = new AttributeProfile();
   private final Map<String, IAttributeProfile> attributes = new HashMap<>();
   final Map<String, DamageProfile> damageProfiles = new HashMap<>();
   private final Map<String, BiFunction<JSPlayer, JSDataManager, Boolean>> keyBindingFuncs = new HashMap<>();
   private final Map<String, Integer> keyBindings = new HashMap<>();
   private final Map<String, String> keyBindNames = new HashMap<>();
   private BiFunction<JSEntity, String, Boolean> hasProperty;
   private BiFunction<JSEntity, String, Boolean> hasPermission;
   private BiFunction<JSEntity, JSModifier, Boolean> isModifierEnabled;
   private BiFunction<JSEntity, String, Boolean> isKeyBindEnabled;
   private BiFunction<JSEntity, JSRule, Object> ruleValueModifier;
   private BiFunction<JSEntity, Boolean, Object> onToggleMask;
   private BiFunction<JSEntity, JSDataManager, Object> tickHandler;
   private Function<JSEntity, String> attributeProfile;
   private Function<JSEntity, String> damageProfile;
   private Function<JSEntity, Double> defaultScale;
   private Function<JSEntity, Integer> tierOverride;
   private final Map<String, Function<JSEntity, Object>> functions = new HashMap<>();
   private final Map<String, Set<String>> soundEventTriggers = new HashMap<>();
   private final Map<String, SoundOverrides> soundOverrides = new HashMap<>();

   public JSHero() {
   }

   // fiel: implement(path) — apenas escopo global (lógica no HeroPackHeroLoader)
   private void implement(String path) {
   }

   public void setName(String name) {
      this.name = name;
   }

   public void setVersion(String version) {
      this.version = version;
   }

   public void setAliases(String... aliases) {
      this.aliases = aliases;
   }

   public void setTier(int tier) {
      this.tier = this.parseTier(tier);
   }

   private Tier parseTier(int tier) {
      if (tier >= 1 && tier <= 10) {
         return Tier.get(tier);
      } else {
         throw new IllegalArgumentException(String.format("tier (%s) must not be lesser than 1 or greater than %s", tier, 10));
      }
   }

   @Deprecated
   public void setCosmic() {
      HeroPackEngine.warnWithPath("Deprecated method 'setCosmic()'")
         .setDetails("hero.setCosmic() has been replaced by\nfabricator recipes and the \"isCosmic\" tag");
   }

   public void hide() {
      this.hidden = true;
   }

   public void setHelmet(String name) {
      this.setArmor(name, 0);
   }

   public void setChestplate(String name) {
      this.setArmor(name, 1);
   }

   public void setLeggings(String name) {
      this.setArmor(name, 2);
   }

   public void setBoots(String name) {
      this.setArmor(name, 3);
   }

   private void setArmor(String name, int armorType) {
      if (name == null || name.isEmpty()) {
         throw new IllegalArgumentException("name cannot be left blank");
      }

      this.armor[armorType] = name;
   }

   public void addEquipment(String key) {
      this.equipment.add(key);
   }

   @Deprecated
   public void addEquipment(String id, int metadata, String nbt) {
      HeroPackEngine.warnWithPath("Deprecated method 'addEquipment(id, metadata, nbt)'")
         .setDetails("hero.addEquipment(id, metadata, nbt) has\nbeen replaced by hero.addEquipment(key)\n(key = \"domain:name@metadata{nbt}\")");
      this.addEquipment(id + "@" + metadata + nbt);
   }

   @Deprecated
   public void addEquipment(String id, int metadata) {
      HeroPackEngine.warnWithPath("Deprecated method 'addEquipment(id, metadata)'")
         .setDetails("hero.addEquipment(id, metadata) has\nbeen replaced by hero.addEquipment(key)\n(key = \"domain:name@metadata{nbt}\")");
      this.addEquipment(id + "@" + metadata);
   }

   @Deprecated
   public void addEquipment(String id, String nbt) {
      HeroPackEngine.warnWithPath("Deprecated method 'addEquipment(id, nbt)'")
         .setDetails("hero.addEquipment(id, nbt) has been\nreplaced by hero.addEquipment(key)\n(key = \"domain:name@metadata{nbt}\")");
      this.addEquipment(id + nbt);
   }

   public void addPrimaryEquipment(String key, boolean included, Function<JSItem, Boolean> pred) {
      this.addEquipment(key);
      this.primaryEquipment.add(new WeaponList.Candidate(FiskServerUtils.getStackFrom(key), included, t -> pred.apply(JSItem.wrap(t, null))));
   }

   public void addPrimaryEquipment(String key, boolean included) {
      this.addPrimaryEquipment(key, included, t -> true);
   }

   @Deprecated
   public void setPrimaryEquipment(String key) {
      HeroPackEngine.warnWithPath("Deprecated method 'setPrimaryEquipment(key)'")
         .setDetails("hero.setPrimaryEquipment(key) has been\nreplaced by hero.addPrimaryEquipment(key)\n(key = \"domain:name@metadata{nbt}\")");
      this.primaryEquipment.clear();
      this.addPrimaryEquipment(key, true);
   }

   public void addPowers(String... names) {
      this.powers.addAll(Arrays.asList(names));
   }

   public void addAttribute(String key, double value, int operator) {
      this.defaultAttributes.addAttribute(key, value, operator);
   }

   public void addKeyBind(String id, String name, int key) {
      this.keyBindings.put(id, key);
      this.keyBindNames.put(id, name);
   }

   public void addKeyBindFunc(String id, BiFunction<JSPlayer, JSDataManager, Boolean> func, String name, int key) {
      this.addKeyBind(id, name, key);
      this.keyBindingFuncs.put(id, func);
   }

   public void addAttributeProfile(String key, Function<JSAttributeProfile, Void> func) {
      AttributeProfile profile = new AttributeProfile();
      ((Function)Preconditions.checkNotNull(func)).apply(JSAttributeProfile.wrap(profile));
      this.attributes.put((String)Preconditions.checkNotNull(key), profile);
   }

   public void setAttributeProfile(Function<JSEntity, String> func) {
      this.attributeProfile = func;
   }

   public void addDamageProfile(String key, Object obj) {
      String s = String.valueOf(Preconditions.checkNotNull(obj)); // fiel: JsonHelper.fromJS — engine JS na fase 5

      try {
         JsonReader in = new JsonReader(new StringReader(s));

         try {
            DamageProfile profile = DamageProfile.read(in);
            this.damageProfiles.put((String)Preconditions.checkNotNull(key), profile);
         } finally {
            in.close();
         }
      } catch (IOException e) {
         throw new RuntimeException(String.format("Failed to read damage profile '%s'", key), e);
      }
   }

   public void setDamageProfile(Function<JSEntity, String> func) {
      this.damageProfile = func;
   }

   public void setHasProperty(BiFunction<JSEntity, String, Boolean> func) {
      this.hasProperty = func;
   }

   public void setHasPermission(BiFunction<JSEntity, String, Boolean> func) {
      this.hasPermission = func;
   }

   public void setModifierEnabled(BiFunction<JSEntity, JSModifier, Boolean> func) {
      this.isModifierEnabled = func;
   }

   public void setKeyBindEnabled(BiFunction<JSEntity, String, Boolean> func) {
      this.isKeyBindEnabled = func;
   }

   public void setOnToggleMask(BiFunction<JSEntity, Boolean, Object> func) {
      this.onToggleMask = func;
   }

   public void setDefaultScale(Function<JSEntity, Double> func) {
      this.defaultScale = func;
   }

   public void setDefaultScale(double scale) {
      this.setDefaultScale(entity -> scale);
   }

   public void setTierOverride(Function<JSEntity, Integer> func) {
      this.tierOverride = func;
   }

   public void setRuleValueModifier(BiFunction<JSEntity, JSRule, Object> func) {
      this.ruleValueModifier = func;
   }

   public void supplyFunction(String key, Function<JSEntity, Object> func) {
      this.functions.put(key, func);
   }

   public void supplyFunction(String key, Object obj) {
      this.supplyFunction(key, entity -> obj); // fiel: JsonHelper.elementFromJS — engine JS na fase 5
   }

   public void addSoundEvent(String trigger, String event) {
      this.soundEventTriggers.computeIfAbsent(trigger, k -> new HashSet<>()).add(event);
   }

   public void addSoundEvent(String trigger, String[] events) {
      this.soundEventTriggers.computeIfAbsent(trigger, k -> new HashSet<>()).addAll(Arrays.asList(events));
   }

   public void addSoundOverrides(String key, Object obj) {
      String s = String.valueOf(Preconditions.checkNotNull(obj)); // fiel: JsonHelper.fromJS — engine JS na fase 5

      try {
         JsonReader in = new JsonReader(new StringReader(s));

         try {
            SoundOverrides overrides = SoundOverrides.read(in);
            this.soundOverrides.put((String)Preconditions.checkNotNull(key), overrides);
         } finally {
            in.close();
         }
      } catch (IOException e) {
         throw new RuntimeException(String.format("Failed to read sound overrides '%s'", key), e);
      }
   }

   public void setTickHandler(BiFunction<JSEntity, JSDataManager, Object> tickhandler) {
      this.tickHandler = tickhandler;
   }

   /** fiel: HeroJS — herói concreto gerado a partir da definição JS (lógica original integral). */
   class HeroJS extends Hero {
      private final Map<String, Predicate<Player>> funcKeyMap;
      private final SoundDispatcher soundDispatcher;

      public HeroJS() {
         if (FiskServerUtils.nonNull(JSHero.this.armor) == null) {
            throw new IllegalArgumentException("Hero must specify at least one armor piece!");
         }

         this.funcKeyMap = ImmutableMap.copyOf(JSHero.this.keyBindingFuncs.entrySet().stream().collect(Collectors.toMap(Entry::getKey, this::keyValueMapper)));
         this.soundDispatcher = FiskHeroes.proxy.createSoundDispatcher(JSHero.this.soundEventTriggers);
         this.setEquipment(JSHero.this.equipment.toArray());
         this.weapons = new WeaponList(JSHero.this.primaryEquipment);
      }

      private Predicate<Player> keyValueMapper(Entry<String, BiFunction<JSPlayer, JSDataManager, Boolean>> e) {
         return t -> e.getValue().apply(JSPlayer.wrapPlayer(t), JSDataManager.INSTANCE);
      }

      @Override
      public void init() {
         for (int i = 0; i < JSHero.this.armor.length; i++) {
            if (JSHero.this.armor[i] != null) {
               this.setArmor(i, JSHero.this.armor[i]);
            }
         }

         JSHero.this.defaultAttributes.postInit(this, null);
         if (JSHero.this.attributeProfile != null) {
            JSHero.this.attributes.values().forEach(t -> t.postInit(this, JSHero.this.defaultAttributes));
         }

         JSHero.this.powers.forEach(this.powers::add);
      }

      @Override
      protected void postInit() {
         for (Entry<String, SoundOverrides> e : JSHero.this.soundOverrides.entrySet()) {
            e.getValue().suit.forEach((k, v) -> this.soundDispatcher.addTriggerOverride(e.getKey(), k, (Set<String>)v));

            for (Entry<SoundOverrides.ModifierTarget, Map<com.fiskmods.heroes.client.pack.json.sound.SoundTrigger, Set<String>>> e1 : ((Map<SoundOverrides.ModifierTarget, Map<com.fiskmods.heroes.client.pack.json.sound.SoundTrigger, Set<String>>>)(Map)e.getValue().powers).entrySet()) {
               if (e1.getKey().verify()) {
                  ModifierEntry entry = this.getModifierEntries().filter(e1.getKey()::matches).findFirst().orElse(null);
                  SoundDispatcher dispatcher;
                  if (entry != null && (dispatcher = entry.getDispatcher()) != null) {
                     e1.getValue().forEach((k, v) -> dispatcher.addTriggerOverride(e.getKey(), k, (Set<String>)v));
                  }
               }
            }
         }
      }

      @Override
      public SoundDispatcher getDispatcher() {
         return this.soundDispatcher;
      }

      @Override
      public String getLocalizedName() {
         return JSHero.this.name != null ? Component.translatable(JSHero.this.name).getString().trim() : super.getLocalizedName();
      }

      @Override
      public String[] getAliases() {
         return JSHero.this.aliases;
      }

      @Override
      public String getVersion() {
         return JSHero.this.version;
      }

      @Override
      public void onUpdate(LivingEntity entity, TickPhase phase) {
         if (JSHero.this.tickHandler != null && phase == TickPhase.END) {
            if (!HeroPackLoader.isReloading()) {
               JSHero.this.tickHandler.apply(JSEntity.wrap(entity), JSDataManager.INSTANCE);
            }
         }

         super.onUpdate(entity, phase);
      }

      @Override
      public Tier getTier() {
         return JSHero.this.tier;
      }

      @Override
      public int getKeyBinding(String name) {
         return JSHero.this.keyBindings.getOrDefault(name, 0);
      }

      @Override
      public boolean hasKeyBinding(int keycode) {
         return JSHero.this.keyBindings.containsValue(keycode);
      }

      @Override
      public Set<String> getKeyBindsMatching(int keycode) {
         return JSHero.this.keyBindings.entrySet().stream().filter(t -> t.getValue() == keycode).map(Entry::getKey).collect(Collectors.toSet());
      }

      @Override
      public Map<String, Predicate<Player>> getKeyBindFuncs() {
         return this.funcKeyMap;
      }

      @Override
      public void translateKeys(Map<String, String> mappings) {
         mappings.putAll(JSHero.this.keyBindNames);
      }

      @Override
      public String getKeyName(String key) {
         return JSHero.this.keyBindNames.getOrDefault(key, "Unknown");
      }

      @Override
      public boolean hasProperty(LivingEntity entity, Hero.Property property) {
         return JSHero.this.hasProperty != null
            && HeroPackLoader.loaded().get(() -> JSHero.this.hasProperty.apply(JSEntityLiving.wrap(entity), property.name())).orElse(false);
      }

      @Override
      public boolean hasPermission(LivingEntity entity, String permission) {
         return JSHero.this.hasPermission != null
            && HeroPackLoader.loaded().get(() -> JSHero.this.hasPermission.apply(JSEntityLiving.wrap(entity), permission)).orElse(false);
      }

      @Override
      public boolean isModifierEnabled(LivingEntity entity, ModifierEntry modifier) {
         return JSHero.this.isModifierEnabled == null
            || HeroPackLoader.loaded().get(() -> JSHero.this.isModifierEnabled.apply(JSEntityLiving.wrap(entity), JSModifier.wrap(modifier))).orElse(false);
      }

      @Override
      public boolean isKeyBindEnabled(LivingEntity entity, String keyBind) {
         return JSHero.this.isKeyBindEnabled == null
            || HeroPackLoader.loaded().get(() -> JSHero.this.isKeyBindEnabled.apply(JSEntityLiving.wrap(entity), keyBind)).orElse(false);
      }

      @Override
      public void onToggleMask(LivingEntity entity, boolean state) {
         if (JSHero.this.onToggleMask != null && !HeroPackLoader.isReloading()) {
            JSHero.this.onToggleMask.apply(JSEntityLiving.wrap(entity), state);
         }
      }

      @Override
      public <T> Object modifyRuleValue(LivingEntity entity, Rule<T> rule, T value) {
         return JSHero.this.ruleValueModifier == null
            ? value
            : HeroPackLoader.loaded().get(() -> (T)JSHero.this.ruleValueModifier.apply(JSEntityLiving.wrap(entity), JSRule.wrap(rule, value))).orElse(value);
      }

      @Override
      public float getDefaultScale(LivingEntity entity) {
         return JSHero.this.defaultScale == null
            ? 1.0F
            : HeroPackLoader.loaded().get(() -> JSHero.this.defaultScale.apply(JSEntityLiving.wrap(entity)).floatValue()).orElse(1.0F);
      }

      @Override
      public Object getFuncObject(LivingEntity entity, String key) {
         return JSHero.this.functions.containsKey(key)
            ? HeroPackLoader.loaded().get(() -> JSHero.this.functions.get(key).apply(JSEntityLiving.wrap(entity))).orElse(null)
            : null;
      }

      @Override
      public boolean isHidden() {
         return JSHero.this.hidden;
      }

      @Override
      public IAttributeProfile getAttributeProfile(LivingEntity entity, ItemStack stack) {
         return HeroPackLoader.loaded().get(() -> {
            IAttributeProfile profile = JSHero.this.defaultAttributes;
            Tier tier = this.getTier();
            if (entity != null && JSHero.this.tierOverride != null) {
               int i = JSHero.this.tierOverride.apply(JSEntityLiving.wrap(entity));
               tier = i == 0 ? null : JSHero.this.parseTier(i);
            }

            if (entity != null && JSHero.this.attributeProfile != null) {
               profile = JSHero.this.attributes.getOrDefault(JSHero.this.attributeProfile.apply(JSEntityLiving.wrap(entity)), profile);
            }

            return profile.supply(entity, stack, this, tier);
         }).orElse(JSHero.this.defaultAttributes);
      }

      @Override
      public DamageProfile getMeleeDamageProfile(LivingEntity entity) {
         return JSHero.this.damageProfiles.isEmpty()
            ? null
            : HeroPackLoader.loaded()
               .get(
                  () -> JSHero.this.damageProfile != null
                     ? JSHero.this.damageProfiles.get(JSHero.this.damageProfile.apply(JSEntityLiving.wrap(entity)))
                     : JSHero.this.damageProfiles.values().iterator().next()
               )
               .orElse(null);
      }
   }
}
