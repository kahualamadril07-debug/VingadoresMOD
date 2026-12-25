package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.block.BlockWeaponCrate;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.container.InventoryAmmoBag;
import com.fiskmods.heroes.common.container.InventoryItemFactory;
import com.fiskmods.heroes.common.container.InventoryQuiver;
import com.fiskmods.heroes.common.dispenser.BehaviorTrickArrowDispense;
import com.fiskmods.heroes.common.entity.projectile.EntityRottenTomato;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.item.weapon.ItemBeretta93R;
import com.fiskmods.heroes.common.item.weapon.ItemBoStaff;
import com.fiskmods.heroes.common.item.weapon.ItemCapsShield;
import com.fiskmods.heroes.common.item.weapon.ItemChronosRifle;
import com.fiskmods.heroes.common.item.weapon.ItemColdGun;
import com.fiskmods.heroes.common.item.weapon.ItemCompoundBow;
import com.fiskmods.heroes.common.item.weapon.ItemDesertEagle;
import com.fiskmods.heroes.common.item.weapon.ItemDualOptSword;
import com.fiskmods.heroes.common.item.weapon.ItemGrapplingGun;
import com.fiskmods.heroes.common.item.weapon.ItemHeatGun;
import com.fiskmods.heroes.common.item.weapon.ItemRipHuntersGun;
import com.fiskmods.heroes.common.item.weapon.ItemRuptureScythe;
import com.fiskmods.heroes.common.item.weapon.ItemSwordSH;
import com.fiskmods.heroes.common.item.weapon.ItemTacticalTonfa;
import com.fiskmods.heroes.common.registry.RegistryBuilder;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.core.Position;
import com.fiskmods.heroes.common.compat.Projectile;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import com.fiskmods.heroes.common.compat.item.ItemFood;
import com.fiskmods.heroes.common.compat.item.ItemSeeds;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.EnumHelper;

public class ModItems {
   public static final ArmorMaterial MATERIAL_SUPERHERO = EnumHelper.addArmorMaterial("FISKHEROES", 125, new int[4], 0);
   public static final Tier MATERIAL_TUTRIDIUM = EnumHelper.addToolMaterial("TUTRIDIUM", 3, 1652, 10.0F, 2.0F, 8);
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
      registerDispenserBehaviors();
      MATERIAL_TUTRIDIUM.setRepairItem(new ItemStack(tutridiumGem));
      InventoryItemFactory.register(InventoryQuiver.FACTORY);
      InventoryItemFactory.register(InventoryAmmoBag.FACTORY);
   }

   public static void registerItems() {
      suitCore = RegistryBuilder.item("suit_core").register(new Item());
      suitUpgrade = RegistryBuilder.item("suit_upgrade").register(new ItemSuitUpgrade());
      suitDrive = RegistryBuilder.item("suit_data_drive").register(new ItemSuitDrive());
      metahumanLog = RegistryBuilder.item("metahuman_log").register(new ItemMetahumanLog());
      debugBook = RegistryBuilder.item("debug_book").tab(null).register(new ItemDebugBook());
      tutridiumGem = RegistryBuilder.item("tutridium_gem").ore("gemTutridium", "gemTutridiumAny").register(new Item());
      rawVibranium = RegistryBuilder.item("raw_vibranium").register(new Item());
      vibraniumIngot = RegistryBuilder.item("vibranium_ingot").ore("ingotVibraniumAlloy").register(new Item());
      vibraniumDisc = RegistryBuilder.item("vibranium_disc").register(new ItemDisc());
      titaniumIngot = RegistryBuilder.item("titanium_ingot").ore("ingotTitanium").register(new Item());
      titaniumNugget = RegistryBuilder.item("titanium_nugget").ore("nuggetTitanium").register(new Item());
      goldTitaniumIngot = RegistryBuilder.item("gold_titanium_ingot").ore("ingotGoldTitanium").register(new Item());
      goldTitaniumNugget = RegistryBuilder.item("gold_titanium_nugget").ore("nuggetGoldTitanium").register(new Item());
      rawDwarfStar = RegistryBuilder.item("raw_dwarf_star").register(new Item());
      dwarfStarAlloy = RegistryBuilder.item("dwarf_star_alloy").ore("ingotDwarfStarAlloy").register(new Item());
      eterniumShard = RegistryBuilder.item("eternium_shard").ore("gemEternium").register(new Item());
      rawTutrite = RegistryBuilder.item("raw_tutrite").register(new Item());
      crystallineTutrite = RegistryBuilder.item("crystalline_tutrite").ore("gemTutridiumAny").register(new Item());
      olivine = RegistryBuilder.item("olivine").ore("gemOlivine").register(new Item());
      olivineDust = RegistryBuilder.item("olivine_dust").ore("dustOlivine").register(new Item());
      radiantOlivineDust = RegistryBuilder.item("radiant_olivine_dust").ore("dustRadiantOlivine").register(new ItemRadiantOlivineDust());
      gunBase = RegistryBuilder.item("gun_base").register(new Item());
      rifleBase = RegistryBuilder.item("rifle_base").register(new Item());
      swordBlade = RegistryBuilder.item("sword_blade").register(new ItemSwordBlade());
      handle = RegistryBuilder.item("handle").register(new Item());
      moonshroomRod = RegistryBuilder.item("moonshroom_rod").ore("stickWood").register(new Item());
      creetleShell = RegistryBuilder.item("creetle_shell").register(new Item());
      creetleChip = RegistryBuilder.item("creetle_chip").register(new ItemCreetleChip());
      iridescentGold = RegistryBuilder.item("iridescent_gold").register(new Item());
      pizzaDough = RegistryBuilder.item("pizza_dough").register(new Item());
      pizzaBottom = RegistryBuilder.item("pizza_bottom").register(new Item());
      tomatoSeeds = RegistryBuilder.item("tomato_seeds").register(new ItemSeeds(ModBlocks.tomatoPlant, Blocks.farmland));
      tomato = RegistryBuilder.item("tomato").ore("cropTomato").register(new ItemFood(4, 0.3F, false));
      rottenTomato = RegistryBuilder.item("rotten_tomato").register(new ItemRottenTomato());
      tomatoSauce = RegistryBuilder.item("tomato_sauce").register(new ItemSauce(5).setContainerItem(Items.bowl));
      heartShapedHerbRoot = RegistryBuilder.item("heart_shaped_herb_root").register(new ItemSeeds(ModBlocks.heartShapedHerb, Blocks.farmland));
      heartShapedHerb = RegistryBuilder.item("heart_shaped_herb").ore("cropHeartShapedHerb").register(new Item());
      exclusivityToken = RegistryBuilder.item("exclusivity_token").tab(null).register(new ItemExclusivityToken());
      gameboiiCartridge = RegistryBuilder.item("gameboii_cartridge").register(new ItemGameboiiCartridge());
   }

   public static void registerEquipment() {
      flashRing = RegistryBuilder.item("flash_ring").register(new ItemFlashRing());
      miniSuit = RegistryBuilder.item("mini_suit").register(new ItemMiniSuit());
      velocityNine = RegistryBuilder.item("velocity_nine").register(new ItemVel9());
      tachyonPrototype = RegistryBuilder.item("tachyon_prototype").register(new ItemTachyonDevice());
      tachyonDevice = RegistryBuilder.item("tachyon_device").register(new ItemTachyonDevice());
      tutridiumPickaxe = RegistryBuilder.item("tutridium_pickaxe").register(new ItemToolSH.Pickaxe(MATERIAL_TUTRIDIUM));
      tutridiumShovel = RegistryBuilder.item("tutridium_shovel").register(new ItemToolSH.Shovel(MATERIAL_TUTRIDIUM));
      tachyonBattery = RegistryBuilder.item("tachyon_battery").register(new Item());
      subatomicBattery = RegistryBuilder.item("subatomic_battery").register(new ItemSubatomicBattery());
      electromagnet = RegistryBuilder.item("electromagnet_attachment").register(new Item());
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

   private static void registerDispenserBehaviors() {
      DispenserBlock.dispenseBehaviorRegistry.putObject(trickArrow, new BehaviorTrickArrowDispense());
      DispenserBlock.dispenseBehaviorRegistry.putObject(rottenTomato, new BehaviorProjectileDispense() {
         protected Projectile getProjectileEntity(Level world, IPosition pos) {
            return new EntityRottenTomato(world, pos.getX(), pos.getY(), pos.getZ());
         }
      });
   }
}
