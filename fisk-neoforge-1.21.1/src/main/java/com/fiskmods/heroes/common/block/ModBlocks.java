package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.item.ItemCreetleJar;
import com.fiskmods.heroes.common.item.ItemDisplayStand;
import com.fiskmods.heroes.common.item.ItemIceLayer;
import com.fiskmods.heroes.common.item.ItemMoonshroom;
import com.fiskmods.heroes.common.item.ItemMultiTexture;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ItemSlab;
import com.fiskmods.heroes.common.item.ItemSuitFabricator;
import com.fiskmods.heroes.common.item.ItemTreadmill;
import com.fiskmods.heroes.common.item.ItemUnstableQM;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import com.fiskmods.heroes.common.tileentity.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;

/**
 * Port fiel de ModBlocks (1.7.10) para NeoForge 1.21.1.
 * TODOS os 70 blocos registrados com os nomes originais identicos (fiskheroes:<nome>).
 * Valores de hardness/resistance/lightLevel originais preservados integralmente.
 */
public class ModBlocks {
   public static Block tutridiumOre;
   public static Block tutridiumStone;
   public static Block vibraniumOre;
   public static Block titaniumOre;
   public static Block dwarfStarOre;
   public static Block olivineOre;
   public static Block eterniumOre;
   public static Block eterniumStone;
   public static Block tutridiumBlock;
   public static Block crystallineTutriteBlock;
   public static Block iridescentGoldBlock;
   public static Block vibraniumBlock;
   public static Block titaniumBlock;
   public static Block goldTitaniumBlock;
   public static Block dwarfStarBlock;
   public static Block olivineBlock;
   public static Block packedOlivine;
   public static Block eterniumBlock;
   public static Block superchargedEternium;
   public static Block nexusBricks;
   public static Block nexusBrickStairs;
   public static Block nexusBrickDoubleSlab;
   public static Block nexusBrickSlab;
   public static Block nexusSoil;
   public static Block quantumMatter;
   public static Block unstableQuantumMatter;
   public static Block quantumMatterBricks;
   public static Block quantumMatterBrickStairs;
   public static Block quantumMatterBrickDoubleSlab;
   public static Block quantumMatterBrickSlab;
   public static Block unstableQuantumMatterBricks;
   public static Block densityAnomaly;
   public static Block tutriteOre;
   public static Block lunarSoil;
   public static Block compactedLunarSoil;
   public static Block lunarRock;
   public static Block cobbledLunarRock;
   public static Block cobbledLunarRockStairs;
   public static Block cobbledLunarRockDoubleSlab;
   public static Block cobbledLunarRockSlab;
   public static Block lunarRockBricks;
   public static Block lunarRockBrickStairs;
   public static Block lunarRockBrickDoubleSlab;
   public static Block lunarRockBrickSlab;
   public static Block lunarIronOre;
   public static Block lunarTitaniumOre;
   public static Block lunarRedstoneOre;
   public static Block litLunarRedstoneOre;
   public static Block lunarOlivineOre;
   public static Block radiantOlivineBlock;
   public static Block moonshroom;
   public static Block moonshroomCap;
   public static Block moonshroomStem;
   public static Block moonshroomBricks;
   public static Block moonshroomBrickStairs;
   public static Block moonshroomBrickDoubleSlab;
   public static Block moonshroomBrickSlab;
   public static Block iceLayer;
   public static Block frostedIce;
   public static Block suitDatabase;
   public static Block suitFabricator;
   public static Block cosmicFabricator;
   public static Block suitIterator;
   public static Block alloySmelteryLit;
   public static Block alloySmeltery;
   public static Block suitAugmentor;
   public static Block weaponCrate;
   public static Block bulletPress;
   public static Block displayStand;
   public static Block displayStandTop;
   public static Block glassDisplayStand;
   public static Block glassDisplayStandTop;
   public static Block clayDisplayStand;
   public static Block clayDisplayStandTop;
   public static Block woodDisplayStand;
   public static Block woodDisplayStandTop;
   public static Block displayHologram;
   public static Block pizzaOvenLit;
   public static Block pizzaOven;
   public static Block pizza;
   public static Block boxedPizza;
   public static Block tomatoPlant;
   public static Block heartShapedHerb;
   public static Block creetleJar;
   public static Block torchUnlit;
   public static Block radiantOlivineDust;
   public static Block radiantOlivineDust2;
   public static Block quantumMatterSlabDummy; // nao registrado (placeholder fiel)

   public static Block treadmill;

   public ModBlocks() {
   }

   public static void register() {
      RegistryBuilder.setDomain("fiskheroes");
      RegistryBuilder.setDefaultTab(FiskHeroes.TAB_BLOCKS);
      tutridiumOre = RegistryBuilder.block("tutridium_ore").ore("oreTutridium").register(new BlockOreSH.Tutridium());
      tutridiumStone = RegistryBuilder.block("tutridium_stone").register(new BlockTutridiumStone());
      vibraniumOre = RegistryBuilder.block("vibranium_ore").ore("oreVibranium").register(new BlockVibraniumOre());
      titaniumOre = RegistryBuilder.block("titanium_ore").ore("oreTitanium").register(new BlockOreSH.Titanium());
      dwarfStarOre = RegistryBuilder.block("dwarf_star_ore").ore("oreDwarfStar").register(new BlockOreSH.DwarfStar());
      olivineOre = RegistryBuilder.block("olivine_ore").ore("oreOlivine").register(new BlockOreSH.Olivine());
      eterniumOre = RegistryBuilder.block("eternium_ore").ore("oreEternium").register(new BlockOreSH.Eternium());
      eterniumStone = RegistryBuilder.block("eternium_stone").register(new BlockSH(Material.rock, 5.0F, 3000.0F));
      tutridiumBlock = RegistryBuilder.block("tutridium_block").ore("blockTutridium").register(new BlockCompressedSH.Tutridium());
      crystallineTutriteBlock = RegistryBuilder.block("crystalline_tutrite_block").register(new BlockCompressedSH.Tutrite());
      iridescentGoldBlock = RegistryBuilder.block("iridescent_gold_block").register(new BlockCompressedSH.IridescentGold());
      vibraniumBlock = RegistryBuilder.block("vibranium_block").ore("blockVibraniumAlloy").register(new BlockCompressedSH.Vibranium());
      titaniumBlock = RegistryBuilder.block("titanium_block").ore("blockTitanium").register(new BlockCompressedSH.Titanium());
      goldTitaniumBlock = RegistryBuilder.block("gold_titanium_block").ore("blockGoldTitanium").register(new BlockCompressedSH.GoldTitanium());
      dwarfStarBlock = RegistryBuilder.block("dwarf_star_block").ore("blockDwarfStar").register(new BlockDwarfStar());
      olivineBlock = RegistryBuilder.block("olivine_block").ore("blockOlivine").register(new BlockSH(Material.rock, 3.0F, 5.0F));
      packedOlivine = RegistryBuilder.block("packed_olivine").register(new BlockSH(Material.rock, 2.0F, 5.0F, -1.0F, SoundType.STONE));
      eterniumBlock = RegistryBuilder.block("eternium_block").ore("blockEternium").register(new BlockCompressedSH.Eternium());
      superchargedEternium = RegistryBuilder.block("supercharged_eternium").register(new BlockSCEternium());
      nexusBricks = RegistryBuilder.block("nexus_bricks").register(new BlockNexusBricks(3.0F, 100.0F));
      nexusBrickStairs = RegistryBuilder.block("nexus_brick_stairs").register(new BlockModStairs(nexusBricks, 0));
      nexusBrickDoubleSlab = new BlockModSlab.NexusBricks(true, 3.0F, 100.0F);
      nexusBrickSlab = new BlockModSlab.NexusBricks(false, 3.0F, 100.0F);
      RegistryBuilder.block("nexus_brick_double_slab").item(t -> new ItemSlab(t, nexusBrickSlab, (Block)t, true)).register(nexusBrickDoubleSlab);
      RegistryBuilder.block("nexus_brick_slab").item(t -> new ItemSlab(t, (Block)t, nexusBrickDoubleSlab, false)).register(nexusBrickSlab);
      nexusSoil = RegistryBuilder.block("nexus_soil").register(new BlockNexusSoil(0.9F));
      quantumMatter = RegistryBuilder.block("quantum_matter").register(new BlockSH(Material.rock, 3.0F, 5.0F, -1.0F, SoundType.METAL));
      unstableQuantumMatter = RegistryBuilder.block("unstable_quantum_matter").item(ItemUnstableQM.class)
         .register(new BlockUnstableQM(3.0F, 5.0F, 0.3125F));
      quantumMatterBricks = RegistryBuilder.block("quantum_matter_bricks").register(new BlockSH(Material.rock, 3.0F, 10.0F, -1.0F, SoundType.METAL));
      quantumMatterBrickStairs = RegistryBuilder.block("quantum_matter_brick_stairs").register(new BlockModStairs(quantumMatterBricks, 0));
      quantumMatterBrickDoubleSlab = new BlockModSlab.QMBricks(true, 3.0F, 10.0F);
      quantumMatterBrickSlab = new BlockModSlab.QMBricks(false, 3.0F, 10.0F);
      RegistryBuilder.block("quantum_matter_brick_double_slab").item(t -> new ItemSlab(t, quantumMatterBrickSlab, (Block)t, true)).register(quantumMatterBrickDoubleSlab);
      RegistryBuilder.block("quantum_matter_brick_slab").item(t -> new ItemSlab(t, (Block)t, quantumMatterBrickDoubleSlab, false)).register(quantumMatterBrickSlab);
      unstableQuantumMatterBricks = RegistryBuilder.block("unstable_quantum_matter_bricks").item(ItemUnstableQM.class)
         .register(new BlockUnstableQM(3.0F, 100.0F, 0.3125F));
      densityAnomaly = RegistryBuilder.block("density_anomaly").tile(TileEntityDensityAnomaly.class)
         .register(new BlockDensityAnomaly(-1.0F, 6000000.0F));
      tutriteOre = RegistryBuilder.block("tutrite_ore").register(new BlockOreSH.Tutrite());
      lunarSoil = RegistryBuilder.block("lunar_soil").register(new BlockLunarSoil(0.6F));
      compactedLunarSoil = RegistryBuilder.block("compacted_lunar_soil").register(new BlockSH(Material.rock, 1.0F, 5.0F));
      lunarRock = RegistryBuilder.block("lunar_rock").ore("stone").register(new BlockLunarRock(1.5F, 10.0F));
      cobbledLunarRock = RegistryBuilder.block("cobbled_lunar_rock").ore("cobblestone").register(new BlockSH(Material.rock, 2.0F, 10.0F));
      cobbledLunarRockStairs = RegistryBuilder.block("cobbled_lunar_rock_stairs").register(new BlockModStairs(cobbledLunarRock, 0));
      cobbledLunarRockDoubleSlab = new BlockModSlab.MoonCobble(true, 2.0F, 10.0F);
      cobbledLunarRockSlab = new BlockModSlab.MoonCobble(false, 2.0F, 10.0F);
      RegistryBuilder.block("cobbled_lunar_rock_double_slab").item(t -> new ItemSlab(t, cobbledLunarRockSlab, (Block)t, true)).register(cobbledLunarRockDoubleSlab);
      RegistryBuilder.block("cobbled_lunar_rock_slab").item(t -> new ItemSlab(t, (Block)t, cobbledLunarRockDoubleSlab, false)).register(cobbledLunarRockSlab);
      lunarRockBricks = RegistryBuilder.block("lunar_rock_bricks").item(t -> new ItemMultiTexture(t, t, BlockLunarBricks.NAMES))
         .register(new BlockLunarBricks(1.5F, 10.0F));
      lunarRockBrickStairs = RegistryBuilder.block("lunar_rock_brick_stairs").register(new BlockModStairs(lunarRockBricks, 0));
      lunarRockBrickDoubleSlab = new BlockModSlab.MoonBricks(true, 1.5F, 10.0F);
      lunarRockBrickSlab = new BlockModSlab.MoonBricks(false, 1.5F, 10.0F);
      RegistryBuilder.block("lunar_rock_brick_double_slab").item(t -> new ItemSlab(t, lunarRockBrickSlab, (Block)t, true)).register(lunarRockBrickDoubleSlab);
      RegistryBuilder.block("lunar_rock_brick_slab").item(t -> new ItemSlab(t, (Block)t, lunarRockBrickDoubleSlab, false)).register(lunarRockBrickSlab);
      lunarIronOre = RegistryBuilder.block("lunar_iron_ore").ore("oreIron").register(new BlockOreSH.Iron());
      lunarTitaniumOre = RegistryBuilder.block("lunar_titanium_ore").ore("oreTitanium").register(new BlockOreSH.Titanium());
      lunarRedstoneOre = RegistryBuilder.block("lunar_redstone_ore").ore("oreRedstone").register(new BlockLunarRedstoneOre(false, 3.0F, 5.0F, -1.0F));
      litLunarRedstoneOre = RegistryBuilder.block("lit_lunar_redstone_ore").ore("oreRedstone").tab(null).register(new BlockLunarRedstoneOre(true, 3.0F, 5.0F, 0.625F));
      lunarOlivineOre = RegistryBuilder.block("lunar_olivine_ore").ore("oreOlivine").register(new BlockOreSH.Olivine());
      radiantOlivineBlock = RegistryBuilder.block("radiant_olivine_block").ore("blockRadiantOlivine").register(new BlockSH(Material.rock, 3.0F, 5.0F, 1.0F));
      moonshroom = RegistryBuilder.block("moonshroom").item(ItemMoonshroom::new).register(new BlockMoonshroom(0.5F));
      moonshroomCap = RegistryBuilder.block("moonshroom_cap").register(new BlockSH(Material.wood, 0.2F, -1.0F, 0.75F, SoundType.WOOD));
      moonshroomStem = RegistryBuilder.block("moonshroom_stem").register(new BlockSH(Material.wood, 0.2F, -1.0F, -1.0F, SoundType.WOOD));
      moonshroomBricks = RegistryBuilder.block("moonshroom_bricks").ore("plankWood").register(new BlockSH(Material.wood, 0.4F, 2.0F, -1.0F, SoundType.WOOD));
      moonshroomBrickStairs = RegistryBuilder.block("moonshroom_brick_stairs").ore("stairWood").register(new BlockModStairs(moonshroomBricks, 0));
      moonshroomBrickDoubleSlab = new BlockModSlab.MoonshroomBricks(true, 0.4F, 2.0F);
      moonshroomBrickSlab = new BlockModSlab.MoonshroomBricks(false, 0.4F, 2.0F);
      RegistryBuilder.block("moonshroom_brick_double_slab").item(t -> new ItemSlab(t, moonshroomBrickSlab, (Block)t, true)).register(moonshroomBrickDoubleSlab);
      RegistryBuilder.block("moonshroom_brick_slab").ore("slabWood").item(t -> new ItemSlab(t, (Block)t, moonshroomBrickDoubleSlab, false)).register(moonshroomBrickSlab);
      treadmill = RegistryBuilder.block("treadmill").tile(TileEntityTreadmill.class, "Treadmill").item(ItemTreadmill.class).register(new BlockTreadmill(0.5F));
      iceLayer = RegistryBuilder.block("ice_layer").tab(null).tile(TileEntityIceLayer.class, "Ice Layer").item(ItemIceLayer.class).register(new BlockIceLayer(0.5F));
      frostedIce = RegistryBuilder.block("frosted_ice").tab(null).register(new BlockFrostedIce(0.5F));
      suitDatabase = RegistryBuilder.block("suit_database").tile(TileEntitySuitDatabase.class).register(new BlockSuitDatabase(3.0F, 5.0F));
      suitFabricator = RegistryBuilder.block("suit_fabricator").item(ItemSuitFabricator.class).register(new BlockSuitFabricator(3.0F, 5.0F));
      cosmicFabricator = RegistryBuilder.block("cosmic_suit_fabricator").item(ItemSuitFabricator.class).register(new BlockSuitFabricator(3.0F, 5.0F));
      suitIterator = RegistryBuilder.block("suit_iterator").register(new BlockSuitIterator(3.0F, 5.0F));
      alloySmelteryLit = RegistryBuilder.block("alloy_smeltery_lit").tab(null).register(new BlockAlloySmeltery(true, 0.5F));
      alloySmeltery = RegistryBuilder.block("alloy_smeltery").register(new BlockAlloySmeltery(false, -1.0F));
      RegistryBuilder.registerTile("alloy_smeltery", TileEntityAlloySmeltery.class, alloySmelteryLit, alloySmeltery);
      suitAugmentor = RegistryBuilder.block("suit_augmentor").register(new BlockSuitAugmentor(3.0F, 5.0F));
      weaponCrate = RegistryBuilder.block("weapon_crate").register(new BlockWeaponCrate(4.0F, 200.0F));
      bulletPress = RegistryBuilder.block("bullet_press").tile(TileEntityBulletPress.class).register(new BlockBulletPress());
      pizzaOvenLit = RegistryBuilder.block("masonry_oven_lit").tab(null).register(new BlockPizzaOven(true, 0.875F));
      pizzaOven = RegistryBuilder.block("masonry_oven").register(new BlockPizzaOven(false, -1.0F));
      RegistryBuilder.registerTile("masonry_oven", TileEntityPizzaOven.class, pizzaOvenLit, pizzaOven);
      pizza = RegistryBuilder.block("pizza").tile(TileEntityPizza.class).item(t -> new ItemPizza(t, false)).register(new BlockPizza(0.5F));
      boxedPizza = RegistryBuilder.block("boxed_pizza").tile(TileEntityPizzaBox.class).item(t -> new ItemPizza(t, true)).register(new BlockPizzaBox());
      tomatoPlant = RegistryBuilder.block("tomato_plant").tab(null).register(new BlockTomatoPlant());
      heartShapedHerb = RegistryBuilder.block("heart_shaped_herb_plant").tab(null).register(new BlockHeartShapedHerb());
      creetleJar = RegistryBuilder.block("creetle_jar").tile(TileEntityCreetleJar.class).item(ItemCreetleJar.class).register(new BlockCreetleJar());
      torchUnlit = RegistryBuilder.block("unlit_torch").tab(null).register(new BlockTorchUnlit());
      radiantOlivineDust = RegistryBuilder.block("radiant_olivine_smear").tab(null).register(new BlockRadiantOlivineSmear());
      radiantOlivineDust2 = RegistryBuilder.block("radiant_olivine_smear2").tab(null).register(new BlockRadiantOlivineSmear());
      RegistryBuilder.setDefaultTab(FiskHeroes.TAB_DISPLAY);
      displayStand = RegistryBuilder.block("display_stand").item(ItemDisplayStand.class).register(new BlockDisplayStandWool(false));
      displayStandTop = RegistryBuilder.block("display_stand_top").tab(null).register(new BlockDisplayStandWool(true));
      glassDisplayStand = RegistryBuilder.block("glass_display_stand").item(ItemDisplayStand.class).register(new BlockDisplayStandGlass(false));
      glassDisplayStandTop = RegistryBuilder.block("glass_display_stand_top").tab(null).register(new BlockDisplayStandGlass(true));
      clayDisplayStand = RegistryBuilder.block("clay_display_stand").item(ItemDisplayStand.class).register(new BlockDisplayStandClay(false));
      clayDisplayStandTop = RegistryBuilder.block("clay_display_stand_top").tab(null).register(new BlockDisplayStandClay(true));
      woodDisplayStand = RegistryBuilder.block("wood_display_stand").item(ItemDisplayStand.class).register(new BlockDisplayStandWood(false));
      woodDisplayStandTop = RegistryBuilder.block("wood_display_stand_top").tab(null).register(new BlockDisplayStandWood(true));
      displayHologram = RegistryBuilder.block("holographic_display_stand").tile(TileEntityDisplayHologram.class).register(new BlockDisplayHologram());
      // fiel: GameRegistry.registerTileEntity(TileEntitySuitFabricator.class, "suit_fabricator")
      // (no 1.21.1 o tipo de tile referencia os blocos — registrado apos a criacao deles)
      RegistryBuilder.registerTile("suit_fabricator", TileEntitySuitFabricator.class, suitFabricator, cosmicFabricator);
      // fiel: GameRegistry.registerTileEntity(TileEntityDisplayStand.class, "Display Stand")
      RegistryBuilder.registerTile("Display Stand", TileEntityDisplayStand.class, displayStand, displayStandTop, glassDisplayStand, glassDisplayStandTop, clayDisplayStand, clayDisplayStandTop, woodDisplayStand, woodDisplayStandTop);
   }
}
