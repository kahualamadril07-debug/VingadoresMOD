package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;

/**
 * Port fiel de ArrowTypeVial (1.7.10): flecha vial (poção bebível).
 * NOTA (1.21.1/lote item): ícones/subitens criativos (IIcon) sem equivalente;
 * efeitos/cor vêm do PotionContents do item embutido.
 */
public class ArrowTypeVial<T extends EntityTrickArrow> extends ArrowType<T> {
   public ArrowTypeVial(Class<T> clazz) {
      super(clazz);
   }

   @Override
   public ItemStack[] onEaten(ItemStack stack, Level world, Player player) {
      ItemStack stack1 = ItemTrickArrow.getItem(stack);
      if (stack1 != null && !world.isClientSide()) {
         PotionContents contents = stack1.get(DataComponents.POTION_CONTENTS);
         if (contents != null) {
            for (MobEffectInstance effect : contents.getAllEffects()) {
               player.addEffect(new MobEffectInstance(effect));
            }
         }
      }

      return new ItemStack[]{ArrowTypeManager.NORMAL.makeItem(), new ItemStack(Items.GLASS_BOTTLE)};
   }

   @Override
   public boolean isEdible(ItemStack stack, Player player) {
      return true;
   }

   @Override
   public UseAnim getItemUseAction(ItemStack stack) {
      return UseAnim.DRINK;
   }

   @Override
   public boolean hasEffect(ItemStack stack, int pass) {
      if (pass == 0) {
         ItemStack potion = ItemTrickArrow.getItem(stack);
         if (potion != null) {
            PotionContents contents = potion.get(DataComponents.POTION_CONTENTS);
            return contents != null && contents.getAllEffects().iterator().hasNext();
         }
      }

      return false;
   }

   @Override
   public int getRenderPasses(int metadata) {
      return 2;
   }

   @Override
   public int getColor(ItemStack stack, int pass) {
      if (pass == 0) {
         ItemStack potion = ItemTrickArrow.getItem(stack);
         if (potion != null) {
            PotionContents contents = potion.get(DataComponents.POTION_CONTENTS);
            if (contents != null) {
               return contents.getColor();
            }
         }
      }

      return super.getColor(stack, pass);
   }
}
