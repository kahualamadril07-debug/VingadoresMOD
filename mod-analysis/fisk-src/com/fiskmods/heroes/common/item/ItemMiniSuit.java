package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ItemMiniSuit extends ItemFlashRing {
   private static final Predicate<Hero> PREDICATE = t -> !t.isHidden() && t.getKeyBinding("MINIATURIZE_SUIT") > 0;

   public ItemMiniSuit() {
   }

   @Override
   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      if (!stack.func_77942_o()) {
         Hero hero = Hero.REGISTRY.getValues().stream().filter(PREDICATE).findFirst().orElse(null);
         stack.func_77982_d(new NBTTagCompound());
         if (hero != null) {
            setContainedArmor(stack, hero.getDefault().createArmorStacks());
         }
      } else if (stack.func_77978_p().func_150297_b("Suit", 8)) {
         HeroIteration iter = HeroIteration.lookup(stack.func_77978_p().func_74779_i("Suit"));
         if (iter != null) {
            setContainedArmor(stack, iter.createArmorStacks());
         }

         stack.func_77978_p().func_82580_o("Suit");
      }

      ItemStack[] armorFromNBT = getArmorFromNBT(stack);
      if (armorFromNBT != null) {
         player.func_70062_b(0, null);

         for (int i = 0; i < 4; i++) {
            this.swapArmor(player, armorFromNBT[i], 3 - i);
         }
      }

      return stack;
   }

   @Override
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      Hero.REGISTRY.getValues().stream().filter(PREDICATE).sorted().forEach(t -> {
         if (tab == null) {
            t.getIterations().stream().sorted().forEach(t1 -> list.add(create(item, t1)));
         } else {
            list.add(create(item, t.getDefault()));
         }
      });
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      Hero.REGISTRY.getValues().stream().filter(PREDICATE).findFirst().ifPresent(t -> list.add(create(item, t.getDefault())));
   }
}
