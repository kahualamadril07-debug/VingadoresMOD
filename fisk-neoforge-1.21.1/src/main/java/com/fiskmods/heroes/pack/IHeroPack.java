package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.fabricator.FabricatorNode;
import com.fiskmods.heroes.common.fabricator.FabricatorRecipe;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.augment.AugmentSet;
import com.fiskmods.heroes.common.hero.power.Power;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * Port fiel de IHeroPack (1.7.10): interface dos dados de um hero pack.
 * Metodos originais preservados (getHeroes/getAugments/getPowers/getFabricatorNodes/
 * getFabricatorRecipes/getFTWeapons/getFTConfigs/getRemaps/getSounds/getAlts/getDataVars).
 */
public interface IHeroPack {
   Map<ResourceLocation, Hero> getHeroes();

   Map<ResourceLocation, AugmentSet> getAugments();

   Map<ResourceLocation, Power> getPowers();

   Map<ResourceLocation, FabricatorNode> getFabricatorNodes();

   Map<ResourceLocation, FabricatorRecipe> getFabricatorRecipes();

   Map<ResourceLocation, Object> getFTWeapons();

   Map<ResourceLocation, Object> getFTConfigs();

   Map<?, ?> getRemaps();

   PackSounds getSounds();

   Map<?, ?> getAlts();

   Map<?, ?> getDataVars();
}
