package com.fiskmods.heroes.common.arrowtype;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.ArrayList;
import java.util.List;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.level.Level;

public class ArrowTypeVial<T extends EntityTrickArrow> extends ArrowType<T> {
   @SideOnly(Side.CLIENT)
   public IIcon potionOverlay;

   public ArrowTypeVial(Class<T> clazz) {
      super(clazz);
   }

   @Override
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      List<ItemStack> subItems = new ArrayList<>();
      Items.potionitem.getSubItems(Items.potionitem, Items.potionitem.getCreativeTab(), subItems);

      for (ItemStack potion : subItems) {
         if (!ItemPotion.isSplash(potion.getMetadata())) {
            ItemStack stack = this.makeItem();
            potion.setMetadata(potion.getMetadata() & -8193 | 16384);
            ItemTrickArrow.setItem(stack, potion);
            list.add(stack);
         }
      }
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      ItemStack stack = new ItemStack(item, 1, getIdFromArrow(this));
      ItemTrickArrow.setItem(stack, new ItemStack(Items.potionitem, 1, 16384));
      list.add(stack);
   }

   @Override
   public ItemStack[] onEaten(ItemStack stack, Level world, Player player) {
      ItemStack stack1 = ItemTrickArrow.getItem(stack);
      if (stack1 != null && !world.isRemote) {
         List list = Items.potionitem.getEffects(stack1);
         if (list != null) {
            for (MobEffectInstance potioneffect : list) {
               player.addPotionEffect(new MobEffectInstance(potioneffect));
            }
         }
      }

      return new ItemStack[]{ArrowTypeManager.NORMAL.makeItem(), new ItemStack(Items.glass_bottle)};
   }

   @Override
   public boolean isEdible(ItemStack stack, Player player) {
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
            List list = Items.potionitem.getEffects(potion);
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
            return Items.potionitem.getColorFromDamage(potion.getMetadata());
         }
      }

      return super.getColor(stack, pass);
   }

   @Override
   public void registerIcons(IIconRegister iconRegister) {
      super.registerIcons(iconRegister);
      this.potionOverlay = iconRegister.registerIcon(this.getTextureName() + "_overlay");
   }
}
