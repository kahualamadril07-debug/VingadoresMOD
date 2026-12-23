package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.Level;

public class ItemMiniSuit extends ItemFlashRing {
   private static final Predicate<Hero> PREDICATE = t -> !t.isHidden() && t.getKeyBinding("MINIATURIZE_SUIT") > 0;

   public ItemMiniSuit() {
   }

   @Override
   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (!stack.hasTagCompound()) {
         Hero hero = Hero.REGISTRY.getValues().stream().filter(PREDICATE).findFirst().orElse(null);
         stack.setTagCompound(new CompoundTag());
         if (hero != null) {
            setContainedArmor(stack, hero.getDefault().createArmorStacks());
         }
      } else if (stack.getTagCompound().hasKey("Suit", 8)) {
         HeroIteration iter = HeroIteration.lookup(stack.getTagCompound().getString("Suit"));
         if (iter != null) {
            setContainedArmor(stack, iter.createArmorStacks());
         }

         stack.getTagCompound().removeTag("Suit");
      }

      ItemStack[] armorFromNBT = getArmorFromNBT(stack);
      if (armorFromNBT != null) {
         player.setCurrentItemOrArmor(0, null);

         for (int i = 0; i < 4; i++) {
            this.swapArmor(player, armorFromNBT[i], 3 - i);
         }
      }

      return stack;
   }

   @Override
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      Hero.REGISTRY.getValues().stream().filter(PREDICATE).sorted().forEach(t -> {
         if (tab == null) {
            t.getIterations().stream().sorted().forEach(t1 -> list.add(create(item, t1)));
         } else {
            list.add(create(item, t.getDefault()));
         }
      });
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      Hero.REGISTRY.getValues().stream().filter(PREDICATE).findFirst().ifPresent(t -> list.add(create(item, t.getDefault())));
   }
}
