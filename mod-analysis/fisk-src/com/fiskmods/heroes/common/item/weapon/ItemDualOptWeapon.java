package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.IBattlegearSheathed;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

@InterfaceList(
   {
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield"),
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IAllowItem")
   }
)
public class ItemDualOptWeapon extends ItemUntextured implements IDualOptionalItem, IPunchWeapon, IOffhandWield, IAllowItem, IBattlegearSheathed {
   public final float attackDamage;

   public ItemDualOptWeapon(float damage, int durability) {
      this.func_77625_d(1);
      this.func_77656_e(durability);
      this.func_77627_a(true);
      this.func_77664_n();
      this.attackDamage = damage;
   }

   public int getMaxDamage(ItemStack stack) {
      int i = super.getMaxDamage(stack);
      return this.isDual(stack) ? Math.round(i * 1.5F) : i;
   }

   public String func_77667_c(ItemStack stack) {
      String s = super.func_77667_c(stack);
      return this.isDual(stack) ? s + ".dual" : s;
   }

   @SideOnly(Side.CLIENT)
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      list.add(new ItemStack(item));
      list.add(IDualOptionalItem.setDual(new ItemStack(item)));
   }

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, EntityPlayer player) {
      return player.field_71075_bZ.field_75098_d;
   }

   @Override
   public boolean onEntitySwingOffHand(EntityPlayer player, ItemStack stack) {
      return false;
   }

   @Override
   public boolean onSwingEnd(EntityPlayer player, ItemStack stack, boolean right) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, EntityPlayer player) {
      return !this.isDual(stack);
   }

   public boolean allowOffhand(ItemStack main, ItemStack off) {
      return off != null && !this.isDual(off);
   }

   @Override
   public boolean renderSheathed(boolean back) {
      return false;
   }

   public int func_77619_b() {
      return 10;
   }

   public boolean func_77644_a(ItemStack stack, EntityLivingBase entity1, EntityLivingBase entity2) {
      stack.func_77972_a(1, entity2);
      return true;
   }

   public boolean func_150894_a(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase entity) {
      if (block.func_149712_f(world, x, y, z) != 0.0) {
         stack.func_77972_a(2, entity);
      }

      return true;
   }

   public Multimap func_111205_h() {
      Multimap multimap = HashMultimap.create();
      multimap.put(SharedMonsterAttributes.field_111264_e.func_111108_a(), new AttributeModifier(field_111210_e, "Weapon modifier", this.attackDamage, 0));
      return multimap;
   }
}
