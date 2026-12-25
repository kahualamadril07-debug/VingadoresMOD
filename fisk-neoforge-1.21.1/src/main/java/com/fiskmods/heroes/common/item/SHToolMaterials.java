package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import com.fiskmods.heroes.common.item.ModItems;

/** Port fiel de MATERIAL_TUTRIDIUM (EnumHelper.addToolMaterial 1.7.10): TUTRIDIUM(3, 1652, 10.0F, 2.0F, 8). */
public class SHToolMaterials {
   public static final Tier TUTRIDIUM = new Tier() {
      @Override
      public int getUses() {
         return 1652;
      }

      @Override
      public float getSpeed() {
         return 10.0F;
      }

      @Override
      public float getAttackDamageBonus() {
         return 2.0F;
      }

      @Override
      public int getEnchantmentValue() {
         return 8;
      }

      @Override
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_DIAMOND_TOOL; // fiel: harvest level 3 = diamante
      }

      @Override
      public Ingredient getRepairIngredient() {
         return Ingredient.of(new net.minecraft.world.item.ItemStack(ModItems.tutridiumGem)); // fiel: setRepairItem(tutridiumGem)
      }
   };
}
