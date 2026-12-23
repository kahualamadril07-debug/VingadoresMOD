package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;

public class ArrowTypeFirework extends ArrowType {
   public static final String FIREWORK_TAG = "{Fireworks:{Flight:3b,Explosions:[{Type:0b,Colors:[15790320,11743532]}]}}";

   public ArrowTypeFirework(Class<? extends EntityTrickArrow> clazz) {
      super(clazz);
   }

   @Override
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      ItemStack stack = this.makeItem();

      try {
         NBTTagCompound nbt = (NBTTagCompound)JsonToNBT.func_150315_a("{Fireworks:{Flight:3b,Explosions:[{Type:0b,Colors:[15790320,11743532]}]}}");
         ItemStack firework = new ItemStack(Items.field_151152_bP);
         firework.func_77982_d(nbt);
         ItemTrickArrow.setItem(stack, firework);
      } catch (NBTException e) {
         e.printStackTrace();
      }

      list.add(stack);
   }
}
