package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.enchantment.SHEnchantments;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.item.IBattlegearSheathed;
import com.fiskmods.heroes.common.item.IScrollAction;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.fiskmods.heroes.common.quiver.QuiverHelper;
import com.google.common.collect.Multimap;
import net.minecraftforge.fml.common.Optional.Interface;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemBow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.locale.Language;
import net.minecraft.world.level.level.Level;

@Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield")
public class ItemCompoundBow extends ItemBow implements IPunchWeapon, IScrollAction, IBattlegearSheathed, IOffhandWield {
   @SideOnly(Side.CLIENT)
   private IIcon iconBroken;

   public ItemCompoundBow() {
      this.setFull3D();
      this.setMaxStackSize(1);
      this.setMaxDurability(1500);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean hasScrollAction(Player player, ItemStack stack) {
      Hero hero;
      return (
            player.isSneaking()
               || (hero = HeroTracker.get(player)) != null && hero.hasEnabledModifier(player, Modifier.ARCHERY) && hero.isKeyPressed(player, "QUIVER_CYCLE")
         )
         && QuiverHelper.getEquippedQuiver(player) != null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void onScroll(Player player, ItemStack stack, int scroll) {
      byte b = Vars.SELECTED_ARROW.get(player);
      b = (byte)(b - scroll);

      while (b < 0) {
         b = (byte)(b + 5);
      }

      while (b >= 5) {
         b = (byte)(b - 5);
      }

      Vars.SELECTED_ARROW.set(player, b).sync();
   }

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, Player player) {
      return player.capabilities.isCreativeMode;
   }

   @Override
   public boolean renderSheathed(boolean back) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, Player player) {
      return false;
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      if (isBroken(stack)) {
         list.add(EnumChatFormatting.ITALIC + Language.translateToLocal("tooltip.bow.broken"));
      }
   }

   public void onPlayerStoppedUsing(ItemStack stack, Level world, Player player, int charge) {
      ItemStack arrow = QuiverHelper.getArrowToFire(player);
      if (arrow != null) {
         int duration = this.getMaxItemUseDuration(stack) - charge;
         float f = duration / ArmorAttribute.BOW_DRAWBACK.get(player, 30.0F);
         f = Math.min((f * f + f * 2.0F) / 3.0F, 1.0F);
         if (f >= 0.1) {
            world.playSoundAtEntity(player, "random.bow", 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
            if (f > 0.5F) {
               world.playSoundAtEntity(player, SHSounds.ITEM_BOW_SHOOT.toString(), f, 1.0F / (itemRand.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
            }

            EntityTrickArrow entity;
            if ((entity = ItemTrickArrow.getType(arrow).shoot(world, player, null, stack, arrow, f)) != null) {
               stack.damageItem(1, player);
               if (!player.capabilities.isCreativeMode) {
                  ItemStack quiverStack = QuiverHelper.getEquippedQuiver(player);
                  if (quiverStack != null) {
                     int i = EnchantmentHelper.getEnchantmentLevel(SHEnchantments.infinity.effectId, quiverStack);
                     if (i > 0 && itemRand.nextFloat() < 0.1F * i) {
                        entity.canBePickedUp = 2;
                        return;
                     }
                  }

                  QuiverHelper.getQuiverInventory(player).consumeArrowItemStack();
               }
            }
         }
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      ItemStack arrow = QuiverHelper.getArrowToFire(player);
      if (arrow != null && !isBroken(stack)) {
         player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
      }

      return stack;
   }

   public int getItemEnchantability() {
      return 10;
   }

   public boolean getIsRepairable(ItemStack stack1, ItemStack stack2) {
      return stack2.getItem() == Items.iron_ingot || super.getIsRepairable(stack1, stack2);
   }

   public boolean hitEntity(ItemStack stack, LivingEntity entity1, LivingEntity entity2) {
      stack.damageItem(1, entity2);
      return true;
   }

   public boolean onBlockDestroyed(ItemStack stack, Level world, Block block, int x, int y, int z, LivingEntity entity) {
      if (block.getBlockHardness(world, x, y, z) != 0.0F) {
         stack.damageItem(2, entity);
      }

      return true;
   }

   public Multimap getAttributeModifiers(ItemStack stack) {
      Multimap multimap = super.getAttributeModifiers(stack);
      multimap.put(Attributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(itemModifierUUID, "Weapon modifier", 4.0, 0));
      return multimap;
   }

   public IIcon getIconIndex(ItemStack stack) {
      return isBroken(stack) ? this.iconBroken : this.itemIcon;
   }

   public void registerIcons(IIconRegister iconRegister) {
      this.itemIcon = iconRegister.registerIcon(this.getIconString());
      this.iconBroken = iconRegister.registerIcon(this.getIconString() + "_broken");
   }

   public static ItemStack setBroken(ItemStack stack, boolean broken) {
      if (!stack.hasTagCompound()) {
         stack.setTagCompound(new CompoundTag());
      }

      stack.getTagCompound().setBoolean("Broken", broken);
      return stack;
   }

   public static boolean isBroken(ItemStack stack) {
      return stack.hasTagCompound() && stack.getTagCompound().getBoolean("Broken");
   }
}
