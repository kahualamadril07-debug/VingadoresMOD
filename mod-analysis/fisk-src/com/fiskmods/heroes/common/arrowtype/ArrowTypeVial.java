package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ArrowTypeVial<T extends EntityTrickArrow> extends ArrowType<T> {
   @SideOnly(Side.CLIENT)
   public IIcon potionOverlay;

   public ArrowTypeVial(Class<T> clazz) {
      super(clazz);
   }

   @Override
   public void getSubItems(Item item, CreativeTabs tab, List list) {
      List<ItemStack> subItems = new ArrayList<>();
      Items.field_151068_bn.func_150895_a(Items.field_151068_bn, Items.field_151068_bn.func_77640_w(), subItems);

      for (ItemStack potion : subItems) {
         if (!ItemPotion.func_77831_g(potion.func_77960_j())) {
            ItemStack stack = this.makeItem();
            potion.func_77964_b(potion.func_77960_j() & -8193 | 16384);
            ItemTrickArrow.setItem(stack, potion);
            list.add(stack);
         }
      }
   }

   @Override
   public void getListItems(Item item, CreativeTabs tab, List list) {
      ItemStack stack = new ItemStack(item, 1, getIdFromArrow(this));
      ItemTrickArrow.setItem(stack, new ItemStack(Items.field_151068_bn, 1, 16384));
      list.add(stack);
   }

   @Override
   public ItemStack[] onEaten(ItemStack stack, World world, EntityPlayer player) {
      ItemStack stack1 = ItemTrickArrow.getItem(stack);
      if (stack1 != null && !world.field_72995_K) {
         List list = Items.field_151068_bn.func_77832_l(stack1);
         if (list != null) {
            for (PotionEffect potioneffect : list) {
               player.func_70690_d(new PotionEffect(potioneffect));
            }
         }
      }

      return new ItemStack[]{ArrowTypeManager.NORMAL.makeItem(), new ItemStack(Items.field_151069_bo)};
   }

   @Override
   public boolean isEdible(ItemStack stack, EntityPlayer player) {
      return true;
   }

   @Override
   public EnumAction getItemUseAction(ItemStack stack) {
      return EnumAction.drink;
   }

   @Override
   public boolean hasEffect(ItemStack stack, int pass) {
      if (pass == 0) {
         ItemStack potion = ItemTrickArrow.getItem(stack);
         if (potion != null) {
            List list = Items.field_151068_bn.func_77832_l(potion);
            return list != null && !list.isEmpty();
         }
      }

      return false;
   }

   @Override
   public IIcon getItemIcon(int damage, int pass) {
      return pass == 0 ? this.potionOverlay : super.getItemIcon(damage, pass);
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
            return Items.field_151068_bn.func_77620_a(potion.func_77960_j());
         }
      }

      return super.getColor(stack, pass);
   }

   @Override
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.potionOverlay = iconRegister.func_94245_a(this.getTextureName() + "_overlay");
   }
}
