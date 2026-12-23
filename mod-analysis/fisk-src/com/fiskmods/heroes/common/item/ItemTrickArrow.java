package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemTrickArrow extends ItemFood implements IItemListEntry {
   public static final String NO_ENTITY = "NoEntity";

   public ItemTrickArrow() {
      super(0, 0.0F, false);
      this.func_77627_a(true);
   }

   public static ArrowType getType(ItemStack stack) {
      return ArrowType.getArrowById(stack.func_77960_j());
   }

   public static ItemStack getItem(ItemStack stack) {
      if (stack.func_77942_o()) {
         if (stack.func_77978_p().func_74764_b("FireworksItem")) {
            stack.func_77978_p().func_74782_a("AttachedItem", stack.func_77978_p().func_74775_l("FireworksItem"));
            stack.func_77978_p().func_82580_o("FireworksItem");
         }

         if (stack.func_77978_p().func_74764_b("AttachedItem")) {
            return ItemStack.func_77949_a(stack.func_77978_p().func_74775_l("AttachedItem"));
         }
      }

      return null;
   }

   public static void setItem(ItemStack stack, ItemStack stack1) {
      if (stack1 == null) {
         if (stack.func_77942_o() && stack.func_77978_p().func_74764_b("AttachedItem")) {
            stack.func_77978_p().func_82580_o("AttachedItem");
         }
      } else {
         if (!stack.func_77942_o()) {
            stack.func_77982_d(new NBTTagCompound());
         }

         NBTTagCompound nbttagcompound = new NBTTagCompound();
         stack1.func_77955_b(nbttagcompound);
         stack.func_77978_p().func_74782_a("AttachedItem", nbttagcompound);
      }
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      if (getType(stack).isEdible(stack, player)) {
         player.func_71008_a(stack, this.func_77626_a(stack));
      }

      return stack;
   }

   public ItemStack func_77654_b(ItemStack stack, World world, EntityPlayer player) {
      ArrowType type = getType(stack);
      if (this.func_77661_b(stack) == EnumAction.eat) {
         player.func_71024_bL().func_151686_a(this, stack);
         world.func_72956_a(player, "random.burp", 0.5F, world.field_73012_v.nextFloat() * 0.1F + 0.9F);
         this.func_77849_c(stack, world, player);
      }

      ItemStack[] result = type.onEaten(stack, world, player);
      if (!player.field_71075_bZ.field_75098_d) {
         if (result.length > 0) {
            for (int i = 1; i < result.length; i++) {
               player.field_71071_by.func_70441_a(result[i]);
            }

            if (--stack.field_77994_a <= 0) {
               return result[0];
            }

            player.field_71071_by.func_70441_a(result[0]);
         } else {
            stack.field_77994_a--;
         }
      }

      return stack;
   }

   public int func_150905_g(ItemStack stack) {
      return getType(stack).getHealAmount(stack);
   }

   public float func_150906_h(ItemStack stack) {
      return getType(stack).getSaturationModifier(stack);
   }

   public EnumAction func_77661_b(ItemStack stack) {
      return getType(stack).getItemUseAction(stack);
   }

   public int func_77626_a(ItemStack stack) {
      return getType(stack).getMaxItemUseDuration(stack);
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      getType(stack).addInformation(stack, player, list, flag);
      if (flag && stack.func_77942_o() && stack.func_77978_p().func_74767_n("NoEntity")) {
         list.add(EnumChatFormatting.DARK_GRAY.toString() + EnumChatFormatting.ITALIC + StatCollector.func_74838_a("tooltip.trickArrow.noEntity"));
      }
   }

   public String func_77667_c(ItemStack stack) {
      return "item.arrow_" + getType(stack).getRegistryName().func_110623_a();
   }

   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      for (ArrowType type : ArrowType.REGISTRY) {
         type.getSubItems(item, tab, list);
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean hasEffect(ItemStack stack, int pass) {
      return getType(stack).hasEffect(stack, pass);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77618_c(int damage, int pass) {
      return ArrowType.getArrowById(damage).getItemIcon(damage, pass);
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77617_a(int damage) {
      return ArrowType.getArrowById(damage).getItemIcon(damage, 0);
   }

   public int getRenderPasses(int metadata) {
      return ArrowType.getArrowById(metadata).getRenderPasses(metadata);
   }

   public boolean func_77623_v() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public int func_82790_a(ItemStack stack, int pass) {
      return getType(stack).getColor(stack, pass);
   }

   public void func_94581_a(IIconRegister iconRegister) {
      for (ArrowType type : ArrowType.REGISTRY) {
         type.registerIcons(iconRegister);
      }
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      for (ArrowType type : ArrowType.REGISTRY) {
         type.getListItems(item, tab, list);
      }
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return getType(stack).getPageLink(stack);
   }
}
