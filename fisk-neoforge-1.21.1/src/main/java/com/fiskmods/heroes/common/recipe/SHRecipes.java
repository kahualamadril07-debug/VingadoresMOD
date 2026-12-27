// Port integral de SHRecipes (1.7.10, 598 linhas) — registro de todas as receitas do mod.
// NOTA (1.21.1): receitas vivem em datapack; o port coleta NamedRecipe (resultado/ingredientes/categoria)
// para materializacao na fase 7 (GameRegistry 1.7 -> colecao nomeada aqui). Ingredientes String sao chaves
// OreDictionary originais (futuras tags). Variantes por damage value viram stacks simples: metas de
// vibraniumDisc (cores), swordBlade 0/1, suitDrive corante, tachyon* carga 1000, displayStand 16 cores,
// woodDisplayStand/clayDisplayStand/lunarRockBricks/unstableQuantumMatterBricks — loops preservados com
// os blocos 1.21.1 correspondentes; decisao de variantes/componentes fica p/ a fase 7.
// FISH meta 3 -> PUFFERFISH; POTIONITEM -> POTION; BRICK_BLOCK -> BRICKS; HARDENED_CLAY -> TERRACOTTA.
package com.fiskmods.heroes.common.recipe;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.gameboii.GameboiiColor;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.ItemCompoundBow;
import com.fiskmods.heroes.common.recipe.pizza.PizzaRecipes;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class SHRecipes {
   // fiel: chaves OreDictionary originais (1.7.10) — strings preservadas integralmente
   public static final String STONE = "stone";
   public static final String COBBLESTONE = "cobblestone";
   public static final String CLEAR_GLASS = "blockGlassColorless";
   public static final String WHITE_GLASS = "blockGlassWhite";
   public static final String PLANKS = "plankWood";
   public static final String PLANK_SLAB = "slabWood";
   public static final String PLANK_STAIRS = "stairWood";
   public static final String STICK = "stickWood";
   public static final String BLACK = "dyeBlack";
   public static final String BROWN = "dyeBrown";
   public static final String BLUE = "dyeBlue";
   public static final String CYAN = "dyeCyan";
   public static final String GREEN = "dyeGreen";
   public static final String LIGHT_BLUE = "dyeLightBlue";
   public static final String LIGHT_GRAY = "dyeLightGray";
   public static final String GRAY = "dyeGray";
   public static final String PINK = "dyePink";
   public static final String MAGENTA = "dyeMagenta";
   public static final String LIME = "dyeLime";
   public static final String ORANGE = "dyeOrange";
   public static final String PURPLE = "dyePurple";
   public static final String RED = "dyeRed";
   public static final String WHITE = "dyeWhite";
   public static final String YELLOW = "dyeYellow";
   public static final String CARROT = "cropCarrot";
   public static final String WHEAT = "cropWheat";
   public static final String SLIME_BALL = "slimeball";
   public static final String IRON_ORE = "oreIron";
   public static final String IRON_BLOCK = "blockIron";
   public static final String IRON_INGOT = "ingotIron";
   // fiel: bug original — GOLD_BLOCK declara "blockIron"
   public static final String GOLD_BLOCK = "blockIron";
   public static final String GOLD_INGOT = "ingotGold";
   public static final String GOLD_NUGGET = "nuggetGold";
   public static final String REDSTONE_ORE = "oreRedstone";
   public static final String REDSTONE = "dustRedstone";
   public static final String DIAMOND = "gemDiamond";
   public static final String TOMATO = "cropTomato";
   public static final String HEART_HERB = "cropHeartShapedHerb";
   public static final String TUTRIDIUM_ORE = "oreTutridium";
   public static final String TUTRIDIUM_BLOCK = "blockTutridium";
   public static final String TUTRIDIUM_GEM = "gemTutridium";
   public static final String TUTRIDIUM_ANY = "gemTutridiumAny";
   public static final String VIBRANIUM_ORE = "oreVibranium";
   public static final String VIBRANIUM_BLOCK = "blockVibraniumAlloy";
   public static final String VIBRANIUM_INGOT = "ingotVibraniumAlloy";
   public static final String TITANIUM_ORE = "oreTitanium";
   public static final String TITANIUM_BLOCK = "blockTitanium";
   public static final String TITANIUM_INGOT = "ingotTitanium";
   public static final String TITANIUM_NUGGET = "nuggetTitanium";
   public static final String GOLD_TITANIUM_BLOCK = "blockGoldTitanium";
   public static final String GOLD_TITANIUM_INGOT = "ingotGoldTitanium";
   public static final String GOLD_TITANIUM_NUGGET = "nuggetGoldTitanium";
   public static final String DWARF_STAR_ORE = "oreDwarfStar";
   public static final String DWARF_STAR_BLOCK = "blockDwarfStar";
   public static final String DWARF_STAR_ALLOY = "ingotDwarfStarAlloy";
   public static final String ETERNIUM_ORE = "oreEternium";
   public static final String ETERNIUM_BLOCK = "blockEternium";
   public static final String ETERNIUM_SHARD = "gemEternium";
   public static final String OLIVINE_ORE = "oreOlivine";
   public static final String OLIVINE_BLOCK = "blockOlivine";
   public static final String OLIVINE_DUST = "dustOlivine";
   public static final String OLIVINE = "gemOlivine";
   public static final String RAD_OLIVINE_BLOCK = "blockRadiantOlivine";
   public static final String RAD_OLIVINE_DUST = "dustRadiantOlivine";

   // fiel: colecao das receitas registradas (materializacao em datapack na fase 7)
   public static final List<NamedRecipe> RECIPES = new ArrayList<>();

   public SHRecipes() {
   }

   // fiel: register() original integral (ordem preservada)
   public static void register() {
      addRecipes("display_case", new RecipesDisplayCase(), Category.SHAPED, "after:minecraft:shapeless");
      addRecipes("tachyon_recharge", new RecipesTachyonRecharge(), Category.SHAPELESS, "after:minecraft:shapeless");
      addRecipes("gameboii_cartridge", new RecipesGameboiiCartridge(), Category.SHAPELESS, "after:minecraft:shapeless");
      addRecipe(
         new ItemStack(ModItems.velocityNine, 1),
         " E ",
         "TNB",
         " P ",
         'E',
         Items.ENDER_PEARL,
         'T',
         Items.GHAST_TEAR,
         'N',
         Items.NETHER_STAR,
         'B',
         Items.BLAZE_POWDER,
         'P',
         new ItemStack(Items.POTION)
      );
      addOreRecipe(new ItemStack(ModItems.vibraniumDisc, 4), "VV", "VV", 'V', "ingotVibraniumAlloy");
      addOreRecipe(ModItems.gunBase, "BB ", " WI", 'B', "blockIron", 'W', Blocks.IRON_BARS, 'I', "ingotIron");
      addOreRecipe(ModItems.rifleBase, "I  ", "II ", " BC", 'I', "ingotIron", 'C', new ItemStack(ModItems.subatomicBattery), 'B', "blockIron");
      addOreRecipe(new ItemStack(ModItems.swordBlade, 1), "  T", " T ", "T  ", 'T', "ingotTitanium");
      addOreRecipe(new ItemStack(ModItems.swordBlade, 1), "  T", " TT", "T  ", 'T', "ingotTitanium");
      addOreRecipe(ModItems.tachyonBattery, "DID", "ICI", "DID", 'D', "gemDiamond", 'I', "ingotIron", 'C', new ItemStack(ModBlocks.unstableQuantumMatter));
      addOreRecipe(new ItemStack(ModItems.tachyonPrototype), "IBI", "BCB", "IBI", 'I', "ingotIron", 'B', Blocks.IRON_BARS, 'C', ModItems.tachyonBattery);
      addOreRecipe(new ItemStack(ModItems.tachyonDevice), "GIG", "ICI", "GIG", 'G', "ingotGold", 'I', "ingotIron", 'C', ModItems.tachyonBattery);
      addOreRecipe(new ItemStack(ModItems.displayCase, 2), "SSS", "G G", "GSG", 'S', new ItemStack(Blocks.STONE_SLAB), 'G', "blockGlassWhite");
      addOreRecipe(
         ModItems.subatomicBattery,
         "ISI",
         "SDS",
         "ISI",
         'I',
         "ingotIron",
         'S',
         new ItemStack(ModBlocks.unstableQuantumMatter),
         'D',
         "ingotDwarfStarAlloy"
      );
      addOreRecipe(ModItems.tutridiumPickaxe, "TOT", " P ", " S ", 'T', "gemTutridium", 'O', Blocks.OBSIDIAN, 'P', Items.DIAMOND_PICKAXE, 'S', "stickWood");
      addOreRecipe(ModItems.tutridiumShovel, "T", "O", "S", 'T', "gemTutridium", 'O', Blocks.OBSIDIAN, 'S', Items.DIAMOND_SHOVEL);
      addOreRecipe(ModItems.electromagnet, "BBB", "VDV", "RRR", 'B', "blockIron", 'V', "ingotVibraniumAlloy", 'D', "ingotDwarfStarAlloy", 'R', "dustRedstone");
      addShapelessOreRecipe(ModItems.handle, "stickWood", "dyeBlack");
      addShapelessOreRecipe(new ItemStack(ModItems.vibraniumDisc), new ItemStack(ModItems.vibraniumDisc), "dyeRed");
      addShapelessOreRecipe(new ItemStack(ModItems.vibraniumDisc), new ItemStack(ModItems.vibraniumDisc), "dyeBlue");
      addShapelessOreRecipe(ModItems.metahumanLog, Items.BOOK, "dyeCyan", "dustRedstone");
      addShapelessRecipe(
         new ItemStack(ModItems.tachyonPrototype),
         new ItemStack(ModItems.tachyonPrototype),
         new ItemStack(ModBlocks.unstableQuantumMatter)
      );
      addShapelessRecipe(
         new ItemStack(ModItems.tachyonDevice),
         new ItemStack(ModItems.tachyonDevice),
         new ItemStack(ModBlocks.unstableQuantumMatter)
      );
      addOreRecipe(ModItems.suitDrive, "tTt", "tRt", " I ", 't', "nuggetTitanium", 'T', "ingotTitanium", 'R', "dustRedstone", 'I', "ingotIron");
      addOreRecipe(ModItems.iridescentGold, "gGg", "GSG", "gGg", 'g', "nuggetGold", 'G', "ingotGold", 'S', ModItems.creetleShell);
      addOreRecipe(ModItems.suitCore, "tDt", "DTD", "tDt", 't', "nuggetTitanium", 'D', "gemDiamond", 'T', "gemTutridiumAny");
      addRecipe(new ItemStack(ModBlocks.glassDisplayStand, 1), " # ", " # ", "---", '#', Blocks.GLASS, '-', new ItemStack(Blocks.STONE_SLAB));
      addRecipe(new ItemStack(ModBlocks.clayDisplayStand), " # ", " # ", "---", '#', Blocks.TERRACOTTA, '-', new ItemStack(Blocks.STONE_SLAB));
      addOreRecipe(
         ModBlocks.displayHologram,
         "rVr",
         "IQI",
         'r',
         "dustRedstone",
         'V',
         new ItemStack(ModItems.vibraniumDisc),
         'I',
         "ingotIron",
         'Q',
         new ItemStack(ModBlocks.unstableQuantumMatter)
      );

      // fiel: loop das madeiras (BlockWood 1.7 = 6 tipos) — planks 1.21.1 na mesma ordem
      Block[] woodTypes = new Block[]{
         Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.BIRCH_PLANKS, Blocks.JUNGLE_PLANKS, Blocks.ACACIA_PLANKS, Blocks.DARK_OAK_PLANKS
      };

      for (int i = 0; i < woodTypes.length; i++) {
         addRecipe(
            new ItemStack(ModBlocks.woodDisplayStand), " # ", " # ", "---", '#', new ItemStack(woodTypes[i]), '-', new ItemStack(Blocks.STONE_SLAB)
         );
      }

      String[] dyes = new String[]{
         "dyeBlack",
         "dyeRed",
         "dyeGreen",
         "dyeBrown",
         "dyeBlue",
         "dyePurple",
         "dyeCyan",
         "dyeLightGray",
         "dyeGray",
         "dyePink",
         "dyeLime",
         "dyeYellow",
         "dyeLightBlue",
         "dyeMagenta",
         "dyeOrange",
         "dyeWhite"
      };

      // fiel: metas 0-15 de lã/argila tingida (ordem de corantes do 1.7) — blocos 1.21.1 correspondentes
      Block[] wools = new Block[]{
         Blocks.WHITE_WOOL,
         Blocks.ORANGE_WOOL,
         Blocks.MAGENTA_WOOL,
         Blocks.LIGHT_BLUE_WOOL,
         Blocks.YELLOW_WOOL,
         Blocks.LIME_WOOL,
         Blocks.PINK_WOOL,
         Blocks.GRAY_WOOL,
         Blocks.LIGHT_GRAY_WOOL,
         Blocks.CYAN_WOOL,
         Blocks.PURPLE_WOOL,
         Blocks.BLUE_WOOL,
         Blocks.BROWN_WOOL,
         Blocks.GREEN_WOOL,
         Blocks.RED_WOOL,
         Blocks.BLACK_WOOL
      };
      Block[] stainedClays = new Block[]{
         Blocks.WHITE_TERRACOTTA,
         Blocks.ORANGE_TERRACOTTA,
         Blocks.MAGENTA_TERRACOTTA,
         Blocks.LIGHT_BLUE_TERRACOTTA,
         Blocks.YELLOW_TERRACOTTA,
         Blocks.LIME_TERRACOTTA,
         Blocks.PINK_TERRACOTTA,
         Blocks.GRAY_TERRACOTTA,
         Blocks.LIGHT_GRAY_TERRACOTTA,
         Blocks.CYAN_TERRACOTTA,
         Blocks.PURPLE_TERRACOTTA,
         Blocks.BLUE_TERRACOTTA,
         Blocks.BROWN_TERRACOTTA,
         Blocks.GREEN_TERRACOTTA,
         Blocks.RED_TERRACOTTA,
         Blocks.BLACK_TERRACOTTA
      };

      for (int i = 0; i < 16; i++) {
         addRecipe(
            new ItemStack(ModBlocks.displayStand), " # ", " # ", "---", '#', new ItemStack(wools[i]), '-', new ItemStack(Blocks.STONE_SLAB)
         );
         addRecipe(
            new ItemStack(ModBlocks.clayDisplayStand), " # ", " # ", "---", '#', new ItemStack(stainedClays[i]), '-', new ItemStack(Blocks.STONE_SLAB)
         );
         addShapelessOreRecipe(new ItemStack(ModItems.suitDrive), new ItemStack(ModItems.suitDrive), dyes[i]);
      }

      dyes = new String[]{"dyeBlack", "dyeCyan", "dyeLime", "dyeOrange", "dyePurple", "dyeRed", "dyeWhite", "dyeYellow"};

      for (GameboiiColor color : GameboiiColor.values()) {
         addOreRecipe(
            new ItemStack(ModItems.gameboii),
            "ddd",
            "TDT",
            "T T",
            'd',
            dyes[color.ordinal()],
            'T',
            "ingotTitanium",
            'D',
            "ingotDwarfStarAlloy"
         );
      }

      String[] materials = new String[]{"ingotGold", "ingotGoldTitanium", "ingotVibraniumAlloy", "ingotDwarfStarAlloy"};
      addOreRecipe(new ItemStack(ModItems.suitUpgrade), "III", " T ", "III", 'I', "ingotIron", 'T', "gemTutridiumAny");

      for (int i = 0; i < materials.length; i++) {
         addOreRecipe(
            new ItemStack(ModItems.suitUpgrade),
            "III",
            "UTU",
            "III",
            'I',
            materials[i],
            'U',
            new ItemStack(ModItems.suitUpgrade),
            'T',
            "gemTutridiumAny"
         );
      }

      addOreRecipe(
         ModBlocks.treadmill, "IDI", "BQI", "IDI", 'I', "ingotIron", 'D', "gemDiamond", 'B', "blockIron", 'Q', new ItemStack(Blocks.STONE_SLAB)
      );
      addOreRecipe(ModBlocks.suitFabricator, "GTG", "tWt", "tTt", 'G', "gemTutridium", 'T', "blockTitanium", 't', "ingotTitanium", 'W', "blockGlassColorless");
      addOreRecipe(
         ModBlocks.cosmicFabricator,
         "GFG",
         "tEt",
         "GTG",
         'G',
         "ingotGold",
         'F',
         ModBlocks.suitFabricator,
         'E',
         ModBlocks.superchargedEternium,
         'T',
         "blockTutridium",
         't',
         "gemTutridium"
      );
      addOreRecipe(
         ModBlocks.suitDatabase,
         "SGS",
         "ITI",
         "ICI",
         'S',
         new ItemStack(Blocks.STONE_SLAB),
         'G',
         "gemTutridium",
         'I',
         "ingotIron",
         'T',
         Blocks.CRAFTING_TABLE,
         'C',
         "stone"
      );
      addOreRecipe(ModBlocks.suitIterator, "ITI", "VRV", "VRV", 'I', "ingotIron", 'T', "gemTutridium", 'V', "ingotVibraniumAlloy", 'R', "dustRedstone");
      addOreRecipe(ModBlocks.alloySmeltery, "STS", "TFT", "STS", 'S', "stone", 'T', "ingotTitanium", 'F', Blocks.FURNACE);
      addOreRecipe(
         ModBlocks.suitAugmentor,
         "DTD",
         "gAg",
         "SGS",
         'D',
         "ingotDwarfStarAlloy",
         'T',
         "gemTutridium",
         'A',
         Blocks.ANVIL,
         'g',
         "ingotGoldTitanium",
         'G',
         "blockGoldTitanium",
         'S',
         "stone"
      );
      addOreRecipe(
         ModBlocks.bulletPress,
         "tTt",
         "PRP",
         "TAT",
         't',
         "ingotTitanium",
         'T',
         "blockTitanium",
         'P',
         Blocks.PISTON,
         'R',
         "dustRedstone",
         'A',
         Blocks.ANVIL
      );
      addShapelessRecipe(new ItemStack(ModBlocks.iceLayer, 16), Blocks.PACKED_ICE);
      addRecipe(new ItemStack(ModBlocks.nexusBricks, 8), "#-#", "-#-", "#-#", '#', Blocks.STONE_BRICKS, '-', ModBlocks.eterniumStone);
      addRecipe(new ItemStack(ModBlocks.nexusBrickSlab, 6), "###", '#', ModBlocks.nexusBricks);
      addRecipe(new ItemStack(ModBlocks.nexusBrickStairs, 4), "#  ", "## ", "###", '#', ModBlocks.nexusBricks);
      addRecipe(new ItemStack(ModBlocks.quantumMatterBricks, 4), "##", "##", '#', ModBlocks.quantumMatter);
      addRecipe(new ItemStack(ModBlocks.quantumMatterBrickSlab, 6), "###", '#', ModBlocks.quantumMatterBricks);
      addRecipe(new ItemStack(ModBlocks.quantumMatterBrickStairs, 4), "#  ", "## ", "###", '#', ModBlocks.quantumMatterBricks);

      for (int i = 0; i < 3; i++) {
         addRecipe(
            new ItemStack(ModBlocks.unstableQuantumMatterBricks, 4),
            "#U",
            "U#",
            '#',
            ModBlocks.quantumMatter,
            'U',
            new ItemStack(ModBlocks.unstableQuantumMatter)
         );
      }

      addSmelting(ModBlocks.cobbledLunarRock, new ItemStack(ModBlocks.lunarRock), 0.1F);
      addRecipe(new ItemStack(ModBlocks.compactedLunarSoil), "##", "##", '#', ModBlocks.lunarSoil);
      addRecipe(new ItemStack(ModBlocks.cobbledLunarRockSlab, 6), "###", '#', ModBlocks.cobbledLunarRock);
      addRecipe(new ItemStack(ModBlocks.cobbledLunarRockStairs, 4), "#  ", "## ", "###", '#', ModBlocks.cobbledLunarRock);
      addRecipe(new ItemStack(ModBlocks.lunarRockBricks, 4), "##", "##", '#', ModBlocks.lunarRock);
      addRecipe(new ItemStack(ModBlocks.lunarRockBricks, 4), "##", "##", '#', new ItemStack(ModBlocks.lunarRockBricks));
      addRecipe(new ItemStack(ModBlocks.lunarRockBricks), "#", "#", '#', ModBlocks.lunarRockBrickSlab);
      addRecipe(new ItemStack(ModBlocks.lunarRockBrickSlab, 6), "###", '#', new ItemStack(ModBlocks.lunarRockBricks));
      addRecipe(new ItemStack(ModBlocks.lunarRockBrickStairs, 4), "#  ", "## ", "###", '#', new ItemStack(ModBlocks.lunarRockBricks));
      addShapelessRecipe(new ItemStack(ModBlocks.moonshroomBricks, 4), ModBlocks.moonshroomStem);
      addRecipe(new ItemStack(ModBlocks.moonshroomBricks), "##", "##", '#', ModBlocks.moonshroom);
      addRecipe(new ItemStack(ModBlocks.moonshroomBrickSlab, 6), "###", '#', ModBlocks.moonshroomBricks);
      addRecipe(new ItemStack(ModBlocks.moonshroomBrickStairs, 4), "#  ", "## ", "###", '#', ModBlocks.moonshroomBricks);
      addRecipe(new ItemStack(ModItems.moonshroomRod, 4), "#", "#", '#', ModBlocks.moonshroomBricks);
      addMaterialRecipes();
      addWeaponRecipes();
      addArrowRecipes();
      addPizzaRecipes();
   }

   // fiel: addMaterialRecipes() original integral
   private static void addMaterialRecipes() {
      addMaterialRecipes(ModItems.tutridiumGem, ModBlocks.tutridiumBlock, ModBlocks.tutridiumOre, 1.0F);
      addMaterialRecipes(ModItems.crystallineTutrite, ModBlocks.crystallineTutriteBlock.asItem());
      addMaterialRecipes(ModItems.vibraniumIngot, ModBlocks.vibraniumBlock.asItem());
      addMaterialRecipes(ModItems.titaniumIngot, ModBlocks.titaniumBlock, ModBlocks.titaniumOre, 1.0F);
      addMaterialRecipes(ModItems.titaniumNugget, ModItems.titaniumIngot);
      addMaterialRecipes(ModItems.goldTitaniumIngot, ModBlocks.goldTitaniumBlock.asItem());
      addMaterialRecipes(ModItems.goldTitaniumNugget, ModItems.goldTitaniumIngot);
      addMaterialRecipes(ModItems.dwarfStarAlloy, ModBlocks.dwarfStarBlock.asItem());
      addMaterialRecipes(ModItems.eterniumShard, ModBlocks.eterniumBlock, ModBlocks.eterniumOre, 2.0F);
      addMaterialRecipes(ModItems.iridescentGold, ModBlocks.iridescentGoldBlock.asItem());
      addShapelessOreRecipe(new ItemStack(ModItems.radiantOlivineDust), "dustOlivine", "dustRedstone");
      addMaterialRecipes(ModItems.olivine, ModBlocks.olivineBlock.asItem());
      addMaterialRecipes(ModItems.olivineDust, ModBlocks.packedOlivine.asItem());
      addMaterialRecipes(ModItems.radiantOlivineDust, ModBlocks.radiantOlivineBlock.asItem());
      addSmelting(ModBlocks.vibraniumOre, new ItemStack(ModItems.rawVibranium), 1.0F);
      addSmelting(ModBlocks.dwarfStarOre, new ItemStack(ModItems.rawDwarfStar), 1.0F);
      addSmelting(ModBlocks.tutriteOre, new ItemStack(ModItems.rawTutrite), 1.0F);
      addSmelting(ModBlocks.lunarIronOre, new ItemStack(Items.IRON_INGOT), 0.6F);
      addSmelting(ModBlocks.lunarTitaniumOre, new ItemStack(ModItems.titaniumIngot), 0.9F);
      addSmelting(ModBlocks.lunarRedstoneOre, new ItemStack(Items.REDSTONE), 0.5F);
      addSmelting(ModBlocks.lunarOlivineOre, new ItemStack(ModItems.olivine), 0.1F);
      addSmelting(ModBlocks.olivineOre, new ItemStack(ModItems.olivine), 0.7F);
      addSmelting(ModItems.creetleShell, new ItemStack(ModItems.creetleChip), 0.4F);
      AlloyRecipes.INSTANCE.addAlloyRecipe(Items.IRON_INGOT, ModItems.titaniumIngot, new ItemStack(ModItems.goldTitaniumIngot), 1.0F);
      AlloyRecipes.INSTANCE.addAlloyRecipe(ModItems.rawVibranium, Items.IRON_INGOT, new ItemStack(ModItems.vibraniumIngot), 1.0F);
      AlloyRecipes.INSTANCE.addAlloyRecipe(new ItemStack(ModItems.rawDwarfStar, 2), Items.GOLD_INGOT, new ItemStack(ModItems.dwarfStarAlloy, 2), 1.0F);
      AlloyRecipes.INSTANCE.addAlloyRecipe(new ItemStack(ModItems.rawTutrite, 2), Items.EMERALD, new ItemStack(ModItems.crystallineTutrite), 1.0F);
      AlloyRecipes.INSTANCE.addAlloyRecipe(new ItemStack(ModItems.rawTutrite, 2), ModItems.olivine, new ItemStack(ModItems.crystallineTutrite), 1.0F);
      AlloyRecipes.INSTANCE.addAlloyRecipe(new ItemStack(ModItems.olivineDust, 4), Items.QUARTZ, new ItemStack(ModItems.olivine), 1.0F);
   }

   // fiel: addMaterialRecipes(item, compressed) — 9x / 3x3
   private static void addMaterialRecipes(Item item, Item compressed) {
      addShapelessRecipe(new ItemStack(item, 9), compressed);
      addRecipe(new ItemStack(compressed), "###", "###", "###", '#', item);
   }

   // fiel: addMaterialRecipes(item, block, ore, xp) — smelting do minério + comprimido
   private static void addMaterialRecipes(Item item, Block block, Block ore, float xp) {
      if (ore != null) {
         addSmelting(ore, new ItemStack(item), xp);
      }

      addMaterialRecipes(item, block.asItem());
   }

   // fiel: addWeaponRecipes() original integral
   private static void addWeaponRecipes() {
      addRecipes("auto_quiver", new RecipesAutomaticQuiver(), Category.SHAPELESS, "after:minecraft:shapeless");
      addRecipes("bow_repair", new RecipesBowRepair(), Category.SHAPELESS, "after:minecraft:shapeless");
      addRecipes("dual_item", new RecipesDualItem(), Category.SHAPELESS, "after:minecraft:shapeless");
      addRecipes("chokuto_katana", new RecipesChokutoKatana(), Category.SHAPELESS, "after:minecraft:shapeless");
      addRecipes("empty_gun", new RecipesEmptyGun(), Category.SHAPELESS, "after:minecraft:shapeless");
      addOreRecipe(ModItems.flashRing, "NGN", "N N", "NNN", 'N', "nuggetGold", 'G', "ingotGold");
      addOreRecipe(ModItems.quiver, "GLI", "L L", "LL ", 'G', "dyeGreen", 'L', Items.LEATHER, 'I', "ingotIron");
      addOreRecipe(ModItems.compoundBow, "WII", "I S", "ISS", 'W', "stickWood", 'I', "ingotIron", 'S', Items.STRING);
      addOreRecipe(
         ModItems.captainAmericasShield,
         " W ",
         "RVR",
         " B ",
         'R',
         new ItemStack(ModItems.vibraniumDisc),
         'W',
         new ItemStack(ModItems.vibraniumDisc),
         'B',
         new ItemStack(ModItems.vibraniumDisc),
         'V',
         "ingotVibraniumAlloy"
      );
      addOreRecipe(new ItemStack(ModItems.katana), "B", "H", "G", 'B', new ItemStack(ModItems.swordBlade), 'H', ModItems.handle, 'G', "nuggetGold");
      addOreRecipe(new ItemStack(ModItems.scimitar), "B", "S", 'B', new ItemStack(ModItems.swordBlade), 'S', "stickWood");
      addOreRecipe(new ItemStack(ModItems.scimitar), " B", "S ", 'B', new ItemStack(ModItems.swordBlade), 'S', "stickWood");
      addShapelessRecipe(new ItemStack(ModItems.chokuto), ModItems.katana);
      addRecipe(new ItemStack(ModItems.tacticalTonfa), "HHO", "  H", 'H', ModItems.handle, 'O', Blocks.OBSIDIAN);
      addOreRecipe(ModItems.boStaff, "  H", " I ", "H  ", 'H', ModItems.handle, 'I', "ingotIron");
      addOreRecipe(ModItems.ruptureScythe, "TTT", " I ", "I  ", 'T', "ingotTitanium", 'I', "ingotIron");
      addOreRecipe(ModItems.coldGun, "CI ", " GI", " BI", 'C', Blocks.ICE, 'I', "ingotIron", 'G', ModItems.gunBase, 'B', Blocks.STONE_BUTTON);
      addOreRecipe(ModItems.heatGun, "CI ", "BGI", " I ", 'C', Items.BLAZE_POWDER, 'I', "ingotIron", 'G', ModItems.gunBase, 'B', Blocks.STONE_BUTTON);
      addOreRecipe(
         ModItems.ripsGun,
         "IC ",
         " GI",
         " BI",
         'C',
         new ItemStack(ModItems.subatomicBattery),
         'I',
         "ingotIron",
         'G',
         ModItems.gunBase,
         'B',
         Blocks.STONE_BUTTON
      );
      addOreRecipe(
         ModItems.chronosRifle,
         "RI ",
         " GI",
         " BC",
         'R',
         ModItems.rifleBase,
         'I',
         "ingotIron",
         'G',
         ModItems.gunBase,
         'B',
         Blocks.STONE_BUTTON,
         'C',
         new ItemStack(ModItems.subatomicBattery)
      );
      addOreRecipe(
         ModItems.grapplingGun,
         "OI ",
         "LGI",
         "BW ",
         'I',
         "ingotIron",
         'O',
         "blockIron",
         'L',
         Items.LEAD,
         'G',
         ModItems.gunBase,
         'B',
         Blocks.STONE_BUTTON,
         'W',
         new ItemStack(Blocks.SPRUCE_PLANKS)
      );
      addShapelessRecipe(new ItemStack(ModItems.quiver), new ItemStack(ModItems.quiver), Blocks.HOPPER);
      addShapelessRecipe(
         new ItemStack(ModItems.compoundBow), ItemCompoundBow.setBroken(new ItemStack(ModItems.compoundBow), true), Items.STRING
      );
      addOreRecipe(ModItems.ammoBag, " IL", "L L", " L ", 'I', "dyeBlack", 'L', Items.LEATHER);
   }

   // fiel: addArrowRecipes() original integral
   private static void addArrowRecipes() {
      addRecipes("firework_arrow", new RecipesFireworkArrow(), Category.SHAPELESS, "after:minecraft:shapeless");
      addRecipes("vial_arrow", new RecipesVialArrow(), Category.SHAPELESS, "after:minecraft:shapeless");
      addArrowRecipe(4, ArrowTypeManager.NORMAL, "ingotIron", "dyeGreen", 4, Items.ARROW);
      addArrowRecipe(3, ArrowTypeManager.NORMAL, ArrowTypeManager.TRIPLE);
      addArrowRecipe(1, ArrowTypeManager.EXPLOSIVE, ArrowTypeManager.NORMAL, 2, Items.GUNPOWDER);
      addArrowRecipe(3, ArrowTypeManager.EXPLOSIVE, ArrowTypeManager.TRIPLE_EXPL);
      addArrowRecipe(2, ArrowTypeManager.GRAPPLE, 2, ArrowTypeManager.NORMAL, Items.LEAD, Blocks.STICKY_PISTON);
      addArrowRecipe(1, ArrowTypeManager.TRIPLE, 3, ArrowTypeManager.NORMAL);
      addArrowRecipe(1, ArrowTypeManager.CARROT, ArrowTypeManager.NORMAL, "cropCarrot");
      addArrowRecipe(1, ArrowTypeManager.FIREWORK, ArrowTypeManager.NORMAL, Items.FIREWORK_ROCKET);
      addArrowRecipe(1, ArrowTypeManager.FIRE_CHARGE, ArrowTypeManager.NORMAL, Items.FIRE_CHARGE);
      addArrowRecipe(1, ArrowTypeManager.CACTUS, ArrowTypeManager.EXPLOSIVE, 2, Blocks.CACTUS);
      addArrowRecipe(1, ArrowTypeManager.BOXING_GLOVE, ArrowTypeManager.NORMAL, Blocks.WHITE_WOOL, Items.LEATHER);
      addArrowRecipe(1, ArrowTypeManager.TORCH, ArrowTypeManager.NORMAL, Blocks.TORCH);
      addArrowRecipe(2, ArrowTypeManager.VIBRANIUM, 2, ArrowTypeManager.NORMAL, "ingotVibraniumAlloy");
      addArrowRecipe(1, ArrowTypeManager.PHANTOM, ArrowTypeManager.NORMAL, 3, new ItemStack(ModBlocks.unstableQuantumMatter));
      addArrowRecipe(1, ArrowTypeManager.PUFFERFISH, ArrowTypeManager.NORMAL, new ItemStack(Items.PUFFERFISH));
      addArrowRecipe(1, ArrowTypeManager.EXPL_PUFFERF, ArrowTypeManager.EXPLOSIVE, new ItemStack(Items.PUFFERFISH));
      addArrowRecipe(1, ArrowTypeManager.EXPL_PUFFERF, ArrowTypeManager.PUFFERFISH, 2, Items.GUNPOWDER);
      addArrowRecipe(1, ArrowTypeManager.VINE, ArrowTypeManager.NORMAL, 2, Blocks.VINE, Items.STRING);
      addArrowRecipe(2, ArrowTypeManager.SMOKE_BOMB, 2, ArrowTypeManager.NORMAL, "ingotIron", Blocks.FURNACE, Items.COAL);
      addArrowRecipe(1, ArrowTypeManager.SLIME, ArrowTypeManager.NORMAL, "slimeball");
      addArrowRecipe(1, ArrowTypeManager.TRIPLE_EXPL, 3, ArrowTypeManager.EXPLOSIVE);
      addArrowRecipe(1, ArrowTypeManager.ENDER_PEARL, ArrowTypeManager.NORMAL, Items.ENDER_PEARL);
      addArrowRecipe(2, ArrowTypeManager.TUTRIDIUM, 2, ArrowTypeManager.NORMAL, "gemTutridium");
      addArrowRecipe(1, ArrowTypeManager.EXCESSIVE, ArrowTypeManager.NORMAL, Items.GOLDEN_SWORD);
      addArrowRecipe(1, ArrowTypeManager.GROSS, ArrowTypeManager.NORMAL, 2, Items.NETHER_WART);
      addArrowRecipe(1, ArrowTypeManager.GLITCH, ArrowTypeManager.PHANTOM, Items.ENDER_PEARL);
      addArrowRecipe(1, ArrowTypeManager.GLITCH, ArrowTypeManager.ENDER_PEARL, 3, new ItemStack(ModBlocks.unstableQuantumMatter));
      addArrowRecipe(1, ArrowTypeManager.BLAZE, ArrowTypeManager.NORMAL, Items.BLAZE_POWDER);
      addArrowRecipe(1, ArrowTypeManager.PULSE, ArrowTypeManager.NORMAL, Blocks.REDSTONE_TORCH);
      addArrowRecipe(1, ArrowTypeManager.DETONATOR, ArrowTypeManager.NORMAL, Blocks.TNT, "dustRedstone");
      addArrowRecipe(4, ArrowTypeManager.FIREBALL, 4, ArrowTypeManager.NORMAL, 4, Items.GUNPOWDER, Items.LAVA_BUCKET);
   }

   // fiel: addArrowRecipe(int, ArrowType, Object...) — shapeless com collect()
   public static void addArrowRecipe(int outputAmount, ArrowType result, Object... objects) {
      addShapelessOreRecipe(result.makeItem(outputAmount), collect(objects));
   }

   // fiel: collect(Object...) — expansão de repetição/tipos (ArrowType→makeItem, Number→repeat)
   public static Object[] collect(Object... objects) {
      List<Object> list = new ArrayList<>();
      int repeat = 1;

      for (Object object : objects) {
         Object obj = object;
         if (obj instanceof ArrowType) {
            obj = ((ArrowType)obj).makeItem();
         }

         if (obj instanceof ItemStack || obj instanceof Item || obj instanceof Block || obj instanceof String) {
            for (int j = 0; j < repeat; j++) {
               list.add(obj);
            }

            repeat = 1;
         } else if (obj instanceof Number) {
            repeat = ((Number)obj).intValue();
         }
      }

      return list.toArray();
   }

   // fiel: addPizzaRecipes() original integral
   private static void addPizzaRecipes() {
      addRecipes("pizza_boxing", new RecipesPizzaBox(), Category.SHAPED, "after:minecraft:shaped");
      PizzaRecipes.INSTANCE.register();
      addShapelessOreRecipe(
         new ItemStack(ModItems.pizzaDough, 3), "cropWheat", "cropWheat", "cropWheat", "cropWheat", Items.SUGAR, Items.WATER_BUCKET
      );
      addShapelessOreRecipe(ModItems.tomatoSauce, Items.BOWL, "cropTomato", "cropTomato", Items.SUGAR);
      addShapelessOreRecipe(ModItems.tomatoSeeds, "cropTomato");
      addRecipe(new ItemStack(ModBlocks.pizzaOven), "BBB", "B B", "SSS", 'B', Blocks.BRICKS, 'S', Blocks.STONE_BRICKS);
      addRecipe(new ItemStack(ModItems.pizzaBottom), " T ", "DDD", 'T', ModItems.tomatoSauce, 'D', ModItems.pizzaDough);
      addRecipe(new ItemStack(ModBlocks.boxedPizza), "ppp", "pPp", "ppp", 'p', Items.PAPER, 'P', ModBlocks.pizza);
   }

   // fiel: addRecipes(String, IRecipe, Category, dependencies) — RecipeSorter 1.7 → colecao nomeada (fase 7)
   private static void addRecipes(String name, SHRecipe recipe, Category category, String dependencies) {
      RECIPES.add(new NamedRecipe(ResourceLocation.fromNamespaceAndPath(FiskHeroes.MODID, name), recipe, category, dependencies));
   }

   // fiel: GameRegistry.addRecipe(ItemStack, Object...) (shaped vanilla, sem OreDictionary)
   private static void addRecipe(ItemStack result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPED, result, recipe));
   }

   // fiel: GameRegistry.addShapelessRecipe(ItemStack, Object...)
   private static void addShapelessRecipe(ItemStack result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPELESS, result, recipe));
   }

   // fiel: GameRegistry.addSmelting(input, result, xp)
   private static void addSmelting(Object input, ItemStack result, float xp) {
      RECIPES.add(new NamedRecipe(null, null, Category.SMELTING, result, new Object[]{input}, xp));
   }

   // fiel: addOreRecipe (ShapedOreRecipe 1.7 → colecao nomeada, fase 7)
   private static void addOreRecipe(Item result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPED, result, recipe));
   }

   private static void addOreRecipe(Block result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPED, result, recipe));
   }

   private static void addOreRecipe(ItemStack result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPED, result, recipe));
   }

   // fiel: addShapelessOreRecipe (ShapelessOreRecipe 1.7 → colecao nomeada, fase 7)
   private static void addShapelessOreRecipe(Item result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPELESS, result, recipe));
   }

   private static void addShapelessOreRecipe(Block result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPELESS, result, recipe));
   }

   private static void addShapelessOreRecipe(ItemStack result, Object... recipe) {
      RECIPES.add(new NamedRecipe(null, null, Category.SHAPELESS, result, recipe));
   }

   // fiel: RecipeSorter.Category (1.7.10) + SMELTING (GameRegistry.addSmelting)
   public enum Category {
      SHAPED,
      SHAPELESS,
      SMELTING
   }

   // fiel: registro de receita (nome/receita especial/categoria/dependências/resultado/ingredientes/xp de fornalha)
   public static class NamedRecipe {
      public final ResourceLocation name;
      public final SHRecipe special;
      public final Category category;
      public final String dependencies;
      public final Object result;
      public final Object[] ingredients;
      public final float experience;

      public NamedRecipe(ResourceLocation name, SHRecipe special, Category category, String dependencies) {
         this.name = name;
         this.special = special;
         this.category = category;
         this.dependencies = dependencies;
         this.result = null;
         this.ingredients = null;
         this.experience = 0.0F;
      }

      public NamedRecipe(ResourceLocation name, SHRecipe special, Category category, Object result, Object[] ingredients) {
         this(name, special, category, result, ingredients, 0.0F);
      }

      public NamedRecipe(ResourceLocation name, SHRecipe special, Category category, Object result, Object[] ingredients, float experience) {
         this.name = name;
         this.special = special;
         this.category = category;
         this.dependencies = null;
         this.result = result;
         this.ingredients = ingredients;
         this.experience = experience;
      }
   }
}
