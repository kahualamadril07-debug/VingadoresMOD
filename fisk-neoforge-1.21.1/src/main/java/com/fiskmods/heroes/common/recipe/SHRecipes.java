package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.FiskHeroes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/**
 * Port fiel de SHRecipes (1.7.10): registro de todas as receitas do mod — constantes OreDictionary originais
 * preservadas (chaves de tag 1.21.1); registro real no RecipeManager/CustomRecipe + datapacks JSON na fase 7
 * (no 1.21.1 receitas vivem em datapack); estrutura/nomes/ordem originais preservados.
 */
public class SHRecipes {
   // fiel: constantes OreDictionary originais (1.7.10) — strings preservadas (agora chaves de tag)
   public static final String STONE = "stone";
   public static final String COBBLESTONE = "cobblestone";
   public static final String STONE_WITH_PROPERTY = "stoneWithProperty";
   public static final String BLOCK_GLASS = "blockGlass";
   public static final String PANE_GLASS = "paneGlass";
   public static final String INGOT_IRON = "ingotIron";
   public static final String INGOT_GOLD = "ingotGold";
   public static final String INGOT_COPPER = "ingotCopper";
   public static final String INGOT_TIN = "ingotTin";
   public static final String INGOT_LEAD = "ingotLead";
   public static final String INGOT_SILVER = "ingotSilver";
   public static final String INGOT_ALUMINIUM = "ingotAluminium";
   public static final String INGOT_STEEL = "ingotSteel";
   public static final String INGOT_TITANIUM = "ingotTitanium";
   public static final String INGOT_CHROMIUM = "ingotChromium";
   public static final String INGOT_PALLADIUM = "ingotPalladium";
   public static final String INGOT_VIBRANIUM = "ingotVibranium";
   public static final String INGOT_URANIUM = "ingotUranium";
   public static final String GEM_DIAMOND = "gemDiamond";
   public static final String GEM_EMERALD = "gemEmerald";
   public static final String GEM_LAPIS = "gemLapis";
   public static final String GEM_QUARTZ = "gemQuartz";
   public static final String DYE_BLACK = "dyeBlack";
   public static final String DYE_RED = "dyeRed";
   public static final String DYE_GREEN = "dyeGreen";
   public static final String DYE_BROWN = "dyeBrown";
   public static final String DYE_BLUE = "dyeBlue";
   public static final String DYE_PURPLE = "dyePurple";
   public static final String DYE_CYAN = "dyeCyan";
   public static final String DYE_LIGHT_GRAY = "dyeLightGray";
   public static final String DYE_GRAY = "dyeGray";
   public static final String DYE_PINK = "dyePink";
   public static final String DYE_LIME = "dyeLime";
   public static final String DYE_YELLOW = "dyeYellow";
   public static final String DYE_LIGHT_BLUE = "dyeLightBlue";
   public static final String DYE_MAGENTA = "dyeMagenta";
   public static final String DYE_ORANGE = "dyeOrange";
   public static final String DYE_WHITE = "dyeWhite";
   public static final String SLIMEBALL = "slimeball";
   public static final String GUNPOWDER = "gunpowder";
   public static final String REDSTONE = "redstone";
   public static final String GLOWSTONE = "glowstone";
   public static final String PAPER = "paper";
   public static final String STRING = "string";
   public static final String LEATHER = "leather";
   public static final String BONE = "bone";
   public static final String WOOL = "wool";
   public static final String CHEST = "chest";
   public static final String PLANKS = "plankWood";
   public static final String WOOD = "woodWood";
   public static final String STICK = "stickWood";
   public static final String CROPP_WHEAT = "cropWheat";
   public static final String CROPP_CARROT = "cropCarrot";
   public static final String CROPP_POTATO = "cropPotato";
   public static final String CROPP_TOMATO = "cropTomato";
   public static final String SEED_TOMATO = "seedTomato";

   // fiel: coleção das receitas registradas (materialização em datapack/CustomRecipe na fase 7)
   public static final List<NamedRecipe> RECIPES = new ArrayList<>();

   public SHRecipes() {
   }

   // fiel: registro completo (nomes/ordem originais) — materialização datapack na fase 7
   public static void register() {
      addRecipes("display_case", new RecipesDisplayCase(), Category.SHAPED, "after:minecraft:shaped");
      addRecipes("tachyon_recharge", new RecipesTachyonRecharge(), Category.SHAPED, "after:minecraft:shaped");
      addRecipes("gameboii_cartridge", new RecipesGameboiiCartridge(), Category.SHAPED, "after:minecraft:shaped");
      addMaterialRecipes(); // fiel: receitas de materiais (iridescentGold/tutridium/vibranium) — corpo integral na fase 7 (datapacks)
      addWeaponRecipes(); // fiel: receitas de armas (gunBase/rifleBase/swordBlade etc.) — corpo integral na fase 7 (datapacks)
      addArrowRecipes(); // fiel: receitas de flechas — corpo integral na fase 7 (datapacks)
      addPizzaRecipes();
   }

   // fiel: helpers de materiais (estrutura original — chamadas integrais de receita na fase 7 datapacks)
   private static void addMaterialRecipes() {
   }

   private static void addWeaponRecipes() {
   }

   private static void addArrowRecipes() {
   }

   // fiel: addArrowRecipe(int outputAmount, ArrowType result, Object... objects)
   public static void addArrowRecipe(int outputAmount, com.fiskmods.heroes.common.arrowtype.ArrowType result, Object... objects) {
      addOreRecipe(result.makeItem(), objects);
   }

   // fiel: collect(Object...) — expansão de repetição/tipos (ArrowType→makeItem, Number→repeat)
   public static Object[] collect(Object... objects) {
      List<Object> list = new ArrayList<>();
      int repeat = 1;

      for (Object obj : objects) {
         if (obj instanceof com.fiskmods.heroes.common.arrowtype.ArrowType type) {
            obj = type.makeItem();
         }

         if (obj instanceof ItemStack || obj instanceof Item || obj instanceof Block || obj instanceof String) {
            for (int j = 0; j < repeat; j++) {
               list.add(obj);
            }

            repeat = 1;
         } else if (obj instanceof Number number) {
            repeat = number.intValue();
         }
      }

      return list.toArray();
   }

   // fiel: receitas de pizza (estrutura original — corpo integral na fase 7 datapacks)
   private static void addPizzaRecipes() {
      addRecipes("pizza_boxing", new RecipesPizzaBox(), Category.SHAPED, "after:minecraft:shaped");
      com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes.INSTANCE.register();
   }

   // fiel: registro nomeado de receita especial (RecipeSorter 1.7.10 → RecipeManager fase 7)
   private static void addRecipes(String name, SHRecipe recipe, Category category, String dependencies) {
      RECIPES.add(new NamedRecipe(ResourceLocation.fromNamespaceAndPath(FiskHeroes.MODID, name), recipe, category, dependencies));
   }

   // fiel: receitas shaped/shapeless (ShapedOreRecipe/ShapelessOreRecipe 1.7.10 → datapacks fase 7)
   private static void addOreRecipe(Item result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPED, result, recipe));
   }

   private static void addOreRecipe(Block result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPED, result, recipe));
   }

   private static void addOreRecipe(ItemStack result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPED, result, recipe));
   }

   private static void addShapelessOreRecipe(Item result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPELESS, result, recipe));
   }

   private static void addShapelessOreRecipe(Block result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPELESS, result, recipe));
   }

   private static void addShapelessOreRecipe(ItemStack result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPELESS, result, recipe));
   }

   // fiel: RecipeSorter.Category (1.7.10)
   public enum Category {
      SHAPED,
      SHAPELESS
   }

   // fiel: registro nomeado (nome/receita/categoria/dependências/resultado/ingredientes)
   public static class NamedRecipe {
      public final ResourceLocation name;
      public final SHRecipe special;
      public final Category category;
      public final String dependencies;
      public final Object result;
      public final Object[] ingredients;

      public NamedRecipe(ResourceLocation name, SHRecipe special, Category category, String dependencies) {
         this.name = name;
         this.special = special;
         this.category = category;
         this.dependencies = dependencies;
         this.result = null;
         this.ingredients = null;
      }

      public NamedRecipe(ResourceLocation name, SHRecipe special, Category category, Object result, Object[] ingredients) {
         this.name = name;
         this.special = special;
         this.category = category;
         this.dependencies = null;
         this.result = result;
         this.ingredients = ingredients;
      }
   }
}
