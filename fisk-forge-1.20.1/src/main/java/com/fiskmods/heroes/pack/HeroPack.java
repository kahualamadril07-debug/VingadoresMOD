package com.fiskmods.heroes.pack;

import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.FileInputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.resources.ResourceLocation;

public class HeroPack extends HeroPackInfo implements IHeroPack {
   static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
   private static final Pattern PATTERN_ANY_DOMAIN = Pattern.compile("^assets\\/(.+?)(?:|\\/.+)$");
   private static final Predicate<String> PRED_ANY_DATA;
   private final boolean marketplace;
   private final HeroPackDomainFilter domainFilter;
   private String watermark;
   private PackSounds sounds;
   private Map alts;
   private Map remaps;
   private Map dataVars;
   private Map<ResourceLocation, Hero> heroes;
   private Map<ResourceLocation, AugmentSet> augments;
   private Map<ResourceLocation, Power> powers;
   private Map<ResourceLocation, FabricatorNode> fabricatorNodes;
   private Map<ResourceLocation, FabricatorRecipe> fabricatorRecipes;
   private Map<ResourceLocation, FiskTagWeapon> fisktagWeapons;
   private Map<ResourceLocation, FiskTagConfig> fisktagConfigs;
   private AbstractHeroPackSerializer serializer;

   public HeroPack(File file, boolean marketplace, HeroPackDomainFilter domainFilter) {
      super(file, false);
      this.marketplace = marketplace;
      this.domainFilter = domainFilter;
   }

   public boolean isMarketplace() {
      return this.marketplace;
   }

   public boolean isHidden() {
      return false;
   }

   public String getWatermark() {
      return this.watermark;
   }

   public PackSounds getSounds() {
      return this.sounds;
   }

   public Map getAlts() {
      return this.alts;
   }

   public Map getRemaps() {
      return this.remaps;
   }

   public Map getDataVars() {
      return this.dataVars;
   }

   @Override
   public Map<ResourceLocation, Hero> getHeroes() {
      return this.heroes;
   }

   @Override
   public Map<ResourceLocation, AugmentSet> getAugments() {
      return this.augments;
   }

   @Override
   public Map<ResourceLocation, Power> getPowers() {
      return this.powers;
   }

   @Override
   public Map<ResourceLocation, FabricatorNode> getFabricatorNodes() {
      return this.fabricatorNodes;
   }

   @Override
   public Map<ResourceLocation, FabricatorRecipe> getFabricatorRecipes() {
      return this.fabricatorRecipes;
   }

   @Override
   public Map<ResourceLocation, FiskTagWeapon> getFTWeapons() {
      return this.fisktagWeapons;
   }

   @Override
   public Map<ResourceLocation, FiskTagConfig> getFTConfigs() {
      return this.fisktagConfigs;
   }

   public boolean reload(AbstractHeroPackSerializer serializer, ReloadContainer reload) throws Exception {
      try {
         reload.externals.backup();
         this.heroes = new HashMap<>();
         this.augments = new HashMap<>();
         this.powers = new HashMap<>();
         this.fabricatorNodes = new HashMap<>();
         this.fabricatorRecipes = new HashMap<>();
         this.fisktagWeapons = new HashMap<>();
         this.fisktagConfigs = new HashMap<>();
         this.serializer = serializer;
         if (this.discover(reload)) {
            return true;
         }

         this.reset(reload);
         DamageTypeRegistry.INSTANCE.revert();
         return false;
      } catch (Exception e) {
         this.reset(reload);
         throw e;
      }
   }

   private void reset(ReloadContainer reload) {
      HeroPackEngine.INSTANCE.currentDomain = null;
      this.name = null;
      this.domain = null;
      this.watermark = null;
      this.minVersion = null;
      this.heroes = null;
      this.augments = null;
      this.powers = null;
      this.fabricatorNodes = null;
      this.fabricatorRecipes = null;
      this.fisktagWeapons = null;
      this.fisktagConfigs = null;
      reload.externals.restore();
      this.alts = null;
      this.remaps = null;
      this.dataVars = null;
      this.sounds = null;
      this.version = 0;
   }

   @Override
   protected void onDiscoverFromFile(ZipFile zip, ReloadContainer reload) throws Exception {
      List<? extends ZipEntry> entries = Collections.list(zip.entries());

      for (IHeroPackObjectLoader loader : AbstractHeroPackSerializer.LOADERS) {
         if (loader != null) {
            HeroPackEngine.getNavigator().push(loader.name());

            for (int i = 0; i < entries.size(); i++) {
               ZipEntry e = entries.get(i);
               Matcher m = loader.getPattern().matcher(e.getName());
               if (m.matches()) {
                  ResourceLocation id = new ResourceLocation(HeroPackEngine.INSTANCE.currentDomain = m.group(1), m.group(2));
                  if (!this.domainFilter.isAllowedData(id.getResourceDomain())) {
                     this.domainFilter.log(loader, id);
                  } else {
                     try {
                        loader.load(this, reload, id, () -> zip.getInputStream(e), this.serializer);
                        entries.remove(--i + 1);
                     } catch (Exception e1) {
                        throw new HeroPackException("Loading " + loader.name() + " " + id + " failed!", e1);
                     }
                  }
               }
            }

            HeroPackEngine.getNavigator().back();
         }
      }

      for (ZipEntry e : entries) {
         String name = e.getName();
         if (name.startsWith("assets/")) {
            Matcher m;
            if (PRED_ANY_DATA.test(name) && (m = PATTERN_ANY_DOMAIN.matcher(name)).matches()) {
               String domain = m.group(1);
               if (this.domainFilter.isAllowedData(domain)) {
                  this.logNameNotLowercase(domain);
               }
            } else if (this.serializer != null && (m = IAssetSnooper.PATTERN.matcher(name)).matches()) {
               String domain = m.group(1);
               if (this.domainFilter.isAllowedResource(domain)) {
                  this.serializer.accept(domain, zip, e);
               }
            }
         }
      }
   }

   @Override
   protected void onDiscoverFromDirectory(File root, ReloadContainer reload) throws Exception {
      if (root.isDirectory()) {
         for (File domainDir : root.listFiles(File::isDirectory)) {
            String domain = domainDir.getName();
            if (!domain.matches("^[a-z_0-9]+$")) {
               this.logNameNotLowercase(domain);
            } else {
               HeroPackEngine.INSTANCE.currentDomain = domain;

               for (IHeroPackObjectLoader loader : AbstractHeroPackSerializer.LOADERS) {
                  if (loader != null) {
                     File dir = new File(domainDir, loader.directory());
                     if (dir.isDirectory()) {
                        HeroPackEngine.getNavigator().push(loader.name());

                        for (File file : dir.listFiles()) {
                           String name = file.getName();
                           if (name.matches("^[a-z_0-9]+\\." + loader.fileExtension() + "$")) {
                              ResourceLocation id = new ResourceLocation(domain, name.substring(0, name.indexOf(46)));
                              if (!this.domainFilter.isAllowedData(id.getResourceDomain())) {
                                 this.domainFilter.log(loader, id);
                              } else {
                                 try {
                                    loader.load(this, reload, id, () -> new FileInputStream(file), this.serializer);
                                 } catch (Exception e) {
                                    throw new HeroPackException("Loading " + loader.name() + " " + id + " failed!", e);
                                 }
                              }
                           } else if (name.endsWith("." + loader.fileExtension())) {
                              this.logNameNotLowercase(name);
                           }
                        }

                        HeroPackEngine.getNavigator().back();
                     }
                  }
               }

               if (this.serializer != null && this.domainFilter.isAllowedResource(domain)) {
                  this.serializer.accept(domain, domainDir);
               }
            }
         }
      }
   }

   @Override
   protected void onLoadProperties(Map properties) throws Exception {
      if (properties.containsKey("watermark")) {
         this.watermark = String.valueOf(properties.get("watermark"));
      }

      Object obj = properties.get("alts");
      if (obj instanceof Map) {
         this.alts = (Map)obj;
      }

      obj = properties.get("remap");
      if (obj instanceof Map) {
         this.remaps = (Map)obj;
      }

      obj = properties.get("dataVars");
      if (obj instanceof Map) {
         this.dataVars = (Map)obj;
      }

      obj = properties.get("damageTypes");
      if (obj instanceof Map) {
         DamageTypeRegistry.INSTANCE.process((Map<?, ?>)obj);
      }

      obj = properties.get("sounds");
      if (obj instanceof Map) {
         this.sounds = new PackSounds(this.domain, (Map)obj);
      }

      if (this.serializer != null) {
         this.serializer.putData((byte)0, null, GSON.toJson(properties));
      }
   }

   private void logNameNotLowercase(String s) {
      HeroPackEngine.warn("HeroPack: ignored non-lowercase registration: {} in {}", s, this.fileLocation);
   }

   static {
      Predicate<String> p = t -> false;

      for (IHeroPackObjectLoader loader : AbstractHeroPackSerializer.LOADERS) {
         if (loader != null) {
            p = p.or(loader.getPattern().asPredicate());
         }
      }

      PRED_ANY_DATA = p;
   }
}
