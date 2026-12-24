package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.TagParser;
import com.fiskmods.heroes.common.compat.NbtException;
import net.minecraft.nbt.CompoundTag;

public class ArrowTypeFirework extends ArrowType {
   public static final String FIREWORK_TAG = "{Fireworks:{Flight:3b,Explosions:[{Type:0b,Colors:[15790320,11743532]}]}}";

   public ArrowTypeFirework(Class<? extends EntityTrickArrow> clazz) {
      super(clazz);
   }

   @Override
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      ItemStack stack = this.makeItem();

      try {
         CompoundTag nbt = (CompoundTag)JsonToNBT.func_150315_a("{Fireworks:{Flight:3b,Explosions:[{Type:0b,Colors:[15790320,11743532]}]}}");
         ItemStack firework = new ItemStack(Items.fireworks);
         firework.setTag(nbt);
         ItemTrickArrow.setItem(stack, firework);
      } catch (NBTException e) {
         e.printStackTrace();
      }

      list.add(stack);
   }
}
