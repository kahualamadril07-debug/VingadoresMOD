package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class ItemMiniSuit extends ItemFlashRing {
   private static final Predicate<Hero> PREDICATE = t -> !t.isHidden() && t.getKeyBinding("MINIATURIZE_SUIT") > 0;

   public ItemMiniSuit() {
   }

   @Override
   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (!stack.hasTag()) {
         Hero hero = Hero.REGISTRY.getValues().stream().filter(PREDICATE).findFirst().orElse(null);
         stack.setTag(new CompoundTag());
         if (hero != null) {
            setContainedArmor(stack, hero.getDefault().createArmorStacks());
         }
      } else if (stack.getTag().contains("Suit", 8)) {
         HeroIteration iter = HeroIteration.lookup(stack.getTag().getString("Suit"));
         if (iter != null) {
            setContainedArmor(stack, iter.createArmorStacks());
         }

         stack.getTag().remove("Suit");
      }

      ItemStack[] armorFromNBT = getArmorFromNBT(stack);
      if (armorFromNBT != null) {
         player.setItemSlot(0, null);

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
