package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.IBattlegearSheathed;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraftforge.fml.common.Optional.Interface;
import net.minecraftforge.fml.common.Optional.InterfaceList;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.level.Level;

@InterfaceList(
   {
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield"),
         @Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IAllowItem")
   }
)
public class ItemDualOptWeapon extends ItemUntextured implements IDualOptionalItem, IPunchWeapon, IOffhandWield, IAllowItem, IBattlegearSheathed {
   public final float attackDamage;

   public ItemDualOptWeapon(float damage, int durability) {
      this.setMaxStackSize(1);
      this.setMaxDurability(durability);
      this.setHasSubtypes(true);
      this.setFull3D();
      this.attackDamage = damage;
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

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, Player player) {
      return player.capabilities.isCreativeMode;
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

   public int getItemEnchantability() {
      return 10;
   }

   public boolean hitEntity(ItemStack stack, LivingEntity entity1, LivingEntity entity2) {
      stack.damageItem(1, entity2);
      return true;
   }

   public boolean onBlockDestroyed(ItemStack stack, Level world, Block block, int x, int y, int z, LivingEntity entity) {
      if (block.getBlockHardness(world, x, y, z) != 0.0) {
         stack.damageItem(2, entity);
      }

      return true;
   }

   public Multimap getItemAttributeModifiers() {
      Multimap multimap = HashMultimap.create();
      multimap.put(Attributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(itemModifierUUID, "Weapon modifier", this.attackDamage, 0));
      return multimap;
   }
}
