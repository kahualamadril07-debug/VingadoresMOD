package com.fiskmods.heroes.common.recipe.pizza;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.potion.SHPotions;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;

public enum PizzaRecipes implements FlavorAttributes {
   INSTANCE;

   private final Map<ItemStack, PizzaIngredient> ingredientMap = new HashMap<>();
   private static final int DURATION = 100;
   private static final int DURATION_ULT = 500;
   private static final PizzaEffect BLINDNESS = new PizzaPotionEffect(Potion.field_76440_q, 100);
   private static final PizzaEffect FATIGUE = new PizzaPotionEffect(Potion.field_76419_f, 100);
   private static final PizzaEffect FIRE = new PizzaPotionEffect(Potion.field_76426_n, 100);
   private static final PizzaEffect FIRE_ULT = new PizzaPotionEffect(Potion.field_76426_n, 500);
   private static final PizzaEffect HASTE = new PizzaPotionEffect(Potion.field_76422_e, 100);
   private static final PizzaEffect HASTE_II = new PizzaPotionEffect(Potion.field_76422_e, 100, 1);
   private static final PizzaEffect HUNGER_II = new PizzaPotionEffect(Potion.field_76438_s, 100, 1);
   private static final PizzaEffect INVIS = new PizzaPotionEffect(Potion.field_76441_p, 100);
   private static final PizzaEffect JUMP = new PizzaPotionEffect(Potion.field_76430_j, 100);
   private static final PizzaEffect NAUSEA = new PizzaPotionEffect(Potion.field_76431_k, 140);
   private static final PizzaEffect NIGHTVIS = new PizzaPotionEffect(Potion.field_76439_r, 100);
   private static final PizzaEffect POISON = new PizzaPotionEffect(Potion.field_76436_u, 100);
   private static final PizzaEffect REGEN = new PizzaPotionEffect(Potion.field_76428_l, 100);
   private static final PizzaEffect REGEN_II = new PizzaPotionEffect(Potion.field_76428_l, 100, 1);
   private static final PizzaEffect REGEN_V_ULT = new PizzaPotionEffect(Potion.field_76428_l, 500, 4);
   private static final PizzaEffect RESISTANCE = new PizzaPotionEffect(Potion.field_76429_m, 100);
   private static final PizzaEffect RESISTANCE_ULT = new PizzaPotionEffect(Potion.field_76429_m, 500);
   private static final PizzaEffect RESISTANCE_II = new PizzaPotionEffect(Potion.field_76429_m, 100, 1);
   private static final PizzaEffect SLOWNESS = new PizzaPotionEffect(Potion.field_76421_d, 100);
   private static final PizzaEffect SLOWNESS_V = new PizzaPotionEffect(Potion.field_76421_d, 100, 4);
   private static final PizzaEffect SPACEBREATH = new PizzaPotionEffect(SHPotions.spaceBreathing, 100);
   private static final PizzaEffect SPEED = new PizzaPotionEffect(Potion.field_76424_c, 100);
   private static final PizzaEffect SPEED_II = new PizzaPotionEffect(Potion.field_76424_c, 100, 1);
   private static final PizzaEffect STRENGTH = new PizzaPotionEffect(Potion.field_76420_g, 100);
   private static final PizzaEffect WATERBREATH = new PizzaPotionEffect(Potion.field_76427_o, 100);
   private static final PizzaEffect WEAKNESS = new PizzaPotionEffect(Potion.field_76437_t, 100);
   private static final PizzaEffect WITHER = new PizzaPotionEffect(Potion.field_82731_v, 200);
   private static final PizzaEffect FLASHBANG_ = new PizzaStatEffect(StatEffect.FLASHBANG, 100);
   private static final PizzaEffect TUTPOISON = new PizzaStatEffect(StatEffect.TUTRIDIUM_POISON, 100);
   private static final PizzaEffect IGNITE_3 = new PizzaFireEffect(3);
   private static final PizzaEffect IGNITE_5 = new PizzaFireEffect(5);
   private static final PizzaEffect EXPLODE_01 = new PizzaExplosionEffect(0.1F);
   private static final PizzaEffect EXPLODE_05 = new PizzaExplosionEffect(0.5F);
   private static final PizzaEffect TELEPORT_20 = new PizzaTeleportEffect(20.0F);
   private static final PizzaEffect TELEPORT_100 = new PizzaTeleportEffect(100.0F);
   private static final PizzaEffect DMG_4 = new PizzaDamageEffect(DamageSource.field_76377_j, 4.0F);
   private static final PizzaEffect HEAL_05 = new PizzaHealEffect(0.5F);
   private static final PizzaEffect HEAL_1 = new PizzaHealEffect(1.0F);
   private static final PizzaEffect FOOD_1 = new PizzaFoodEffect(1, 0.0F);
   private static final PizzaEffect FOOD_N1 = new PizzaFoodEffect(-1, 0.0F);
   private static final PizzaEffect SATUR_20 = new PizzaFoodEffect(0, 0.2F);
   private static final PizzaEffect SATUR_50 = new PizzaFoodEffect(0, 0.5F);

   PizzaRecipes() {
   }

   public void register() {
      this.addIngredient(Items.field_151083_be, 12288, 1, 2).add(4096, FOOD_1).add(8192, SATUR_20);
      this.addIngredient(Items.field_151157_am, 4096, 128, 0).add(4096, SATUR_20);
      this.addIngredient(Items.field_151102_aT, 2049, 12, 0).add(1, SPEED).add(2048, SLOWNESS);
      this.addIngredient(Items.field_151078_bh, 520, 65536, 16).add(8, HUNGER_II);
      this.addIngredient(Items.field_151123_aH, 2176, 33280, 0).add(128, JUMP).add(2048, SLOWNESS);
      this.addIngredient(Items.field_151064_bs, 260, 1024, 0).add(4, IGNITE_5).add(256, FIRE);
      this.addIngredient(Blocks.field_150359_w, 32768, 0, 512).add(32768, WEAKNESS).add(32768, DMG_4);
      this.addIngredient(new ItemStack(Items.field_151144_bL, 1, 1), 32784, 4, 65536).add(16, WITHER);
      this.addIngredient(new ItemStack(Items.field_151153_ao, 1, 1), 33, 16, 0).add(32, REGEN_V_ULT).add(32, RESISTANCE_ULT).add(32, FIRE_ULT);
      this.addIngredient(Items.field_151086_cn, 32784, 4096, 8).add(16, BLINDNESS);
      this.addIngredient(Items.field_151065_br, 516, 1024, 64).add(4, STRENGTH).add(4, IGNITE_5);
      this.addIngredient(new ItemStack(Items.field_151115_aP, 1, 0), 130, 1, 131072);
      this.addIngredient(new ItemStack(Items.field_151115_aP, 1, 2), 135168, 256, 1).add(4096, HEAL_05);
      this.addIngredient(new ItemStack(Items.field_151115_aP, 1, 3), 65664, 4, 0).add(65536, POISON).add(128, WATERBREATH);
      this.addIngredient(Blocks.field_150337_Q, 65664, 2, 8).add(65536, POISON).add(128, NAUSEA);
      this.addIngredient(Blocks.field_150338_P, 8192, 69632, 2048);
      this.addIngredient(Items.field_151152_bP, 64, 131072, 32768).add(64, FLASHBANG_).add(64, EXPLODE_01);
      this.addIngredient(Items.field_151016_H, 576, 2048, 4).add(64, EXPLODE_05);
      this.addIngredient(Items.field_151126_ay, 132096, 16388, 0);
      this.addIngredient(Blocks.field_150321_G, 512, 32768, 512).add(512, FATIGUE);
      this.addIngredient(Items.field_151079_bi, 73728, 32, 0).add(65536, TELEPORT_20);
      this.addIngredient(ModItems.captainAmericasShield, 32768, 262208, 32768).add(32768, RESISTANCE_II).add(32768, STRENGTH);
      this.addIngredient(ModItems.pizzaDough, 18432, 262144, 0).add(2048, SLOWNESS).add(16384, FATIGUE);
      this.addIngredient(Items.field_151105_aU, 2065, 32, 16).add(1, SPEED_II);
      this.addIngredient(ModItems.tutridiumGem, 32768, 64, 0).add(32768, TUTPOISON);
      this.addIngredient(Blocks.field_150346_d, 520, 8192, 0).add(8, NAUSEA);
      this.addIngredient(Items.field_151075_bm, 73728, 512, 8).add(65536, NAUSEA);
      this.addIngredient(Items.field_151034_e, 270337, 2056, 4096);
      this.addIngredient(Items.field_151005_D, 32776, 0, 0).add(32768, HASTE_II);
      this.addIngredient(Blocks.field_150467_bQ, 51200, 262177, 32768).add(32768, SLOWNESS_V).add(2048, RESISTANCE);
      this.addIngredient(Blocks.field_150434_aF, 8192, 65536, 32768);
      this.addIngredient(Items.field_151073_bk, 131088, 4, 0).add(131072, REGEN);
      this.addIngredient(Items.field_151106_aX, 2049, 8192, 512).add(1, HASTE).add(1, SPEED).add(2048, NAUSEA);
      this.addIngredient(Items.field_151060_bw, 8193, 0, 1024).add(8192, HEAL_1);
      this.addIngredient(Blocks.field_150343_Z, 32768, 64, 0).add(32768, SLOWNESS);
      this.addIngredient(Items.field_151103_aS, 33280, 131072, 0);
      this.addIngredient(Blocks.field_150330_I, 512, 0, 0);
      this.addIngredient(Items.field_151150_bK, 262176, 2, 4096).add(262144, SATUR_50).add(32, NIGHTVIS);
      this.addIngredient(Items.field_151071_bq, 73728, 1, 0).add(65536, POISON).add(8192, INVIS);
      this.addIngredient(new ItemStack(Items.field_151100_aR, 1, 0), 131200, 1, 2).add(128, BLINDNESS);
      this.addIngredient(Items.field_151070_bp, 65538, 256, 8).add(65536, POISON);
      this.addIngredient(ModItems.tomato, 8193, 49152, 262144);
      this.addIngredient(ModItems.rottenTomato, 136, 262146, 65536).add(8, HUNGER_II).add(128, NAUSEA);
      this.addIngredient(ModBlocks.nexusSoil, 516, 131072, 32).add(4, IGNITE_5);
      this.addIngredient(ModItems.eterniumShard, 32800, 16, 0).add(32, REGEN_II);
      this.addIngredient(Items.field_151110_aK, 262400, 16896, 128);
      this.addIngredient(Items.field_151061_bv, 18, 0, 8192).add(2, BLINDNESS).add(16, TELEPORT_100);
      this.addIngredient(new ItemStack(Items.field_151100_aR, 1, 4), 512, 128, 0);
      this.addIngredient(Items.field_151128_bU, 32768, 16, 16384);
      this.addIngredient(Blocks.field_150325_L, 512, 131072, 4).add(4, IGNITE_3);
      this.addIngredient(Items.field_151119_aD, 131584, 0, 256).add(512, FOOD_N1);
      this.addIngredient(Items.field_151137_ax, 514, 4096, 0).add(2, BLINDNESS);
      this.addIngredient(ModItems.radiantOlivineDust, 65538, 0, 1).add(2, NIGHTVIS);
      this.addIngredient(ModBlocks.lunarSoil, 66048, 2, 8).add(65536, POISON);
      this.addIngredient(ModBlocks.moonshroom, 1152, 768, 0).add(1024, SPACEBREATH);
      this.addIngredient(ModItems.heartShapedHerb, 5, 1024, 2).add(2, STRENGTH);
   }

   public PizzaIngredient addIngredient(Item item, int flavor, int mask, int amplifier) {
      return this.addIngredient(new ItemStack(item, 1, 32767), flavor, mask, amplifier);
   }

   public PizzaIngredient addIngredient(Block block, int flavor, int mask, int amplifier) {
      return this.addIngredient(new ItemStack(block, 1, 32767), flavor, mask, amplifier);
   }

   public PizzaIngredient addIngredient(ItemStack stack, int flavor, int mask, int amplifier) {
      PizzaIngredient ingredient = new PizzaIngredient(flavor, mask, amplifier);
      this.ingredientMap.put(stack, ingredient);
      return ingredient;
   }

   public PizzaIngredient get(ItemStack stack) {
      for (Entry<ItemStack, PizzaIngredient> e : this.ingredientMap.entrySet()) {
         ItemStack stack1 = e.getKey();
         if (stack == stack1
            || stack != null
               && stack1 != null
               && stack1.func_77973_b() == stack.func_77973_b()
               && (stack1.func_77960_j() == 32767 || stack1.func_77960_j() == stack.func_77960_j())) {
            return e.getValue();
         }
      }

      return null;
   }

   public Map<ItemStack, PizzaIngredient> getIngredients() {
      return this.ingredientMap;
   }
}
