package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.IBattlegearSheathed;
import net.minecraftforge.fml.common.Optional.Interface;
import net.minecraftforge.fml.common.Optional.InterfaceList;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@InterfaceList(
   {
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield"),
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IAllowItem")
   }
)
public class ItemDualOptSword extends ItemSwordSH implements IDualOptionalItem, IOffhandWield, IAllowItem, IBattlegearSheathed {
   public ItemDualOptSword(float damage, int durability) {
      super(damage, durability);
      this.setHasSubtypes(true);
   }

   public int getMaxDamage(ItemStack stack) {
      int i = super.getMaxDamage(stack);
      return this.isDual(stack) ? Math.round(i * 1.5F) : i;
   }

   public String getUnlocalizedName(ItemStack stack) {
      String s = super.getUnlocalizedName(stack);
      return this.isDual(stack) ? s + ".dual" : s;
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
      list.add(IDualOptionalItem.setDual(new ItemStack(item)));
   }

   @Override
   public boolean onEntitySwingOffHand(Player player, ItemStack stack) {
      return false;
   }

   @Override
   public boolean onSwingEnd(Player player, ItemStack stack, boolean right) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return !this.isDual(stack);
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return off != null && !this.isDual(off);
   }

   @Override
   public boolean renderSheathed(boolean back) {
      return false;
   }
}
