package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.item.ItemCreetleJar;
import com.fiskmods.heroes.common.item.ItemDisplayStand;
import com.fiskmods.heroes.common.item.ItemIceLayer;
import com.fiskmods.heroes.common.item.ItemMoonshroom;
import com.fiskmods.heroes.common.item.ItemPizza;
import com.fiskmods.heroes.common.item.ItemSuitFabricator;
import com.fiskmods.heroes.common.item.ItemTreadmill;
import com.fiskmods.heroes.common.item.ItemUnstableQM;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaOven;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import com.fiskmods.heroes.common.compat.GameRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BlockItem;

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
   public static SlabBlock nexusBrickDoubleSlab;
   public static SlabBlock nexusBrickSlab;
   public static Block nexusSoil;
   public static Block quantumMatter;
   public static Block unstableQuantumMatter;
   public static Block quantumMatterBricks;
   public static Block quantumMatterBrickStairs;
   public static SlabBlock quantumMatterBrickDoubleSlab;
   public static SlabBlock quantumMatterBrickSlab;
   public static Block unstableQuantumMatterBricks;
   public static Block densityAnomaly;
   public static Block tutriteOre;
   public static Block lunarSoil;
   public static Block compactedLunarSoil;
   public static Block lunarRock;
   public static Block cobbledLunarRock;
   public static Block cobbledLunarRockStairs;
   public static SlabBlock cobbledLunarRockDoubleSlab;
   public static SlabBlock cobbledLunarRockSlab;
   public static Block lunarRockBricks;
   public static Block lunarRockBrickStairs;
   public static SlabBlock lunarRockBrickDoubleSlab;
   public static SlabBlock lunarRockBrickSlab;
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
   public static SlabBlock moonshroomBrickDoubleSlab;
   public static SlabBlock moonshroomBrickSlab;
   public static Block treadmill;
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
   public static BlockHeartShapedHerb heartShapedHerb;
   public static Block creetleJar;
   public static Block torchUnlit;
   public static Block radiantOlivineDust;
   public static Block radiantOlivineDust2;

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
      eterniumStone = RegistryBuilder.block("eternium_stone").register(new BlockSH(Material.rock).setHardness(5.0F).setResistance(3000.0F));
      tutridiumBlock = RegistryBuilder.block("tutridium_block").ore("blockTutridium").register(new BlockCompressedSH.Tutridium());
      crystallineTutriteBlock = RegistryBuilder.block("crystalline_tutrite_block").register(new BlockCompressedSH.Tutrite());
      iridescentGoldBlock = RegistryBuilder.block("iridescent_gold_block").register(new BlockCompressedSH.IridescentGold());
      vibraniumBlock = RegistryBuilder.block("vibranium_block").ore("blockVibraniumAlloy").register(new BlockCompressedSH.Vibranium());
      titaniumBlock = RegistryBuilder.block("titanium_block").ore("blockTitanium").register(new BlockCompressedSH.Titanium());
      goldTitaniumBlock = RegistryBuilder.block("gold_titanium_block").ore("blockGoldTitanium").register(new BlockCompressedSH.GoldTitanium());
      dwarfStarBlock = RegistryBuilder.block("dwarf_star_block").ore("blockDwarfStar").register(new BlockDwarfStar());
      olivineBlock = RegistryBuilder.block("olivine_block")
         .ore("blockOlivine")
         .register(new BlockSH(Material.rock).setHarvestLvl("pickaxe", 1).setHardness(3.0F).setResistance(5.0F));
      packedOlivine = RegistryBuilder.block("packed_olivine")
         .register(new BlockSH(Material.rock).setHarvestLvl("pickaxe", 1).setHardness(2.0F).setResistance(5.0F).setStepSound(Block.soundTypeMetal));
      eterniumBlock = RegistryBuilder.block("eternium_block").ore("blockEternium").register(new BlockCompressedSH.Eternium());
      superchargedEternium = RegistryBuilder.block("supercharged_eternium").register(new BlockSCEternium());
      nexusBricks = RegistryBuilder.block("nexus_bricks").register(new BlockNexusBricks().setHardness(3.0F).setResistance(100.0F));
      nexusBrickStairs = RegistryBuilder.block("nexus_brick_stairs").register(new BlockModStairs(nexusBricks, 0));
      nexusBrickDoubleSlab = (SlabBlock)new BlockModSlab.NexusBricks(true).setHardness(3.0F).setResistance(100.0F);
      nexusBrickSlab = (SlabBlock)new BlockModSlab.NexusBricks(false).setHardness(3.0F).setResistance(100.0F);
      RegistryBuilder.block("nexus_brick_double_slab").item(t -> new ItemSlab(t, nexusBrickSlab, (SlabBlock)t, true)).register(nexusBrickDoubleSlab);
      RegistryBuilder.block("nexus_brick_slab").item(t -> new ItemSlab(t, (SlabBlock)t, nexusBrickDoubleSlab, false)).register(nexusBrickSlab);
      nexusSoil = RegistryBuilder.block("nexus_soil").register(new BlockNexusSoil().setHardness(0.9F));
      quantumMatter = RegistryBuilder.block("quantum_matter")
         .register(new BlockSH(Material.rock).setHardness(3.0F).setResistance(5.0F).setStepSound(Block.soundTypeSnow));
      unstableQuantumMatter = RegistryBuilder.block("unstable_quantum_matter")
         .item(ItemUnstableQM.class)
         .register(new BlockUnstableQM().setHardness(3.0F).setResistance(5.0F).setLightLevel(0.3125F).setStepSound(Block.soundTypeSnow));
      quantumMatterBricks = RegistryBuilder.block("quantum_matter_bricks")
         .register(new BlockSH(Material.rock).setHardness(3.0F).setResistance(10.0F).setStepSound(Block.soundTypeSnow));
      quantumMatterBrickStairs = RegistryBuilder.block("quantum_matter_brick_stairs").register(new BlockModStairs(quantumMatterBricks, 0));
      quantumMatterBrickDoubleSlab = (SlabBlock)new BlockModSlab.QMBricks(true).setHardness(3.0F).setResistance(10.0F).setStepSound(Block.soundTypeSnow);
      quantumMatterBrickSlab = (SlabBlock)new BlockModSlab.QMBricks(false).setHardness(3.0F).setResistance(10.0F).setStepSound(Block.soundTypeSnow);
      RegistryBuilder.block("quantum_matter_brick_double_slab")
         .item(t -> new ItemSlab(t, quantumMatterBrickSlab, (SlabBlock)t, true))
         .register(quantumMatterBrickDoubleSlab);
      RegistryBuilder.block("quantum_matter_brick_slab")
         .item(t -> new ItemSlab(t, (SlabBlock)t, quantumMatterBrickDoubleSlab, false))
         .register(quantumMatterBrickSlab);
      unstableQuantumMatterBricks = RegistryBuilder.block("unstable_quantum_matter_bricks")
         .item(ItemUnstableQM.class)
         .register(new BlockUnstableQM().setHardness(3.0F).setResistance(100.0F).setLightLevel(0.3125F).setStepSound(Block.soundTypeSnow));
      densityAnomaly = RegistryBuilder.block("density_anomaly")
         .tile(TileEntityDensityAnomaly.class)
         .register(new BlockDensityAnomaly().setBlockUnbreakable().setResistance(6000000.0F).setStepSound(Block.soundTypeSnow));
      tutriteOre = RegistryBuilder.block("tutrite_ore").register(new BlockOreSH.Tutrite().setStepSound(Block.soundTypeSnow));
      lunarSoil = RegistryBuilder.block("lunar_soil").register(new BlockLunarSoil().setHardness(0.6F));
      compactedLunarSoil = RegistryBuilder.block("compacted_lunar_soil").register(new BlockSH(Material.rock).setHardness(1.0F).setResistance(5.0F));
      lunarRock = RegistryBuilder.block("lunar_rock").ore("stone").register(new BlockLunarRock().setHardness(1.5F).setResistance(10.0F));
      cobbledLunarRock = RegistryBuilder.block("cobbled_lunar_rock")
         .ore("cobblestone")
         .register(new BlockSH(Material.rock).setHardness(2.0F).setResistance(10.0F));
      cobbledLunarRockStairs = RegistryBuilder.block("cobbled_lunar_rock_stairs").register(new BlockModStairs(cobbledLunarRock, 0));
      cobbledLunarRockDoubleSlab = (SlabBlock)new BlockModSlab.MoonCobble(true).setHardness(2.0F).setResistance(10.0F);
      cobbledLunarRockSlab = (SlabBlock)new BlockModSlab.MoonCobble(false).setHardness(2.0F).setResistance(10.0F);
      RegistryBuilder.block("cobbled_lunar_rock_double_slab")
         .item(t -> new ItemSlab(t, cobbledLunarRockSlab, (SlabBlock)t, true))
         .register(cobbledLunarRockDoubleSlab);
      RegistryBuilder.block("cobbled_lunar_rock_slab")
         .item(t -> new ItemSlab(t, (SlabBlock)t, cobbledLunarRockDoubleSlab, false))
         .register(cobbledLunarRockSlab);
      lunarRockBricks = RegistryBuilder.block("lunar_rock_bricks")
         .item(t -> new ItemMultiTexture(t, t, BlockLunarBricks.NAMES))
         .register(new BlockLunarBricks().setHardness(1.5F).setResistance(10.0F));
      lunarRockBrickStairs = RegistryBuilder.block("lunar_rock_brick_stairs").register(new BlockModStairs(lunarRockBricks, 0));
      lunarRockBrickDoubleSlab = (SlabBlock)new BlockModSlab.MoonBricks(true).setHardness(1.5F).setResistance(10.0F);
      lunarRockBrickSlab = (SlabBlock)new BlockModSlab.MoonBricks(false).setHardness(1.5F).setResistance(10.0F);
      RegistryBuilder.block("lunar_rock_brick_double_slab")
         .item(t -> new ItemSlab(t, lunarRockBrickSlab, (SlabBlock)t, true))
         .register(lunarRockBrickDoubleSlab);
      RegistryBuilder.block("lunar_rock_brick_slab").item(t -> new ItemSlab(t, (SlabBlock)t, lunarRockBrickDoubleSlab, false)).register(lunarRockBrickSlab);
      lunarIronOre = RegistryBuilder.block("lunar_iron_ore").ore("oreIron").register(new BlockOreSH.Iron());
      lunarTitaniumOre = RegistryBuilder.block("lunar_titanium_ore").ore("oreTitanium").register(new BlockOreSH.Titanium());
      lunarRedstoneOre = RegistryBuilder.block("lunar_redstone_ore")
         .ore("oreRedstone")
         .register(new BlockLunarRedstoneOre(false).setHardness(3.0F).setResistance(5.0F));
      litLunarRedstoneOre = RegistryBuilder.block("lit_lunar_redstone_ore")
         .ore("oreRedstone")
         .tab(null)
         .register(new BlockLunarRedstoneOre(true).setLightLevel(0.625F).setHardness(3.0F).setResistance(5.0F));
      lunarOlivineOre = RegistryBuilder.block("lunar_olivine_ore").ore("oreOlivine").register(new BlockOreSH.Olivine());
      radiantOlivineBlock = RegistryBuilder.block("radiant_olivine_block")
         .ore("blockRadiantOlivine")
         .register(new BlockSH(Material.rock).setLightLevel(1.0F).setHardness(3.0F).setResistance(5.0F));
      moonshroom = RegistryBuilder.block("moonshroom")
         .item(ItemMoonshroom::new)
         .register(new BlockMoonshroom().setLightLevel(0.5F).setStepSound(Block.soundTypeGrass));
      moonshroomCap = RegistryBuilder.block("moonshroom_cap")
         .register(new BlockSH(Material.wood).setLightLevel(0.75F).setHardness(0.2F).setStepSound(Block.soundTypeWood));
      moonshroomStem = RegistryBuilder.block("moonshroom_stem")
         .register(new BlockSH(Material.wood).setHardness(0.2F).setStepSound(Block.soundTypeWood));
      moonshroomBricks = RegistryBuilder.block("moonshroom_bricks")
         .ore("plankWood")
         .register(new BlockSH(Material.wood).setHardness(0.4F).setResistance(2.0F).setStepSound(Block.soundTypeWood));
      moonshroomBrickStairs = RegistryBuilder.block("moonshroom_brick_stairs")
         .ore("stairWood")
         .register(new BlockModStairs(moonshroomBricks, 0).setHardness(0.4F).setResistance(2.0F).setStepSound(Block.soundTypeWood));
      moonshroomBrickDoubleSlab = (SlabBlock)new BlockModSlab.MoonshroomBricks(true)
         .setHardness(0.4F)
         .setResistance(2.0F)
         .setStepSound(Block.soundTypeWood);
      moonshroomBrickSlab = (SlabBlock)new BlockModSlab.MoonshroomBricks(false).setHardness(0.4F).setResistance(2.0F).setStepSound(Block.soundTypeWood);
      RegistryBuilder.block("moonshroom_brick_double_slab")
         .item(t -> new ItemSlab(t, moonshroomBrickSlab, (SlabBlock)t, true))
         .register(moonshroomBrickDoubleSlab);
      RegistryBuilder.block("moonshroom_brick_slab")
         .ore("slabWood")
         .item(t -> new ItemSlab(t, (SlabBlock)t, moonshroomBrickDoubleSlab, false))
         .register(moonshroomBrickSlab);
      GameRegistry.registerTileEntity(TileEntitySuitFabricator.class, "suit_fabricator");
      treadmill = RegistryBuilder.block("treadmill")
         .tile(TileEntityTreadmill.class, "Treadmill")
         .item(ItemTreadmill.class)
         .register(new BlockTreadmill().setHardness(0.5F));
      iceLayer = RegistryBuilder.block("ice_layer")
         .tab(null)
         .tile(TileEntityIceLayer.class, "Ice Layer")
         .item(ItemIceLayer.class)
         .register(new BlockIceLayer().setHardness(0.5F).setStepSound(Block.soundTypeGlass));
      frostedIce = RegistryBuilder.block("frosted_ice").tab(null).register(new BlockFrostedIce().setHardness(0.5F).setStepSound(Block.soundTypeGlass));
      suitDatabase = RegistryBuilder.block("suit_database")
         .tile(TileEntitySuitDatabase.class)
         .register(new BlockSuitDatabase().setHardness(3.0F).setResistance(5.0F).setStepSound(Block.soundTypeMetal));
      suitFabricator = RegistryBuilder.block("suit_fabricator")
         .item(ItemSuitFabricator.class)
         .register(new BlockSuitFabricator().setHardness(3.0F).setResistance(5.0F).setStepSound(Block.soundTypeMetal));
      cosmicFabricator = RegistryBuilder.block("cosmic_suit_fabricator")
         .item(ItemSuitFabricator.class)
         .register(new BlockSuitFabricator().setHardness(3.0F).setResistance(5.0F).setStepSound(Block.soundTypeMetal));
      suitIterator = RegistryBuilder.block("suit_iterator")
         .register(new BlockSuitIterator().setHardness(3.0F).setResistance(5.0F).setStepSound(Block.soundTypeMetal));
      alloySmelteryLit = RegistryBuilder.block("alloy_smeltery_lit").tab(null).register(new BlockAlloySmeltery(true).setLightLevel(0.5F));
      alloySmeltery = RegistryBuilder.block("alloy_smeltery").tile(TileEntityAlloySmeltery.class).register(new BlockAlloySmeltery(false));
      suitAugmentor = RegistryBuilder.block("suit_augmentor")
         .register(new BlockSuitAugmentor().setHardness(3.0F).setResistance(5.0F).setStepSound(Block.soundTypeMetal));
      weaponCrate = RegistryBuilder.block("weapon_crate")
         .register(new BlockWeaponCrate().setHardness(4.0F).setResistance(200.0F).setStepSound(Block.soundTypeMetal));
      bulletPress = RegistryBuilder.block("bullet_press")
         .tile(TileEntityBulletPress.class)
         .register(new BlockBulletPress().setStepSound(Block.soundTypeMetal));
      pizzaOvenLit = RegistryBuilder.block("masonry_oven_lit").tab(null).register(new BlockPizzaOven(true).setLightLevel(0.875F));
      pizzaOven = RegistryBuilder.block("masonry_oven").tile(TileEntityPizzaOven.class).register(new BlockPizzaOven(false));
      pizza = RegistryBuilder.block("pizza")
         .tile(TileEntityPizza.class)
         .item(t -> new ItemPizza(t, false))
         .register(new BlockPizza().setHardness(0.5F).setStepSound(SHSounds.BLOCK_PIZZA));
      boxedPizza = RegistryBuilder.block("boxed_pizza")
         .tile(TileEntityPizzaBox.class)
         .item(t -> new ItemPizza(t, true))
         .register(new BlockPizzaBox().setHardness(0.1F).setStepSound(Block.soundTypeWood));
      tomatoPlant = RegistryBuilder.block("tomato_plant").tab(null).register(new BlockTomatoPlant());
      heartShapedHerb = RegistryBuilder.block("heart_shaped_herb_plant").tab(null).register(new BlockHeartShapedHerb());
      creetleJar = RegistryBuilder.block("creetle_jar")
         .tile(TileEntityCreetleJar.class)
         .item(ItemCreetleJar.class)
         .register(new BlockCreetleJar().setStepSound(Block.soundTypeGlass));
      torchUnlit = RegistryBuilder.block("unlit_torch").tab(null).register(new BlockTorchUnlit());
      radiantOlivineDust = RegistryBuilder.block("radiant_olivine_smear").tab(null).register(new BlockRadiantOlivineSmear());
      radiantOlivineDust2 = RegistryBuilder.block("radiant_olivine_smear2").tab(null).register(new BlockRadiantOlivineSmear());
      RegistryBuilder.setDefaultTab(FiskHeroes.TAB_DISPLAY);
      GameRegistry.registerTileEntity(TileEntityDisplayStand.class, "Display Stand");
      displayStand = RegistryBuilder.block("display_stand").item(ItemDisplayStand.class).register(new BlockDisplayStandWool(false));
      displayStandTop = RegistryBuilder.block("display_stand_top").tab(null).register(new BlockDisplayStandWool(true));
      glassDisplayStand = RegistryBuilder.block("glass_display_stand").item(ItemDisplayStand.class).register(new BlockDisplayStandGlass(false));
      glassDisplayStandTop = RegistryBuilder.block("glass_display_stand_top").tab(null).register(new BlockDisplayStandGlass(true));
      clayDisplayStand = RegistryBuilder.block("clay_display_stand").item(ItemDisplayStand.class).register(new BlockDisplayStandClay(false));
      clayDisplayStandTop = RegistryBuilder.block("clay_display_stand_top").tab(null).register(new BlockDisplayStandClay(true));
      woodDisplayStand = RegistryBuilder.block("wood_display_stand").item(ItemDisplayStand.class).register(new BlockDisplayStandWood(false));
      woodDisplayStandTop = RegistryBuilder.block("wood_display_stand_top").tab(null).register(new BlockDisplayStandWood(true));
      displayHologram = RegistryBuilder.block("holographic_display_stand").tile(TileEntityDisplayHologram.class).register(new BlockDisplayHologram());
   }
}
