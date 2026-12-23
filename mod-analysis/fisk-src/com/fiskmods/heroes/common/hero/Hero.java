package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.client.keybinds.SHKeyBinds;
import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.IAttributeProfile;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierMetalSkin;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.common.hero.power.PowerContainer;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.predicate.DataPredicate;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SaveHelper;
import com.google.common.collect.ImmutableCollection;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.ImmutableList.Builder;
import com.google.gson.JsonElement;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.function.IntConsumer;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

public abstract class Hero implements Comparable<Hero>, Predicate<Entity>, SaveHelper.ISerializableObject<Hero>, IDispatchTarget<Hero> {
   private static final Comparator<Hero> COMPARATOR = Comparator.comparing(Hero::getLocalizedName)
      .thenComparing(Hero::getName)
      .thenComparing(Hero::getVersionSafe);
   public static final Comparator<Hero> COMPARING_TIER = Comparator.comparing(Hero::getTier).thenComparing(COMPARATOR);
   public static final HeroRegistry REGISTRY = new HeroRegistry();
   private ImmutableMap<Integer, HeroIteration> iterations;
   private ImmutableMap<String, HeroIteration> iterationKeyMap;
   private ResourceLocation registryName = null;
   private HeroIteration defaultIteration;
   private ImmutableList<ItemStack> equipment;
   protected WeaponList weapons;
   private AugmentSet augmentSet = new AugmentSet(null);
   private FabricatorRecipe fabricatorRecipe;
   protected PowerContainer powers = new PowerContainer();
   private byte armorSignature;
   private int armorCount;

   public Hero() {
   }

   public static Hero getHeroFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForHero(Hero value) {
      return REGISTRY.getNameForObject(value);
   }

   final void register(ResourceLocation id, Map<String, HeroIteration.Candidate> map) {
      if (this.registryName == null) {
         this.registryName = id;
         Map idMap = new HashMap();
         Map keyMap = new HashMap();
         idMap.put(-1, this.defaultIteration = new HeroIteration(this, -1, null, map != null ? map.get("$DEFAULT") : null));
         if (map != null) {
            for (Entry<String, HeroIteration.Candidate> e : map.entrySet()) {
               if (!e.getKey().equals("$DEFAULT")) {
                  HeroIteration iter = new HeroIteration(this, idMap.size() - 1, e.getKey(), e.getValue());
                  idMap.put(iter.id, iter);
                  if (iter.key != null) {
                     keyMap.put(iter.key, iter);
                  }
               }
            }
         }

         this.iterations = ImmutableMap.copyOf(idMap);
         this.iterationKeyMap = ImmutableMap.copyOf(keyMap);
         this.init();
         HeroPackEngine.getNavigator().push(id.toString());
         this.powers.bake();
         HeroPackEngine.getNavigator().back();
         this.postInit();
      }
   }

   public final ResourceLocation getRegistryName() {
      return this.registryName;
   }

   public final String getName() {
      return String.valueOf(this.registryName);
   }

   public final String getDomain() {
      return this.registryName.func_110624_b();
   }

   protected final void setHelmet(String armorType) {
      this.setArmor(0, armorType);
   }

   protected final void setChestplate(String armorType) {
      this.setArmor(1, armorType);
   }

   protected final void setLeggings(String armorType) {
      this.setArmor(2, armorType);
   }

   protected final void setBoots(String armorType) {
      this.setArmor(3, armorType);
   }

   protected final void setArmor(int slot, String armorType) {
      if (this.getItem(slot).register(this, armorType)) {
         this.armorSignature = (byte)(this.armorSignature | 1 << slot);
         this.armorCount++;
      }
   }

   public ItemHeroArmor getItem(int slot) {
      return ModItems.heroArmor[slot];
   }

   public final boolean hasPieceOfSet(int slot) {
      int i = 1 << slot;
      return (this.armorSignature & i) == i;
   }

   public final int getFirstPieceOfSet() {
      for (int i = 0; i < 4; i++) {
         if (this.hasPieceOfSet(i)) {
            return i;
         }
      }

      return -1;
   }

   public final int getCorePieceOfSet() {
      return this.hasPieceOfSet(1) ? 1 : this.getFirstPieceOfSet();
   }

   public final int getPiecesToSet() {
      return this.armorCount;
   }

   public final byte getArmorSignature() {
      return this.armorSignature;
   }

   protected final void setAugmentSet(AugmentSet set) {
      this.augmentSet = set;
   }

   public AugmentSet getAugmentSet() {
      return this.augmentSet;
   }

   protected final void setRecipe(FabricatorRecipe recipe) {
      this.fabricatorRecipe = recipe;
   }

   public FabricatorRecipe getRecipe() {
      return this.fabricatorRecipe;
   }

   protected abstract void init();

   protected void postInit() {
   }

   public abstract Tier getTier();

   public abstract int getKeyBinding(String var1);

   public abstract boolean hasKeyBinding(int var1);

   public abstract Set<String> getKeyBindsMatching(int var1);

   public abstract Map<String, Predicate<EntityPlayer>> getKeyBindFuncs();

   public abstract void translateKeys(Map<String, String> var1);

   public abstract String getKeyName(String var1);

   @SideOnly(Side.CLIENT)
   public final KeyBinding getKey(String key) {
      int i = this.getKeyBinding(key);
      return i == -1 ? Minecraft.func_71410_x().field_71474_y.field_74312_F : SHKeyBinds.get(i);
   }

   @SideOnly(Side.CLIENT)
   public final KeyBinding getKey(EntityLivingBase entity, String key) {
      return this.isKeyBindEnabled(entity, key) ? this.getKey(key) : null;
   }

   @SideOnly(Side.CLIENT)
   public final boolean isKeyPressed(EntityLivingBase entity, String key) {
      KeyBinding keybind = this.getKey(entity, key);
      return keybind != null && keybind.func_151470_d();
   }

   @Override
   public final DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.SUIT;
   }

   @Override
   public final void dispatchToBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, getNameForHero(this));
   }

   public final void dispatchSound(EntityLivingBase entity, SoundTrigger trigger, Modifier modifier) {
      if (entity.field_70170_p.field_72995_K) {
         this.getEnabledModifiers(entity, modifier).forEach(t -> t.dispatchSoundAtEntity(entity, trigger));
      }
   }

   public final void dispatchSound(EntityLivingBase entity, SoundTrigger trigger, Modifier... modifiers) {
      if (entity.field_70170_p.field_72995_K) {
         List<Modifier> list = Arrays.asList(modifiers);
         this.getModifierEntries()
            .filter(t -> list.contains(t.modifier) && this.isModifierEnabled(entity, t))
            .forEach(t -> t.dispatchSoundAtEntity(entity, trigger));
      }
   }

   public String[] getAliases() {
      return null;
   }

   public String getVersion() {
      return null;
   }

   public final String getVersionSafe() {
      return String.valueOf(this.getVersion());
   }

   public String getUnlocalizedName() {
      return "hero." + this.getName().replace(':', '.');
   }

   public String getLocalizedName() {
      return StatCollector.func_74838_a(this.getUnlocalizedName() + ".name").trim().replace("\\u00f1", "\u00f1");
   }

   public void onUpdate(EntityLivingBase entity, Phase phase) {
      this.powers.updateModifiers(entity, this, phase);
      ModifierMetalSkin.onUpdateGlobal(entity, this, phase);
   }

   public void onRemoved(EntityLivingBase entity) {
      this.getModifierEntries().forEach(t -> t.modifier.onRemoved(entity, this, t));
   }

   public IntConsumer onScrollWheel(EntityPlayer player) {
      for (ModifierEntry entry : this.getEnabledModifiers(player)) {
         IntConsumer c = entry.modifier.onScrollWheel(player, this, entry);
         if (c != null) {
            return c;
         }
      }

      return null;
   }

   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, DamageSource source, float amount) {
      for (ModifierEntry entry : this.getEnabledModifiers(entity)) {
         if (!entry.modifier.canTakeDamage(entity, attacker, this, entry, source, amount)) {
            return false;
         }
      }

      return true;
   }

   public float damageTaken(EntityLivingBase entity, EntityLivingBase attacker, DamageSource source, float amount, float originalAmount) {
      for (ModifierEntry entry : this.getEnabledModifiers(entity)) {
         amount = entry.modifier.damageTaken(entity, attacker, this, entry, source, amount, originalAmount);
      }

      return amount;
   }

   public float damageDealt(EntityLivingBase entity, EntityLivingBase target, DamageSource source, float amount, float originalAmount) {
      for (ModifierEntry entry : this.getEnabledModifiers(entity)) {
         amount = entry.modifier.damageDealt(entity, target, this, entry, source, amount, originalAmount);
      }

      return amount;
   }

   public float damageReduction(EntityLivingBase entity, DamageSource source, float reduction) {
      for (ModifierEntry entry : this.getEnabledModifiers(entity)) {
         reduction = entry.modifier.damageReduction(entity, this, entry, source, reduction);
      }

      return reduction;
   }

   public final ImmutableCollection<HeroIteration> getIterations() {
      return this.iterations.values();
   }

   public final HeroIteration getIteration(int id) {
      return (HeroIteration)this.iterations.getOrDefault(id, this.defaultIteration);
   }

   public final HeroIteration getIteration(String key) {
      return (HeroIteration)this.iterationKeyMap.getOrDefault(key, this.defaultIteration);
   }

   public final HeroIteration getDefault() {
      return this.defaultIteration;
   }

   protected final void setEquipment(Object... objects) {
      if (this.equipment == null) {
         Builder<ItemStack> builder = ImmutableList.builder();

         for (Object obj : objects) {
            ItemStack stack = FiskServerUtils.getStackFrom(obj);
            if (stack != null) {
               builder.add(stack);
            }
         }

         this.equipment = builder.build();
      }
   }

   public final ImmutableList<ItemStack> getEquipmentStacks() {
      return this.equipment;
   }

   public final WeaponList getWeaponStacks() {
      return this.weapons;
   }

   public final boolean isValidWeapon(ItemStack stack) {
      return this.getWeaponStacks().indexOf(stack) > -1;
   }

   public final ImmutableSet<Power> getPowers() {
      return this.powers.getPowers();
   }

   public final ImmutableSet<Modifier> getModifiers() {
      return this.powers.getModifiers();
   }

   public final Stream<ModifierEntry> getModifierEntries() {
      return this.powers.stream().flatMap(t -> t.entries().stream());
   }

   public final List<ModifierEntry> getEnabledModifiers(EntityLivingBase entity) {
      return this.getModifierEntries().filter(t -> this.isModifierEnabled(entity, t)).collect(Collectors.toList());
   }

   public final Stream<ModifierEntry> getEnabledModifiers(EntityLivingBase entity, Modifier modifier, Predicate<ModifierEntry> p) {
      return this.getModifierEntries().filter(t -> t.modifier == modifier && this.isModifierEnabled(entity, t) && p.test(t));
   }

   public final Stream<ModifierEntry> getEnabledModifiers(EntityLivingBase entity, Modifier modifier) {
      return this.getEnabledModifiers(entity, modifier, t -> true);
   }

   public final ModifierEntry getEnabledModifier(EntityLivingBase entity, Modifier modifier, Predicate<ModifierEntry> p) {
      return this.getEnabledModifiers(entity, modifier, p).findFirst().orElse(null);
   }

   public final ModifierEntry getEnabledModifier(EntityLivingBase entity, Modifier modifier) {
      return this.getEnabledModifiers(entity, modifier).findFirst().orElse(null);
   }

   public final boolean hasEnabledModifier(EntityLivingBase entity, Modifier modifier) {
      return this.getModifierEntries().anyMatch(t -> t.modifier == modifier && this.isModifierEnabled(entity, t));
   }

   public final boolean hasActiveModifier(EntityLivingBase entity, Modifier modifier) {
      return this.hasEnabledModifier(entity, modifier) && modifier.isActive(entity);
   }

   public IAttributeProfile getAttributeProfile(EntityLivingBase entity, ItemStack stack) {
      return IAttributeProfile.EMPTY;
   }

   public IAttributeProfile getAttributeProfile(EntityLivingBase entity) {
      return this.getAttributeProfile(entity, null);
   }

   public IAttributeProfile getAttributeProfile(ItemStack stack) {
      return this.getAttributeProfile(null, stack);
   }

   public DamageProfile getMeleeDamageProfile(EntityLivingBase entity) {
      return null;
   }

   public boolean hasProperty(EntityLivingBase entity, Hero.Property property) {
      return false;
   }

   public boolean hasPermission(EntityLivingBase entity, String permission) {
      return false;
   }

   public boolean isModifierEnabled(EntityLivingBase entity, ModifierEntry modifier) {
      return true;
   }

   public boolean isKeyBindEnabled(EntityLivingBase entity, String keyBind) {
      return true;
   }

   public void onToggleMask(EntityLivingBase entity, boolean state) {
   }

   public <T> Object modifyRuleValue(EntityLivingBase entity, Rule<T> rule, T value) {
      return value;
   }

   public float getDefaultScale(EntityLivingBase entity) {
      return 1.0F;
   }

   public Object getFuncObject(EntityLivingBase entity, String key) {
      return null;
   }

   public final boolean getFuncBoolean(EntityLivingBase entity, String key, boolean defaultVal) {
      return this.getFunc(entity, key, Boolean.class, defaultVal);
   }

   public final float getFuncFloat(EntityLivingBase entity, String key, float defaultVal) {
      return this.getFunc(entity, key, Number.class, defaultVal).floatValue();
   }

   public final int getFuncInt(EntityLivingBase entity, String key, int defaultVal) {
      return this.getFunc(entity, key, Number.class, defaultVal).intValue();
   }

   public final String getFuncString(EntityLivingBase entity, String key, String defaultVal) {
      return this.getFunc(entity, key, String.class, defaultVal);
   }

   public final Optional<JsonElement> getFuncElement(EntityLivingBase entity, String key) {
      return Optional.ofNullable(this.getFunc(entity, key, JsonElement.class, null));
   }

   private <T> T getFunc(EntityLivingBase entity, String key, Class<T> c, T defaultVal) {
      Object obj = this.getFuncObject(entity, key);
      return c.isInstance(obj) ? c.cast(obj) : defaultVal;
   }

   public final boolean isCosmic() {
      return this.fabricatorRecipe != null && this.fabricatorRecipe.isCosmic;
   }

   public boolean isHidden() {
      return false;
   }

   public String[] getHeaderText() {
      String s = this.getLocalizedName();
      String[] astring = new String[2];
      if (s != null && s.contains("/")) {
         astring[0] = s.substring(0, s.indexOf("/"));
         astring[1] = s.substring(s.indexOf("/") + 1);
      } else {
         astring[0] = s;
      }

      return astring;
   }

   @Override
   public int hashCode() {
      return this.getName().hashCode();
   }

   @Override
   public String toString() {
      return this.getName();
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof Hero && this.getName().equals(((Hero)obj).getName());
   }

   public int compareTo(Hero o) {
      return COMPARATOR.compare(this, o);
   }

   public boolean test(Entity input) {
      return input instanceof EntityLivingBase && HeroTracker.get((EntityLivingBase)input) == this;
   }

   @Override
   public NBTBase writeToNBT() {
      return new NBTTagString(this.getName());
   }

   @Override
   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.getName());
   }

   public interface Permission {
      String USE_SHIELD = "USE_SHIELD";
      String USE_COLD_GUN = "USE_COLD_GUN";
      String USE_HEAT_GUN = "USE_HEAT_GUN";
      String USE_RIPS_GUN = "USE_RIPS_GUN";
      String USE_CHRONOS_RIFLE = "USE_CHRONOS_RIFLE";
      String USE_GRAPPLING_GUN = "USE_GRAPPLING_GUN";
      String USE_GUN = "USE_GUN";
   }

   public enum Property implements DataPredicate {
      MASK_TOGGLE(0, 0, Vars.MASK_OPEN),
      BREATHE_SPACE(2, 0);

      public final DataVar<Boolean> dataHook;
      public final int iconIndex;

      Property(int iconX, int iconY, DataVar<Boolean> data) {
         this.iconIndex = iconX + iconY * 5;
         this.dataHook = data;
      }

      Property(int iconX, int iconY) {
         this(iconX, iconY, null);
      }

      public boolean test(EntityLivingBase t, HeroIteration u) {
         return u != null && u.hero.hasProperty(t, this);
      }
   }

   public enum Toggle {
      SHIELD(2, 0, Vars.SHIELD, "SHIELD"),
      BLADE(3, 0, Vars.BLADE, "BLADE"),
      PUNCH(4, 0, Vars.PUNCHMODE, "CHARGED_PUNCH");

      public final BiFunction<EntityLivingBase, Hero, Integer> cooldown;
      public final DataVar<Boolean> dataHook;
      public final String keybind;
      public final int iconIndex;

      Toggle(int iconX, int iconY, DataVar<Boolean> data, String key, BiFunction<EntityLivingBase, Hero, Integer> func) {
         this.iconIndex = iconX + iconY * 5 + 10;
         this.dataHook = data;
         this.cooldown = func;
         this.keybind = key;
      }

      Toggle(int iconX, int iconY, DataVar<Boolean> data, String key) {
         this(iconX, iconY, data, key, (e, h) -> -1);
      }
   }
}
