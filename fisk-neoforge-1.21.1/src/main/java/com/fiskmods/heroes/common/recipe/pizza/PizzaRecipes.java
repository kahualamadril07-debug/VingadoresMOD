package com.fiskmods.heroes.common.recipe.pizza;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.potion.SHPotions;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

// fiel: PizzaRecipes original (1.7.10) integral — registro dos ~55 ingredientes de pizza com sabor/máscara/amplificador e efeitos
// NOTA (1.21.1): metadados 1.7 achatados — SKULL+1 = WITHER_SKELETON_SKULL, GOLDEN_APPLE+1 = ENCHANTED_GOLDEN_APPLE, FISH+0/2/3 = COD/PUFFERFISH/TROPICAL_FISH, DYE+0/4 = INK_SAC/LAPIS_LAZULI; coringas de metadata (WOOL/ANVIL/DIRT) viram registro por item/variação; PizzaPotionEffect recebe Holder (MobEffects/SHPotions.SPACE_BREATHING); DMG_4 usa DamageTypes.GENERIC.
public enum PizzaRecipes implements FlavorAttributes {
   INSTANCE;

   private final Map<ItemStack, PizzaIngredient> ingredientMap = new HashMap<>();
   private static final int DURATION = 100;
   private static final int DURATION_ULT = 500;
   private static final PizzaEffect BLINDNESS = new PizzaPotionEffect(MobEffects.BLINDNESS, 100);
   private static final PizzaEffect FATIGUE = new PizzaPotionEffect(MobEffects.DIG_SLOWDOWN, 100);
   private static final PizzaEffect FIRE = new PizzaPotionEffect(MobEffects.FIRE_RESISTANCE, 100);
   private static final PizzaEffect FIRE_ULT = new PizzaPotionEffect(MobEffects.FIRE_RESISTANCE, 500);
   private static final PizzaEffect HASTE = new PizzaPotionEffect(MobEffects.DIG_SPEED, 100);
   private static final PizzaEffect HASTE_II = new PizzaPotionEffect(MobEffects.DIG_SPEED, 100, 1);
   private static final PizzaEffect HUNGER_II = new PizzaPotionEffect(MobEffects.HUNGER, 100, 1);
   private static final PizzaEffect INVIS = new PizzaPotionEffect(MobEffects.INVISIBILITY, 100);
   private static final PizzaEffect JUMP = new PizzaPotionEffect(MobEffects.JUMP_BOOST, 100);
   private static final PizzaEffect NAUSEA = new PizzaPotionEffect(MobEffects.CONFUSION, 140);
   private static final PizzaEffect NIGHTVIS = new PizzaPotionEffect(MobEffects.NIGHT_VISION, 100);
   private static final PizzaEffect POISON = new PizzaPotionEffect(MobEffects.POISON, 100);
   private static final PizzaEffect REGEN = new PizzaPotionEffect(MobEffects.REGENERATION, 100);
   private static final PizzaEffect REGEN_II = new PizzaPotionEffect(MobEffects.REGENERATION, 100, 1);
   private static final PizzaEffect REGEN_V_ULT = new PizzaPotionEffect(MobEffects.REGENERATION, 500, 4);
   private static final PizzaEffect RESISTANCE = new PizzaPotionEffect(MobEffects.DAMAGE_RESISTANCE, 100);
   private static final PizzaEffect RESISTANCE_ULT = new PizzaPotionEffect(MobEffects.DAMAGE_RESISTANCE, 500);
   private static final PizzaEffect RESISTANCE_II = new PizzaPotionEffect(MobEffects.DAMAGE_RESISTANCE, 100, 1);
   private static final PizzaEffect SLOWNESS = new PizzaPotionEffect(MobEffects.MOVEMENT_SLOWDOWN, 100);
   private static final PizzaEffect SLOWNESS_V = new PizzaPotionEffect(MobEffects.MOVEMENT_SLOWDOWN, 100, 4);
   private static final PizzaEffect SPACEBREATH = new PizzaPotionEffect(SHPotions.SPACE_BREATHING, 100);
   private static final PizzaEffect SPEED = new PizzaPotionEffect(MobEffects.MOVEMENT_SPEED, 100);
   private static final PizzaEffect SPEED_II = new PizzaPotionEffect(MobEffects.MOVEMENT_SPEED, 100, 1);
   private static final PizzaEffect STRENGTH = new PizzaPotionEffect(MobEffects.DAMAGE_BOOST, 100);
   private static final PizzaEffect WATERBREATH = new PizzaPotionEffect(MobEffects.WATER_BREATHING, 100);
   private static final PizzaEffect WEAKNESS = new PizzaPotionEffect(MobEffects.WEAKNESS, 100);
   private static final PizzaEffect WITHER = new PizzaPotionEffect(MobEffects.WITHER, 200);
   private static final PizzaEffect FLASHBANG_ = new PizzaStatEffect(StatEffect.FLASHBANG, 100);
   private static final PizzaEffect TUTPOISON = new PizzaStatEffect(StatEffect.TUTRIDIUM_POISON, 100);
   private static final PizzaEffect IGNITE_3 = new PizzaFireEffect(3);
   private static final PizzaEffect IGNITE_5 = new PizzaFireEffect(5);
   private static final PizzaEffect EXPLODE_01 = new PizzaExplosionEffect(0.1F);
   private static final PizzaEffect EXPLODE_05 = new PizzaExplosionEffect(0.5F);
   private static final PizzaEffect TELEPORT_20 = new PizzaTeleportEffect(20.0F);
   private static final PizzaEffect TELEPORT_100 = new PizzaTeleportEffect(100.0F);
   private static final PizzaEffect DMG_4 = new PizzaDamageEffect(DamageTypes.GENERIC, 4.0F);
   private static final PizzaEffect HEAL_05 = new PizzaHealEffect(0.5F);
   private static final PizzaEffect HEAL_1 = new PizzaHealEffect(1.0F);
   private static final PizzaEffect FOOD_1 = new PizzaFoodEffect(1, 0.0F);
   private static final PizzaEffect FOOD_N1 = new PizzaFoodEffect(-1, 0.0F);
   private static final PizzaEffect SATUR_20 = new PizzaFoodEffect(0, 0.2F);
   private static final PizzaEffect SATUR_50 = new PizzaFoodEffect(0, 0.5F);

   PizzaRecipes() {
   }

   public void register() {
      this.addIngredient(Items.COOKED_BEEF, 12288, 1, 2).add(4096, FOOD_1).add(8192, SATUR_20);
      this.addIngredient(Items.COOKED_PORKCHOP, 4096, 128, 0).add(4096, SATUR_20);
      this.addIngredient(Items.SUGAR, 2049, 12, 0).add(1, SPEED).add(2048, SLOWNESS);
      this.addIngredient(Items.ROTTEN_FLESH, 520, 65536, 16).add(8, HUNGER_II);
      this.addIngredient(Items.SLIME_BALL, 2176, 33280, 0).add(128, JUMP).add(2048, SLOWNESS);
      this.addIngredient(Items.MAGMA_CREAM, 260, 1024, 0).add(4, IGNITE_5).add(256, FIRE);
      this.addIngredient(Blocks.GLASS, 32768, 0, 512).add(32768, WEAKNESS).add(32768, DMG_4);
      this.addIngredient(Items.WITHER_SKELETON_SKULL, 32784, 4, 65536).add(16, WITHER);
      this.addIngredient(Items.ENCHANTED_GOLDEN_APPLE, 33, 16, 0).add(32, REGEN_V_ULT).add(32, RESISTANCE_ULT).add(32, FIRE_ULT);
      this.addIngredient(Items.MUSIC_DISC_11, 32784, 4096, 8).add(16, BLINDNESS);
      this.addIngredient(Items.BLAZE_POWDER, 516, 1024, 64).add(4, STRENGTH).add(4, IGNITE_5);
      this.addIngredient(Items.COD, 130, 1, 131072);
      this.addIngredient(Items.PUFFERFISH, 135168, 256, 1).add(4096, HEAL_05);
      this.addIngredient(Items.TROPICAL_FISH, 65664, 4, 0).add(65536, POISON).add(128, WATERBREATH);
      this.addIngredient(Blocks.RED_MUSHROOM, 65664, 2, 8).add(65536, POISON).add(128, NAUSEA);
      this.addIngredient(Blocks.BROWN_MUSHROOM, 8192, 69632, 2048);
      this.addIngredient(Items.FIREWORK_ROCKET, 64, 131072, 32768).add(64, FLASHBANG_).add(64, EXPLODE_01);
      this.addIngredient(Items.GUNPOWDER, 576, 2048, 4).add(64, EXPLODE_05);
      this.addIngredient(Items.SNOWBALL, 132096, 16388, 0);
      this.addIngredient(Blocks.COBWEB, 512, 32768, 512).add(512, FATIGUE);
      this.addIngredient(Items.ENDER_PEARL, 73728, 32, 0).add(65536, TELEPORT_20);
      this.addIngredient(ModItems.captainAmericasShield, 32768, 262208, 32768).add(32768, RESISTANCE_II).add(32768, STRENGTH);
      this.addIngredient(ModItems.pizzaDough, 18432, 262144, 0).add(2048, SLOWNESS).add(16384, FATIGUE);
      this.addIngredient(Items.CAKE, 2065, 32, 16).add(1, SPEED_II);
      this.addIngredient(ModItems.tutridiumGem, 32768, 64, 0).add(32768, TUTPOISON);
      for (Block dirt : new Block[]{Blocks.DIRT, Blocks.COARSE_DIRT}) {
         this.addIngredient(dirt, 520, 8192, 0).add(8, NAUSEA);
      }

      this.addIngredient(Items.NETHER_WART, 73728, 512, 8).add(65536, NAUSEA);
      this.addIngredient(Items.APPLE, 270337, 2056, 4096);
      this.addIngredient(Items.GOLDEN_PICKAXE, 32776, 0, 0).add(32768, HASTE_II);
      for (Block anvil : new Block[]{Blocks.ANVIL, Blocks.CHIPPED_ANVIL, Blocks.DAMAGED_ANVIL}) {
         this.addIngredient(anvil, 51200, 262177, 32768).add(32768, SLOWNESS_V).add(2048, RESISTANCE);
      }

      this.addIngredient(Blocks.CACTUS, 8192, 65536, 32768);
      this.addIngredient(Items.GHAST_TEAR, 131088, 4, 0).add(131072, REGEN);
      this.addIngredient(Items.COOKIE, 2049, 8192, 512).add(1, HASTE).add(1, SPEED).add(2048, NAUSEA);
      this.addIngredient(Items.GLISTERING_MELON_SLICE, 8193, 0, 1024).add(8192, HEAL_1);
      this.addIngredient(Blocks.OBSIDIAN, 32768, 64, 0).add(32768, SLOWNESS);
      this.addIngredient(Items.BONE, 33280, 131072, 0);
      this.addIngredient(Blocks.DEADBUSH, 512, 0, 0);
      this.addIngredient(Items.GOLDEN_CARROT, 262176, 2, 4096).add(262144, SATUR_50).add(32, NIGHTVIS);
      this.addIngredient(Items.FERMENTED_SPIDER_EYE, 73728, 1, 0).add(65536, POISON).add(8192, INVIS);
      this.addIngredient(Items.INK_SAC, 131200, 1, 2).add(128, BLINDNESS);
      this.addIngredient(Items.SPIDER_EYE, 65538, 256, 8).add(65536, POISON);
      this.addIngredient(ModItems.tomato, 8193, 49152, 262144);
      this.addIngredient(ModItems.rottenTomato, 136, 262146, 65536).add(8, HUNGER_II).add(128, NAUSEA);
      this.addIngredient(ModBlocks.nexusSoil, 516, 131072, 32).add(4, IGNITE_5);
      this.addIngredient(ModItems.eterniumShard, 32800, 16, 0).add(32, REGEN_II);
      this.addIngredient(Items.EGG, 262400, 16896, 128);
      this.addIngredient(Items.ENDER_EYE, 18, 0, 8192).add(2, BLINDNESS).add(16, TELEPORT_100);
      this.addIngredient(Items.LAPIS_LAZULI, 512, 128, 0);
      this.addIngredient(Items.QUARTZ, 32768, 16, 16384);
      for (Item wool : new Item[]{Items.WHITE_WOOL, Items.ORANGE_WOOL, Items.MAGENTA_WOOL, Items.LIGHT_BLUE_WOOL, Items.YELLOW_WOOL, Items.LIME_WOOL, Items.PINK_WOOL, Items.GRAY_WOOL, Items.LIGHT_GRAY_WOOL, Items.CYAN_WOOL, Items.PURPLE_WOOL, Items.BLUE_WOOL, Items.BROWN_WOOL, Items.GREEN_WOOL, Items.RED_WOOL, Items.BLACK_WOOL}) {
         this.addIngredient(wool, 512, 131072, 4).add(4, IGNITE_3);
      }

      this.addIngredient(Items.CLAY_BALL, 131584, 0, 256).add(512, FOOD_N1);
      this.addIngredient(Items.REDSTONE, 514, 4096, 0).add(2, BLINDNESS);
      this.addIngredient(ModItems.radiantOlivineDust, 65538, 0, 1).add(2, NIGHTVIS);
      this.addIngredient(ModBlocks.lunarSoil, 66048, 2, 8).add(65536, POISON);
      this.addIngredient(ModBlocks.moonshroom, 1152, 768, 0).add(1024, SPACEBREATH);
      this.addIngredient(ModItems.heartShapedHerb, 5, 1024, 2).add(2, STRENGTH);
   }

   // fiel: addIngredient(Item) original — coringa de metadata 32767 (achatado no 1.21.1)
   public PizzaIngredient addIngredient(Item item, int flavor, int mask, int amplifier) {
      return this.addIngredient(new ItemStack(item), flavor, mask, amplifier);
   }

   public PizzaIngredient addIngredient(Block block, int flavor, int mask, int amplifier) {
      return this.addIngredient(new ItemStack(block), flavor, mask, amplifier);
   }

   public PizzaIngredient addIngredient(ItemStack stack, int flavor, int mask, int amplifier) {
      PizzaIngredient ingredient = new PizzaIngredient(flavor, mask, amplifier);
      this.ingredientMap.put(stack, ingredient);
      return ingredient;
   }

   // fiel: get original (match por identidade ou item; metadata 32767 achatada no 1.21.1)
   public PizzaIngredient get(ItemStack stack) {
      for (Entry<ItemStack, PizzaIngredient> e : this.ingredientMap.entrySet()) {
         ItemStack stack1 = e.getKey();
         if (stack == stack1 || stack != null && stack1 != null && stack1.getItem() == stack.getItem()) {
            return e.getValue();
         }
      }

      return null;
   }

   public Map<ItemStack, PizzaIngredient> getIngredients() {
      return this.ingredientMap;
   }
}
