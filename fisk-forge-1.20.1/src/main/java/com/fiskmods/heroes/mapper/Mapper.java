package com.fiskmods.heroes.mapper;

import com.fiskmods.fisktag.common.weapon.HoldingPose;
import com.fiskmods.fisktag.common.weapon.activation.ActivationType;
import com.fiskmods.fisktag.common.weapon.projectile.FTProjectileType;
import com.fiskmods.fisktag.common.weapon.projectile.impact.ImpactType;
import com.fiskmods.heroes.client.animation.Animation;
import com.fiskmods.heroes.client.animation.DefaultAnimation;
import com.fiskmods.heroes.client.pack.js.hero.ResourceType;
import com.fiskmods.heroes.client.pack.json.beam.BeamRenderType;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.SlotType;
import com.fiskmods.heroes.client.pack.json.shape.ShapeDataFormat;
import com.fiskmods.heroes.client.pack.json.stitcher.TextureTransform;
import com.fiskmods.heroes.client.particle.SHParticleType;
import com.fiskmods.heroes.client.render.equipment.EquipmentRenderer;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectJson;
import com.fiskmods.heroes.client.render.hero.effect.HeroEffectManager;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffectJS;
import com.fiskmods.heroes.client.render.hero.effect.js.HeroEffects;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderProps;
import com.fiskmods.heroes.client.render.item.weapon.LiveryRenderer;
import com.fiskmods.heroes.client.texture.TextureOperation;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.property.DamageProperty;
import com.fiskmods.heroes.common.data.DataType;
import com.fiskmods.heroes.common.data.effect.EffectRegistry;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.equipment.EquipmentType;
import com.fiskmods.heroes.common.fabricator.FabricatorCriteria;
import com.fiskmods.heroes.common.fabricator.PriceType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.potion.SHPotions;
import com.fiskmods.heroes.common.spell.SpellType;
import com.fiskmods.heroes.common.world.biome.ModBiomes;
import com.fiskmods.heroes.common.world.structure.StructureType;
import com.fiskmods.heroes.pack.SoundRange;
import com.fiskmods.heroes.pack.accessor.entity.AccessorType;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityGeneric;
import com.fiskmods.heroes.pack.accessor.entity.JSEntityLiving;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.reflect.ClassPath;
import com.google.common.reflect.ClassPath.ClassInfo;
import com.google.gson.Gson;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;
import net.minecraft.world.effect.MobEffect;
import com.fiskmods.heroes.common.compat.Achievement;
import com.fiskmods.heroes.common.compat.Achievement;
import com.fiskmods.heroes.common.compat.BiomeGenBase;
import org.apache.commons.io.IOUtils;

public class Mapper {
   private static MappingOutput output = new MappingOutput();
   private static String version;
   private static String gitDir;

   public Mapper() {
   }

   public static void main(String[] args) throws Exception {
      File file;
      if (args.length > 1) {
         version = args[0];
         gitDir = args[1];
         file = new File(gitDir, "mappings/" + version + ".json");
      } else {
         file = new File(args.length > 0 ? args[1] : "mappings.json");
      }

      System.out.println("Initializing mapper defaults...");
      MapperDefaults.init();
      System.out.println("Starting mapping");
      mapAccessors();
      mapAccessorTypes();
      mapJSHeroRenderer();
      mapModifiers();
      mapFabricatorCriteria();
      mapDataVars();
      mapRules();
      mapPowerProperties();
      mapDamageProperties();
      mapStatEffects();
      mapPotionEffects();
      mapBiomes();
      mapParticleTypes();
      mapLists();
      System.out.println("Mapping finished");
      if (!file.exists()) {
         if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
         }

         file.createNewFile();
      }

      FileOutputStream out = new FileOutputStream(file);
      Gson gson = new Gson();
      IOUtils.write(gson.toJson(output), out);
      out.close();
      if (gitDir != null) {
         File indexFile = new File(gitDir, "mappings/index.json");
         Map<String, List<String>> index;
         if (!indexFile.exists()) {
            indexFile.getParentFile().mkdirs();
            indexFile.createNewFile();
            index = new HashMap<>();
         } else if ((index = (Map<String, List<String>>)gson.fromJson(new FileReader(indexFile), Map.class)) == null) {
            index = new HashMap<>();
         }

         List<String> list = index.computeIfAbsent("versions", k -> new ArrayList<>());
         if (!list.contains(version)) {
            list.add(version);
         }

         list.sort(null);
         out = new FileOutputStream(indexFile);
         IOUtils.write(gson.toJson(index), out);
         out.close();
         System.out.println("Committing mappings...");
         String[] commands = new String[]{
            "cd " + gitDir,
            "git add mappings/index.json",
            "git add mappings/" + version + ".json",
            "git commit -m \"Add " + version + " mappings\"",
            "git push -u origin master"
         };
         executeCommand(commands);
      }
   }

   private static void executeCommand(String... cmd) throws Exception {
      Process p = Runtime.getRuntime().exec("cmd");
      new Thread(sync(p.getErrorStream(), System.err)).start();
      new Thread(sync(p.getInputStream(), System.out)).start();
      PrintWriter stdin = new PrintWriter(p.getOutputStream());

      for (String s : cmd) {
         stdin.println(s);
      }

      stdin.close();
   }

   private static Runnable sync(InputStream in, OutputStream out) {
      return () -> {
         try {
            IOUtils.copy(in, out);
         } catch (IOException e) {
            e.printStackTrace();
         }
      };
   }

   public static String className(Class<?> c) {
      return c != JSEntityGeneric.class && c != JSEntityLiving.class ? c.getSimpleName() : "JSEntity";
   }

   private static boolean isDefaultClass(Class<?> c) {
      return c == Object.class || c == Enum.class;
   }

   private static void addMethods(Class<?> c, String group, List<MappingMethod> methods) throws IllegalArgumentException, IllegalAccessException {
      if (!isDefaultClass(c.getSuperclass()) && !c.getSuperclass().isAnnotationPresent(Accessor.class)) {
         addMethods(c.getSuperclass(), group, methods);
      }

      for (Method m : c.getDeclaredMethods()) {
         MappingMethod method = MappingMethod.construct(m, group);
         if (method != null) {
            methods.add(method);
         }
      }
   }

   private static MappingClass constructAccessor(Class<?> c, String group) throws IllegalArgumentException, IllegalAccessException {
      MappingClass accessor = new MappingClass();
      if (!isDefaultClass(c.getSuperclass())) {
         accessor.parent = className(c.getSuperclass());
      }

      addMethods(c, group, accessor.methods);

      for (Field f : c.getFields()) {
         MappingField field = MappingField.construct(f, group, null);
         if (field != null) {
            accessor.fields.add(field);
         }
      }

      return accessor;
   }

   private static void collectJSMethods(Class<?> c, String group, List<MappingMethod> list) {
      for (Method m : c.getDeclaredMethods()) {
         MappingMethod method = MappingMethod.construct(m, group);
         if (method != null) {
            list.add(method);
         }
      }

      if (c.getSuperclass() != Object.class && c.getSuperclass() != Enum.class) {
         collectJSMethods(c.getSuperclass(), group, list);
      }
   }

   public static void mapAccessors() throws IOException, IllegalArgumentException, IllegalAccessException {
      System.out.println("Locating accessors");

      for (Class<?> c : ClassPath.from(ClassLoader.getSystemClassLoader())
         .getAllClasses()
         .stream()
         .filter(t -> t.getPackageName().startsWith("com.fiskmods.heroes.") || t.getPackageName().startsWith("com.fiskmods.fisktag."))
         .<Class>map(ClassInfo::load)
         .filter(t -> t.isAnnotationPresent(Accessor.class))
         .collect(Collectors.toList())) {
         System.out.println("\tMapping " + c.getSimpleName());
         String group = c.getAnnotation(Accessor.class).value();
         output.accessors.put(group + "|" + c.getSimpleName(), constructAccessor(c, group));
      }
   }

   public static void mapJSHeroRenderer() throws InstantiationException, IllegalAccessException {
      System.out.println("Initializing JS hero renderer effects");
      HeroEffects.register();
      System.out.println("Mapping JS hero renderer effects");
      mapJSHeroEffect(HeroEffectJS.getRegistry(), "JS Hero Renderer Effects");
      System.out.println("Initializing JS hero renderer properties");
      RenderProps.register();
      System.out.println("Mapping JS hero renderer properties");
      mapJSHeroEffect(HeroRenderProp.getRegistry(), "JS Hero Renderer Properties");
      System.out.println("Mapping JS hero renderer resource types");
      Map<String, String> map = output.map("JS Hero Renderer Resource Types");

      for (ResourceType type : ResourceType.values()) {
         map.put(type.name(), className(type.factory.apply("").getClass()));
      }
   }

   public static void mapJSHeroEffect(Map<String, ?> map, String group) throws InstantiationException, IllegalAccessException {
      for (Entry<String, ?> e : map.entrySet()) {
         System.out.println("\tMapping " + e.getKey());
         MappingClass accessor = new MappingClass();
         Class<?> c = (Class<?>)e.getValue();
         Object obj = c.newInstance();
         if (c.getSuperclass() != Object.class && c.getSuperclass() != Enum.class) {
            accessor.parent = className(c.getSuperclass());
         }

         for (Field f : c.getFields()) {
            MappingField field = MappingField.construct(f, group, obj);
            if (field != null) {
               accessor.fields.add(field);
            }
         }

         collectJSMethods(c, group, accessor.methods);
         output.accessors.put(group + "|" + e.getKey(), accessor);
      }
   }

   public static void mapAccessorTypes() {
      System.out.println("Mapping accessor types");
      Map<String, String> map = output.map("Accessor Types");

      for (AccessorType type : AccessorType.values()) {
         map.put(type.name(), className(type.type));
      }
   }

   public static void mapModifiers() {
      System.out.println("Mapping spell types");
      output.list("Spell Types").addAll(SpellType.REGISTRY.getKeys());
      System.out.println("Mapping equipment types");
      output.list("Equipment Types").addAll(EquipmentType.REGISTRY.getKeys());
      System.out.println("Initializing modifiers");
      Modifier.register();
      System.out.println("Mapping modifiers");
      Map map = output.map("Modifiers", "Key", "Properties");

      for (Modifier m : Modifier.REGISTRY) {
         List list = map.computeIfAbsent(m.getName(), k -> new ArrayList());
         m.getProperties().keySet().forEach(t -> list.add(t.name));
      }
   }

   public static void mapFabricatorCriteria() {
      System.out.println("Initializing fabricator criteria");
      FabricatorCriteria.register();
      System.out.println("Mapping fabricator criteria");
      Map map = output.map("Fabricator Criteria", "Key", "  Var | Type");
      UnmodifiableIterator var1 = FabricatorCriteria.getKeys().iterator();

      while (var1.hasNext()) {
         String key = (String)var1.next();
         Map map1 = map.computeIfAbsent(key, k -> new HashMap());
         FabricatorCriteria crit = FabricatorCriteria.get(key);

         for (int i = 0; i < crit.getKeyArray().length; i++) {
            map1.put(crit.getKeyArray()[i], className(crit.getTypeArray()[i]));
         }
      }
   }

   public static void mapDataVars() {
      System.out.println("Initializing data variables");
      DataVar.init();
      System.out.println("Mapping data variables");
      Map map = output.map("Data Variables", "Key", "Type");

      for (DataVar<?> data : DataVar.REGISTRY) {
         map.put(data.delegate.name(), data.getTypeClass().getType().getSimpleName());
      }
   }

   public static void mapRules() {
      System.out.println("Initializing rules");
      Rule.init();
      System.out.println("Mapping rules");
      Map map = output.map("Rules", "Key", "Type");

      for (Rule<?> rule : Rule.REGISTRY) {
         map.put(rule.delegate.name(), rule.getType().getSimpleName());
      }
   }

   public static void mapPowerProperties() {
      System.out.println("Mapping power properties");
      Map map = output.map("Power Properties", "Key", "Type");

      for (Entry<String, PowerProperty<?>> e : PowerProperty.REGISTRY.entrySet()) {
         map.put(e.getKey(), e.getValue().getType().getSimpleName());
      }
   }

   public static void mapDamageProperties() {
      System.out.println("Mapping damage properties");
      Map map = output.map("Damage Properties", "Key", "Type");

      for (Entry<String, DamageProperty<?>> e : DamageProperty.REGISTRY.entrySet()) {
         map.put(e.getKey(), e.getValue().getType().getSimpleName());
      }
   }

   public static void mapStatEffects() {
      System.out.println("Initializing status effects");
      StatEffect.register();
      System.out.println("Mapping status effects");
      Map map = output.map("Status Effects", "Key", "Numerical Id");

      for (StatEffect e : StatEffect.REGISTRY) {
         map.put(e.delegate.name(), String.valueOf(StatEffect.getIdFromEffect(e)));
      }
   }

   public static void mapPotionEffects() {
      System.out.println("Initializing potion effects");
      SHPotions.construct();
      SHPotions.registerEffects();
      System.out.println("Mapping potion effects");
      Map map = output.map("Potion Effects", "Key", "Numerical Id");

      for (Entry<String, MobEffect> e : EffectRegistry.EFFECTS.entrySet()) {
         map.put(e.getKey(), String.valueOf(e.getValue().id));
      }
   }

   public static void mapBiomes() {
      System.out.println("Initializing biomes");
      ModBiomes.class.getClass();
      System.out.println("Mapping biomes");
      List list = output.list("Biomes");

      for (BiomeGenBase biome : BiomeGenBase.getBiomeGenArray()) {
         if (biome != null) {
            list.add(biome.biomeName);
         }
      }
   }

   public static void mapParticleTypes() {
      System.out.println("Mapping particle types");
      Map map = output.map("Particle Types", "Key", "Supports RGB");

      for (SHParticleType type : SHParticleType.values()) {
         map.put(type.name(), type.isRGB);
      }
   }

   public static void mapLists() throws IllegalArgumentException, IllegalAccessException {
      mapEnum("Attributes", ArmorAttribute.values());
      mapEnum("Hero Properties", Hero.Property.values());
      mapEnum("Shape Data Formats", ShapeDataFormat.values());
      mapEnum("Beam Render Types", BeamRenderType.values());
      mapEnum("Body Parts", BodyPart.values(), t -> t.name);
      mapEnum("Slot Types", SlotType.values());
      mapEnum("Texture Operations", TextureOperation.values());
      mapEnum("Texture Stitcher Transforms", TextureTransform.values());
      mapEnum("Data Var Types", DataType.values());
      mapEnum("Database Price Types", PriceType.values());
      mapEnum("Structure Types", StructureType.values(), t -> t.key);
      mapEnum("Sound Event Targets", SoundRange.Target.values());
      mapEnum("Animation Events", Animation.values(), t -> t.key);
      mapEnum("Default Animations", DefaultAnimation.values(), t -> t.key);
      mapEnum("Display Entity Types", DisplayEntity.Type.values());
      mapEnum("Weapon Holding Pose", HoldingPose.values());
      mapEnum("Weapon Activation Type", ActivationType.values());
      mapEnum("Weapon Projectile Type", FTProjectileType.values());
      mapEnum("Weapon Impact Type", ImpactType.values());
      mapFields("Hero Permissions", Hero.Permission.class);
      mapFields("Achievements", SHAchievements.class, Achievement.class, t -> t.statId);
      mapFields("Achievements", AchievementList.class, Achievement.class, t -> t.statId);
      mapFields("Weapon Types", LiveryRenderer.class);
      System.out.println("Initializing JSON hero renderer effects");
      HeroEffectManager.register();
      System.out.println("Mapping JSON hero renderer effects");
      output.list("JSON Hero Renderer Effects").addAll(HeroEffectJson.getKeys());
      System.out.println("Initializing equipment renderers");
      EquipmentRenderer.register();
      System.out.println("Mapping hero equipment renderers");
      output.list("Equipment Renderers").addAll(EquipmentRenderer.REGISTRY.keySet());
   }

   private static <T extends Enum<T>> void mapEnum(String name, T[] array, Function<T, String> func) {
      System.out.println("Mapping " + name.toLowerCase(Locale.ROOT));
      List list = output.list(name);

      for (T t : array) {
         list.add(func.apply(t));
      }
   }

   private static <T extends Enum<T>> void mapEnum(String name, T[] array) {
      mapEnum(name, array, Enum::name);
   }

   private static <T> void mapFields(String name, Class<?> parent, Class<T> type, Function<T, String> func) throws IllegalArgumentException, IllegalAccessException {
      System.out.println("Mapping " + name.toLowerCase(Locale.ROOT));
      List list = output.list(name);

      for (Field field : parent.getDeclaredFields()) {
         if (type.isAssignableFrom(field.getType())) {
            list.add(func.apply((T)field.get(null)));
         }
      }
   }

   private static void mapFields(String name, Class<?> parent) throws IllegalArgumentException, IllegalAccessException {
      mapFields(name, parent, String.class, t -> t);
   }
}
