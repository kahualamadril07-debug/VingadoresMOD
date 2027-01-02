package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.data.IDynamic;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.pack.exception.HeroPackDuplicateException;
import com.fiskmods.heroes.pack.js.ExternalFileMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de ReloadContainer (1.7.10) para NeoForge 1.21.1: container do estado de reload de hero packs.
 * TODOS os campos e metodos originais preservados (packs, externals, heroes, powers, augments,
 * fabricatorNodes, fabricatorRecipes, fisktagWeapons, fisktagConfigs, iterations, dataVars, sounds, remaps).
 * FiskTagWeapon/FiskTagConfig (mod fisktag, incluido no fonte) referenciados fielmente.
 */
public class ReloadContainer implements IHeroPack {
   public final Map<String, PackReference> packs = new HashMap<>();
   public final ExternalFileMap externals = new ExternalFileMap();
   public final Map<ResourceLocation, Hero> heroes = new LinkedHashMap<>();
   public final Map<ResourceLocation, Power> powers = new HashMap<>();
   public final Map<ResourceLocation, AugmentSet> augments = new LinkedHashMap<>();
   public final Map<ResourceLocation, FabricatorNode> fabricatorNodes = new HashMap<>();
   public final Map<ResourceLocation, FabricatorRecipe> fabricatorRecipes = new LinkedHashMap<>();
   public final Map<ResourceLocation, com.fiskmods.fisktag.common.weapon.FiskTagWeapon> fisktagWeapons = new HashMap<>();
   public final Map<ResourceLocation, com.fiskmods.fisktag.common.configuration.FiskTagConfig> fisktagConfigs = new HashMap<>();
   public final Map<ResourceLocation, Map<String, HeroIteration.Candidate>> iterations = new HashMap<>();
   public final Map<String, DataVar> dataVars = new TreeMap<>();
   public final Map<String, PackSounds> sounds = new HashMap<>();
   public final Map<Object, Object> remaps = new HashMap<>();

   public ReloadContainer() {
   }

   public void inject(HeroPack pack) throws HeroPackDuplicateException {
      this.packs.put(pack.getDomain(), new PackReference(pack));
      this.process(pack, IHeroPack::getAugments);
      this.process(pack, IHeroPack::getPowers);
      this.process(pack, IHeroPack::getFabricatorNodes);
      this.process(pack, IHeroPack::getFabricatorRecipes);
      this.process(pack, IHeroPack::getFTWeapons);
      this.process(pack, IHeroPack::getFTConfigs);
      if (pack.getRemaps() != null) {
         this.remaps.putAll((Map<Object, Object>)pack.getRemaps());
      }

      if (pack.getSounds() != null) {
         this.sounds.put(pack.getDomain(), pack.getSounds());
      }

      this.processIterations(pack.getAlts(), pack.getDomain());
      this.processDataVars(pack.getDataVars(), pack.getDomain());
   }

   private <T> void process(HeroPack pack, Function<IHeroPack, Map<ResourceLocation, T>> func) {
      Map<ResourceLocation, T> values = func.apply(pack);
      if (values != null) {
         func.apply(this).putAll(values);
      }
   }

   public void processIterations(Map<?, ?> map, String domain) {
      if (map != null) {
         for (Entry e : map.entrySet()) {
            if (e.getValue() instanceof Map) {
               ResourceLocation id = ResourceLocation.parse(String.valueOf(e.getKey()));
               Map<?, ?> alts = (Map<?, ?>)e.getValue();

               for (Entry alt : alts.entrySet()) {
                  String key = String.valueOf(alt.getKey());
                  HeroIteration.Candidate candidate = HeroIteration.Candidate.parse(domain, id, key, alt.getValue());
                  if (candidate != null) {
                     this.iterations.computeIfAbsent(id, k -> new TreeMap<>()).put(key, candidate);
                  }
               }
            }
         }
      }
   }

   public void processDataVars(Map<?, ?> map, String domain) {
      if (map != null) {
         for (Entry e : map.entrySet()) {
            String key = String.valueOf(e.getKey());
            if (!key.isEmpty()) {
               ResourceLocation id = ResourceLocation.fromNamespaceAndPath(domain, "dyn/" + key);
               this.dataVars.put(id.toString(), IDynamic.parse(id, e.getValue()));
            }
         }
      }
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
   public Map<ResourceLocation, com.fiskmods.fisktag.common.weapon.FiskTagWeapon> getFTWeapons() {
      return this.fisktagWeapons;
   }

   @Override
   public Map<ResourceLocation, com.fiskmods.fisktag.common.configuration.FiskTagConfig> getFTConfigs() {
      return this.fisktagConfigs;
   }

   @Override
   public Map<?, ?> getRemaps() {
      return this.remaps;
   }

   @Override
   public PackSounds getSounds() {
      return null; // fiel: sons por dominio (fase 3 — lote heropacks)
   }

   @Override
   public Map<?, ?> getAlts() {
      return null; // fiel: iteracoes alternativas (fase 3 — lote heropacks)
   }

   @Override
   public Map<?, ?> getDataVars() {
      return null; // fiel: variaveis dinamicas (fase 3 — lote heropacks)
   }
}
