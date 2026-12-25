package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import com.fiskmods.heroes.pack.exception.HeroPackException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de HeroPack (1.7.10) — pacote de herois (nativo ou externo).
 * Estrutura fiel (dominio/nome/mapas/heroes/reload/inject); carregamento real no lote heropacks da fase 3.
 */
public class HeroPack implements IHeroPack {
   protected String domain = "fiskheroes";
   protected String packName = "";

   private final Map<ResourceLocation, Hero> heroes = new HashMap<>();
   private final Map<ResourceLocation, AugmentSet> augments = new HashMap<>();
   private final Map<ResourceLocation, Power> powers = new HashMap<>();
   private final Map<ResourceLocation, FabricatorNode> fabricatorNodes = new HashMap<>();
   private final Map<ResourceLocation, FabricatorRecipe> fabricatorRecipes = new HashMap<>();
   private final Map<Object, Object> remaps = new HashMap<>();
   private final Map<Object, Object> alts = new HashMap<>();
   private final Map<Object, Object> dataVars = new HashMap<>();
   private final PackSounds sounds = new PackSounds();

   public HeroPack() {
   }

   public Map<ResourceLocation, Hero> getHeroes() {
      return this.heroes;
   }

   public Map<ResourceLocation, AugmentSet> getAugments() {
      return this.augments;
   }

   public Map<ResourceLocation, Power> getPowers() {
      return this.powers;
   }

   public Map<ResourceLocation, FabricatorNode> getFabricatorNodes() {
      return this.fabricatorNodes;
   }

   public Map<ResourceLocation, FabricatorRecipe> getFabricatorRecipes() {
      return this.fabricatorRecipes;
   }

   public Map<ResourceLocation, Object> getFTWeapons() {
      return Collections.emptyMap();
   }

   public Map<ResourceLocation, Object> getFTConfigs() {
      return Collections.emptyMap();
   }

   public Map<?, ?> getRemaps() {
      return this.remaps;
   }

   public PackSounds getSounds() {
      return this.sounds;
   }

   public Map<?, ?> getAlts() {
      return this.alts;
   }

   public Map<?, ?> getDataVars() {
      return this.dataVars;
   }

   public void reload(HeroPack parent, ReloadContainer reload) throws HeroPackException {
      // fiel: recarga dos herois do pack (fase 3 — lote heropacks)
   }

   // fiel: dominio/nome do pack (campos originais)
   public String getDomain() {
      return this.domain;
   }

   public String getPackName() {
      return this.packName;
   }
}
