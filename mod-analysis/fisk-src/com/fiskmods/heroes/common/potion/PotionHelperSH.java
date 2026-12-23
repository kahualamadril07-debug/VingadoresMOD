package com.fiskmods.heroes.common.potion;

import codechicken.nei.recipe.BrewingRecipeHandler;
import com.fiskmods.heroes.SHReflection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.init.Items;
import net.minecraft.item.ItemPotion;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionHelper;
import net.minecraft.util.MathHelper;

public class PotionHelperSH {
   public static final String NETHER_WART = "+4";
   public static final String SUGAR = "-0+1-2-3&4-4+13";
   public static final String GHAST_TEAR = "+0-1-2-3&4-4+13";
   public static final String SPIDER_EYE = "-0-1+2-3&4-4+13";
   public static final String FERM_SPIDER_EYE = "-0+3-4+13";
   public static final String GLISTERING_MELON = "+0-1+2-3&4-4+13";
   public static final String BLAZE_POWDER = "+0-1-2+3&4-4+13";
   public static final String MAGMA_CREAM = "+0+1-2-3&4-4+13";
   public static final String REDSTONE = "-5+6-7";
   public static final String GLOWSTONE = "+5-6-7";
   public static final String GUNPOWDER = "+14&13-13";
   public static final String GOLDEN_CARROT = "-0+1+2-3+13&4-4";
   public static final String PUFFERFISH = "+0-1+2+3+13&4-4";
   private static final HashMap REQUIREMENTS = new HashMap();
   private static final HashMap AMPLIFIERS = new HashMap();
   private static final String[] potionPrefixes = new String[]{
      "potion.prefix.mundane",
      "potion.prefix.uninteresting",
      "potion.prefix.bland",
      "potion.prefix.clear",
      "potion.prefix.milky",
      "potion.prefix.diffuse",
      "potion.prefix.artless",
      "potion.prefix.thin",
      "potion.prefix.awkward",
      "potion.prefix.flat",
      "potion.prefix.bulky",
      "potion.prefix.bungling",
      "potion.prefix.buttered",
      "potion.prefix.smooth",
      "potion.prefix.suave",
      "potion.prefix.debonair",
      "potion.prefix.thick",
      "potion.prefix.elegant",
      "potion.prefix.fancy",
      "potion.prefix.charming",
      "potion.prefix.dashing",
      "potion.prefix.refined",
      "potion.prefix.cordial",
      "potion.prefix.sparkling",
      "potion.prefix.potent",
      "potion.prefix.foul",
      "potion.prefix.odorless",
      "potion.prefix.rank",
      "potion.prefix.harsh",
      "potion.prefix.acrid",
      "potion.prefix.gross",
      "potion.prefix.stinky"
   };
   public static final char C = '+';
   public static final char C1 = '&';

   public PotionHelperSH() {
   }

   public static boolean checkFlag(int metadata, int bit) {
      return (metadata & 1 << bit) != 0;
   }

   private static int isFlagSet(int metadata, int bit) {
      return checkFlag(metadata, bit) ? 1 : 0;
   }

   private static int isFlagUnset(int metadata, int bit) {
      return checkFlag(metadata, bit) ? 0 : 1;
   }

   public static int func_77909_a(int p_77909_0_) {
      return func_77908_a(p_77909_0_, 5, 4, 3, 2, 1);
   }

   public static String func_77905_c(int p_77905_0_) {
      int j = func_77909_a(p_77905_0_);
      return potionPrefixes[j];
   }

   private static int func_77904_a(boolean not, boolean multiply, boolean invert, int equalityOp, int bitIndex, int factor, int metadata) {
      int result = 0;
      if (not) {
         result = isFlagUnset(metadata, bitIndex);
      } else if (equalityOp != -1) {
         if (equalityOp == 0 && countSetFlags(metadata) == bitIndex) {
            result = 1;
         } else if (equalityOp == 1 && countSetFlags(metadata) > bitIndex) {
            result = 1;
         } else if (equalityOp == 2 && countSetFlags(metadata) < bitIndex) {
            result = 1;
         }
      } else {
         result = isFlagSet(metadata, bitIndex);
      }

      if (multiply) {
         result *= factor;
      }

      if (invert) {
         result *= -1;
      }

      return result;
   }

   private static int countSetFlags(int num) {
      int i;
      for (i = 0; num > 0; i++) {
         num &= num - 1;
      }

      return i;
   }

   private static int parsePotionEffects(String effects, int start, int end, int metadata) {
      if (start < effects.length() && end >= 0 && start < end) {
         int orIndex = effects.indexOf(124, start);
         if (orIndex >= 0 && orIndex < end) {
            int i1 = parsePotionEffects(effects, start, orIndex - 1, metadata);
            if (i1 > 0) {
               return i1;
            }

            int j2 = parsePotionEffects(effects, orIndex + 1, end, metadata);
            return j2 > 0 ? j2 : 0;
         } else {
            int andIndex = effects.indexOf(38, start);
            if (andIndex >= 0 && andIndex < end) {
               int j2 = parsePotionEffects(effects, start, andIndex - 1, metadata);
               if (j2 <= 0) {
                  return 0;
               }

               int k2 = parsePotionEffects(effects, andIndex + 1, end, metadata);
               return k2 <= 0 ? 0 : (j2 > k2 ? j2 : k2);
            } else {
               boolean flag = false;
               boolean multiply = false;
               boolean performOperation = false;
               boolean not = false;
               boolean invert = false;
               byte equalityOp = -1;
               int bitIndex = 0;
               int factor = 0;
               int newMetadata = 0;

               for (int i = start; i < end; i++) {
                  char c = effects.charAt(i);
                  if (c >= '0' && c <= '9') {
                     if (flag) {
                        factor = c - '0';
                        multiply = true;
                     } else {
                        bitIndex *= 10;
                        bitIndex += c - '0';
                        performOperation = true;
                     }
                  } else if (c == '*') {
                     flag = true;
                  } else if (c == '!') {
                     if (performOperation) {
                        newMetadata += func_77904_a(not, multiply, invert, equalityOp, bitIndex, factor, metadata);
                        not = false;
                        invert = false;
                        flag = false;
                        multiply = false;
                        performOperation = false;
                        factor = 0;
                        bitIndex = 0;
                        equalityOp = -1;
                     }

                     not = true;
                  } else if (c == '-') {
                     if (performOperation) {
                        newMetadata += func_77904_a(not, multiply, invert, equalityOp, bitIndex, factor, metadata);
                        not = false;
                        invert = false;
                        flag = false;
                        multiply = false;
                        performOperation = false;
                        factor = 0;
                        bitIndex = 0;
                        equalityOp = -1;
                     }

                     invert = true;
                  } else if (c != '=' && c != '<' && c != '>') {
                     if (c == '+' && performOperation) {
                        newMetadata += func_77904_a(not, multiply, invert, equalityOp, bitIndex, factor, metadata);
                        not = false;
                        invert = false;
                        flag = false;
                        multiply = false;
                        performOperation = false;
                        factor = 0;
                        bitIndex = 0;
                        equalityOp = -1;
                     }
                  } else {
                     if (performOperation) {
                        newMetadata += func_77904_a(not, multiply, invert, equalityOp, bitIndex, factor, metadata);
                        not = false;
                        invert = false;
                        flag = false;
                        multiply = false;
                        performOperation = false;
                        factor = 0;
                        bitIndex = 0;
                        equalityOp = -1;
                     }

                     if (c == '=') {
                        equalityOp = 0;
                     } else if (c == '<') {
                        equalityOp = 2;
                     } else if (c == '>') {
                        equalityOp = 1;
                     }
                  }
               }

               if (performOperation) {
                  newMetadata += func_77904_a(not, multiply, invert, equalityOp, bitIndex, factor, metadata);
               }

               return newMetadata;
            }
         }
      } else {
         return 0;
      }
   }

   public static List getPotionEffects(int metadata, boolean flag) {
      ArrayList effects = null;

      for (Potion potion : Potion.field_76425_a) {
         if (potion != null && (!potion.func_76395_i() || flag)) {
            String requirements = (String)REQUIREMENTS.get(potion.func_76396_c());
            if (requirements != null) {
               int duration = parsePotionEffects(requirements, 0, requirements.length(), metadata);
               if (duration > 0) {
                  int amplifier = 0;
                  String amplifiers = (String)AMPLIFIERS.get(potion.func_76396_c());
                  if (amplifiers != null) {
                     amplifier = parsePotionEffects(amplifiers, 0, amplifiers.length(), metadata);
                     if (amplifier < 0) {
                        amplifier = 0;
                     }
                  }

                  if (potion.func_76403_b()) {
                     duration = 1;
                  } else {
                     duration = 1200 * (duration * 5 - 2);
                     duration >>= amplifier;
                     duration = (int)Math.round(duration * potion.func_76388_g());
                     if ((metadata & 16384) != 0) {
                        duration = MathHelper.func_76123_f(duration * 0.75F);
                     }
                  }

                  if (effects == null) {
                     effects = new ArrayList();
                  }

                  PotionEffect effect = new PotionEffect(potion.func_76396_c(), duration, amplifier);
                  if ((metadata & 16384) != 0) {
                     effect.func_82721_a(true);
                  }

                  effects.add(effect);
               }
            }
         }
      }

      return effects;
   }

   private static int brewBitOperations(int metadata, int bitIndex, boolean remove, boolean toggle, boolean resetIfAbsent) {
      if (resetIfAbsent) {
         if (!checkFlag(metadata, bitIndex)) {
            return 0;
         }
      } else if (remove) {
         metadata &= ~(1 << bitIndex);
      } else if (toggle) {
         if (!checkFlag(metadata, bitIndex)) {
            metadata |= 1 << bitIndex;
         } else {
            metadata &= ~(1 << bitIndex);
         }
      } else {
         metadata |= 1 << bitIndex;
      }

      return metadata;
   }

   public static int applyIngredient(int metadata, String effects) {
      int length = effects.length();
      boolean performOperation = false;
      boolean toggle = false;
      boolean remove = false;
      boolean resetIfAbsent = false;
      int bitIndex = 0;

      for (int i = 0; i < length; i++) {
         char c = effects.charAt(i);
         if (c >= '0' && c <= '9') {
            bitIndex *= 10;
            bitIndex += c - '0';
            performOperation = true;
         } else if (isOperator(c)) {
            if (performOperation) {
               metadata = brewBitOperations(metadata, bitIndex, remove, toggle, resetIfAbsent);
               resetIfAbsent = false;
               toggle = false;
               remove = false;
               performOperation = false;
               bitIndex = 0;
            }

            if (c == '!') {
               toggle = true;
            } else if (c == '-') {
               remove = true;
            } else if (c == '&') {
               resetIfAbsent = true;
            }
         }
      }

      if (performOperation) {
         metadata = brewBitOperations(metadata, bitIndex, remove, toggle, resetIfAbsent);
      }

      return metadata & 32767;
   }

   public static boolean isOperator(char c) {
      return c == '+' || c == '-' || c == '&' || c == '!';
   }

   public static int func_77908_a(int num, int p_77908_1_, int p_77908_2_, int p_77908_3_, int p_77908_4_, int p_77908_5_) {
      return (checkFlag(num, p_77908_1_) ? 16 : 0)
         | (checkFlag(num, p_77908_2_) ? 8 : 0)
         | (checkFlag(num, p_77908_3_) ? 4 : 0)
         | (checkFlag(num, p_77908_4_) ? 2 : 0)
         | (checkFlag(num, p_77908_5_) ? 1 : 0);
   }

   public static void refresh() {
      new SHReflection.GenericField<>(PotionHelper.class, HashMap.class, "field_77925_n").get(null).clear();
      new SHReflection.GenericField<>(ItemPotion.class, HashMap.class, "effectCache").get(Items.field_151068_bn).clear();
      new SHReflection.GenericField<>(ItemPotion.class, Map.class, "field_77835_b").get(Items.field_151068_bn).clear();
      new SHReflection.GenericField<>(BrewingRecipeHandler.class, HashSet.class, "apotions").get(null).clear();
      SHPotions.register();
      BrewingRecipeHandler.searchPotions();
   }

   static {
      REQUIREMENTS.put(Potion.field_76428_l.func_76396_c(), "0 & !1 & !2 & !3 & 0+6");
      REQUIREMENTS.put(Potion.field_76424_c.func_76396_c(), "!0 & 1 & !2 & !3 & 1+6");
      REQUIREMENTS.put(Potion.field_76426_n.func_76396_c(), "0 & 1 & !2 & !3 & 0+6");
      REQUIREMENTS.put(Potion.field_76432_h.func_76396_c(), "0 & !1 & 2 & !3");
      REQUIREMENTS.put(Potion.field_76436_u.func_76396_c(), "!0 & !1 & 2 & !3 & 2+6");
      REQUIREMENTS.put(Potion.field_76437_t.func_76396_c(), "!0 & !1 & !2 & 3 & 3+6");
      REQUIREMENTS.put(Potion.field_76433_i.func_76396_c(), "!0 & !1 & 2 & 3");
      REQUIREMENTS.put(Potion.field_76421_d.func_76396_c(), "!0 & 1 & !2 & 3 & 3+6");
      REQUIREMENTS.put(Potion.field_76420_g.func_76396_c(), "0 & !1 & !2 & 3 & 3+6");
      REQUIREMENTS.put(Potion.field_76439_r.func_76396_c(), "!0 & 1 & 2 & !3 & 2+6");
      REQUIREMENTS.put(Potion.field_76441_p.func_76396_c(), "!0 & 1 & 2 & 3 & 2+6");
      REQUIREMENTS.put(Potion.field_76427_o.func_76396_c(), "0 & !1 & 2 & 3 & 2+6");
      AMPLIFIERS.put(Potion.field_76424_c.func_76396_c(), "5");
      AMPLIFIERS.put(Potion.field_76422_e.func_76396_c(), "5");
      AMPLIFIERS.put(Potion.field_76420_g.func_76396_c(), "5");
      AMPLIFIERS.put(Potion.field_76428_l.func_76396_c(), "5");
      AMPLIFIERS.put(Potion.field_76433_i.func_76396_c(), "5");
      AMPLIFIERS.put(Potion.field_76432_h.func_76396_c(), "5");
      AMPLIFIERS.put(Potion.field_76429_m.func_76396_c(), "5");
      AMPLIFIERS.put(Potion.field_76436_u.func_76396_c(), "5");
   }
}
