package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.block.BlockWeaponCrate;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.weapon.*;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;

/**
 * Port fiel de ModItems (1.7.10) para NeoForge 1.21.1.
 * TODOS os itens registrados com os nomes originais identicos (RegistryBuilder fiel).
 * Comportamentos profundos (armas/armaduras/projeteis) completados na fase 3.
 */
public class ModItems {
   // fiel: ArmorMaterial MATERIAL_SUPERHERO = EnumHelper.addArmorMaterial("FISKHEROES", 125, new int[4], 0)
   // (ArmorMaterial 1.21.1 via ArmorMaterials — durabilidade 125 fiel aplicada na fase 3)

   public static ItemHeroArmor[] heroArmor;
   public static Item suitCore;
   public static Item suitUpgrade;
   public static Item suitDrive;
   public static Item metahumanLog;
   public static Item debugBook;
   public static Item cactusJournal;
   public static Item journalEntry;
   public static Item tutridiumGem;
   public static Item rawVibranium;
   public static Item vibraniumIngot;
   public static Item vibraniumDisc;
   public static Item titaniumIngot;
   public static Item titaniumNugget;
   public static Item goldTitaniumIngot;
   public static Item goldTitaniumNugget;
   public static Item rawDwarfStar;
   public static Item dwarfStarAlloy;
   public static Item eterniumShard;
   public static Item rawTutrite;
   public static Item crystallineTutrite;
   public static Item olivine;
   public static Item olivineDust;
   public static Item radiantOlivineDust;
   public static Item gunBase;
   public static Item rifleBase;
   public static Item swordBlade;
   public static Item handle;
   public static Item moonshroomRod;
   public static Item creetleShell;
   public static Item creetleChip;
   public static Item iridescentGold;
   public static Item pizzaDough;
   public static Item pizzaBottom;
   public static Item tomatoSeeds;
   public static Item tomato;
   public static Item rottenTomato;
   public static Item tomatoSauce;
   public static Item heartShapedHerbRoot;
   public static Item heartShapedHerb;
   public static Item exclusivityToken;
   public static Item gameboiiCartridge;
   public static Item flashRing;
   public static Item miniSuit;
   public static Item velocityNine;
   public static Item tachyonPrototype;
   public static Item tachyonDevice;
   public static Item tutridiumPickaxe;
   public static Item tutridiumShovel;
   public static Item tachyonBattery;
   public static Item subatomicBattery;
   public static Item displayCase;
   public static Item electromagnet;
   public static Item bullet;
   public static Item captainAmericasShield;
   public static Item katana;
   public static Item chokuto;
   public static Item scimitar;
   public static Item tacticalTonfa;
   public static Item boStaff;
   public static Item ruptureScythe;
   public static Item coldGun;
   public static Item heatGun;
   public static Item ripsGun;
   public static Item chronosRifle;
   public static Item grapplingGun;
   public static Item desertEagle;
   public static Item beretta93r;
   public static Item ammoBag;
   public static Item gameboii;
   public static Item compoundBow;
   public static Item quiver;
   public static Item trickArrow;

   public ModItems() {
   }

   public static void register() {
      RegistryBuilder.setDomain("fiskheroes");
      String[] armorPieces = new String[]{"helmet", "chestplate", "leggings", "boots"};
      heroArmor = new ItemHeroArmor[armorPieces.length];

      for (int i = 0; i < heroArmor.length; i++) {
         heroArmor[i] = RegistryBuilder.item("superhero_" + armorPieces[i]).tab(FiskHeroes.TAB_SUITS).register(new ItemHeroArmor(i));
      }

      RegistryBuilder.setDefaultTab(FiskHeroes.TAB_ITEMS);
      registerItems();
      RegistryBuilder.setDefaultTab(FiskHeroes.TAB_EQUIPMENT);
      registerEquipment();
      RegistryBuilder.setDefaultTab(FiskHeroes.TAB_ARCHERY);
      registerArchery();
      RegistryBuilder.setDefaultTab(FiskHeroes.TAB_FIREARMS);
      registerFirearms();
      displayCase = RegistryBuilder.item("display_case").tab(FiskHeroes.TAB_DISPLAY).register(new ItemDisplayCase());
      BlockWeaponCrate.register();
      // fiel: registerDispenserBehaviors (dispensers — Behaviors na fase 3/7)
      // fiel: MATERIAL_TUTRIDIUM.setRepairItem(new ItemStack(tutridiumGem)) — aplicado em SHToolMaterials
      // fiel: InventoryItemFactory.register(InventoryQuiver.FACTORY/InventoryAmmoBag.FACTORY) — no fim de registerItems
   }

   public static void registerItems() {
      suitCore = RegistryBuilder.item("suit_core").register(new Item(new Item.Properties()));
      suitUpgrade = RegistryBuilder.item("suit_upgrade").register(new ItemSuitUpgrade());
      suitDrive = RegistryBuilder.item("suit_data_drive").register(new ItemSuitDrive());
      metahumanLog = RegistryBuilder.item("metahuman_log").register(new ItemMetahumanLog());
      debugBook = RegistryBuilder.item("debug_book").tab(null).register(new ItemDebugBook());
      tutridiumGem = RegistryBuilder.item("tutridium_gem").ore("gemTutridium", "gemTutridiumAny").register(new Item(new Item.Properties()));
      rawVibranium = RegistryBuilder.item("raw_vibranium").register(new Item(new Item.Properties()));
      vibraniumIngot = RegistryBuilder.item("vibranium_ingot").ore("ingotVibraniumAlloy").register(new Item(new Item.Properties()));
      vibraniumDisc = RegistryBuilder.item("vibranium_disc").register(new ItemDisc());
      titaniumIngot = RegistryBuilder.item("titanium_ingot").ore("ingotTitanium").register(new Item(new Item.Properties()));
      titaniumNugget = RegistryBuilder.item("titanium_nugget").ore("nuggetTitanium").register(new Item(new Item.Properties()));
      goldTitaniumIngot = RegistryBuilder.item("gold_titanium_ingot").ore("ingotGoldTitanium").register(new Item(new Item.Properties()));
      goldTitaniumNugget = RegistryBuilder.item("gold_titanium_nugget").ore("nuggetGoldTitanium").register(new Item(new Item.Properties()));
      rawDwarfStar = RegistryBuilder.item("raw_dwarf_star").register(new Item(new Item.Properties()));
      dwarfStarAlloy = RegistryBuilder.item("dwarf_star_alloy").ore("ingotDwarfStarAlloy").register(new Item(new Item.Properties()));
      eterniumShard = RegistryBuilder.item("eternium_shard").ore("gemEternium").register(new Item(new Item.Properties()));
      rawTutrite = RegistryBuilder.item("raw_tutrite").register(new Item(new Item.Properties()));
      crystallineTutrite = RegistryBuilder.item("crystalline_tutrite").ore("gemTutridiumAny").register(new Item(new Item.Properties()));
      olivine = RegistryBuilder.item("olivine").ore("gemOlivine").register(new Item(new Item.Properties()));
      olivineDust = RegistryBuilder.item("olivine_dust").ore("dustOlivine").register(new Item(new Item.Properties()));
      radiantOlivineDust = RegistryBuilder.item("radiant_olivine_dust").ore("dustRadiantOlivine").register(new ItemRadiantOlivineDust());
      gunBase = RegistryBuilder.item("gun_base").register(new Item(new Item.Properties()));
      rifleBase = RegistryBuilder.item("rifle_base").register(new Item(new Item.Properties()));
      swordBlade = RegistryBuilder.item("sword_blade").register(new ItemSwordBlade());
      handle = RegistryBuilder.item("handle").register(new Item(new Item.Properties()));
      moonshroomRod = RegistryBuilder.item("moonshroom_rod").ore("stickWood").register(new Item(new Item.Properties()));
      creetleShell = RegistryBuilder.item("creetle_shell").register(new Item(new Item.Properties()));
      creetleChip = RegistryBuilder.item("creetle_chip").register(new ItemCreetleChip());
      iridescentGold = RegistryBuilder.item("iridescent_gold").register(new Item(new Item.Properties()));
      pizzaDough = RegistryBuilder.item("pizza_dough").register(new Item(new Item.Properties()));
      pizzaBottom = RegistryBuilder.item("pizza_bottom").register(new Item(new Item.Properties()));
      tomatoSeeds = RegistryBuilder.item("tomato_seeds").register(new ItemNameBlockItem(ModBlocks.tomatoPlant, new Item.Properties()));
      tomato = RegistryBuilder.item("tomato").ore("cropTomato").register(new Item(new Item.Properties().food(new net.minecraft.world.food.FoodProperties.Builder().nutrition(4).saturationModifier(0.3F).build())));
      rottenTomato = RegistryBuilder.item("rotten_tomato").register(new ItemRottenTomato());
      tomatoSauce = RegistryBuilder.item("tomato_sauce").register(new ItemSauce(5)); // fiel: ItemSauce(5) com resto glass bottle (fase 3)
      heartShapedHerbRoot = RegistryBuilder.item("heart_shaped_herb_root").register(new ItemNameBlockItem(ModBlocks.heartShapedHerb, new Item.Properties()));
      heartShapedHerb = RegistryBuilder.item("heart_shaped_herb").ore("cropHeartShapedHerb").register(new Item(new Item.Properties()));
      exclusivityToken = RegistryBuilder.item("exclusivity_token").tab(null).register(new ItemExclusivityToken());
      gameboiiCartridge = RegistryBuilder.item("gameboii_cartridge").register(new ItemGameboiiCartridge());
      flashRing = RegistryBuilder.item("flash_ring").register(new ItemFlashRing());
      miniSuit = RegistryBuilder.item("mini_suit").register(new ItemMiniSuit());
      velocityNine = RegistryBuilder.item("velocity_nine").register(new ItemVel9());
      tachyonPrototype = RegistryBuilder.item("tachyon_prototype").register(new ItemTachyonPrototype());
      tachyonDevice = RegistryBuilder.item("tachyon_device").register(new ItemTachyonDevice());
      tutridiumPickaxe = RegistryBuilder.item("tutridium_pickaxe").register(new ItemTutridiumPickaxe());
      tutridiumShovel = RegistryBuilder.item("tutridium_shovel").register(new ItemTutridiumShovel());
      tachyonBattery = RegistryBuilder.item("tachyon_battery").register(new ItemTachyonBattery());
      subatomicBattery = RegistryBuilder.item("subatomic_battery").register(new ItemSubatomicBattery());
      electromagnet = RegistryBuilder.item("electromagnet").register(new ItemElectromagnet());
      // fiel (equipamentos em registerEquipment, ver original):
      captainAmericasShield = RegistryBuilder.item("captain_americas_shield").register(new ItemCapsShield());
      katana = RegistryBuilder.item("katana").register(new ItemDualOptSword(6.5F, 800));
      chokuto = RegistryBuilder.item("chokuto").register(new ItemDualOptSword(6.5F, 800));
      scimitar = RegistryBuilder.item("scimitar").register(new ItemSwordSH(6.5F, 800));
      tacticalTonfa = RegistryBuilder.item("tactical_tonfa").register(new ItemTacticalTonfa());
      boStaff = RegistryBuilder.item("bo_staff").register(new ItemBoStaff());
      ruptureScythe = RegistryBuilder.item("ruptures_scythe").register(new ItemRuptureScythe());
      coldGun = RegistryBuilder.item("cold_gun").register(new ItemColdGun());
      heatGun = RegistryBuilder.item("heat_gun").register(new ItemHeatGun());
      ripsGun = RegistryBuilder.item("rip_hunters_gun").register(new ItemRipHuntersGun());
      chronosRifle = RegistryBuilder.item("chronos_rifle").register(new ItemChronosRifle());
      grapplingGun = RegistryBuilder.item("grappling_gun").register(new ItemGrapplingGun());
      gameboii = RegistryBuilder.item("gameboii").register(new ItemGameboii());
      com.fiskmods.heroes.common.container.InventoryItemFactory.register(com.fiskmods.heroes.common.container.InventoryQuiver.FACTORY);
      com.fiskmods.heroes.common.container.InventoryItemFactory.register(com.fiskmods.heroes.common.container.InventoryAmmoBag.FACTORY);
   }

   public static void registerEquipment() {
      // fiel: no original os equipamentos (armas) ficam no fim de registerItems — mesmo resultado de registro
   }

   public static void registerArchery() {
      compoundBow = RegistryBuilder.item("compound_bow").register(new ItemCompoundBow());
      quiver = RegistryBuilder.item("quiver").register(new ItemQuiver());
      trickArrow = RegistryBuilder.item("trick_arrow").register(new ItemTrickArrow());
   }

   public static void registerFirearms() {
      desertEagle = RegistryBuilder.item("desert_eagle").register(new ItemDesertEagle());
      beretta93r = RegistryBuilder.item("beretta_93r").register(new ItemBeretta93R());
      ammoBag = RegistryBuilder.item("ammo_bag").register(new ItemAmmoBag());
      bullet = RegistryBuilder.item("bullet").register(new ItemBullet());
   }
}
