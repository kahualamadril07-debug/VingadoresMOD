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
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import mods.battlegear2.api.IOffhandWield;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

@Interface(modid = "battlegear2", iface = "mods.battlegear2.api.IOffhandWield")
public class ItemCompoundBow extends ItemBow implements IPunchWeapon, IScrollAction, IBattlegearSheathed, IOffhandWield {
   @SideOnly(Side.CLIENT)
   private IIcon iconBroken;

   public ItemCompoundBow() {
      this.func_77664_n();
      this.func_77625_d(1);
      this.func_77656_e(1500);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean hasScrollAction(EntityPlayer player, ItemStack stack) {
      Hero hero;
      return (
            player.func_70093_af()
               || (hero = HeroTracker.get(player)) != null && hero.hasEnabledModifier(player, Modifier.ARCHERY) && hero.isKeyPressed(player, "QUIVER_CYCLE")
         )
         && QuiverHelper.getEquippedQuiver(player) != null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void onScroll(EntityPlayer player, ItemStack stack, int scroll) {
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

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, EntityPlayer player) {
      return player.field_71075_bZ.field_75098_d;
   }

   @Override
   public boolean renderSheathed(boolean back) {
      return false;
   }

   public boolean isOffhandWieldable(ItemStack stack, EntityPlayer player) {
      return false;
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      if (isBroken(stack)) {
         list.add(EnumChatFormatting.ITALIC + StatCollector.func_74838_a("tooltip.bow.broken"));
      }
   }

   public void func_77615_a(ItemStack stack, World world, EntityPlayer player, int charge) {
      ItemStack arrow = QuiverHelper.getArrowToFire(player);
      if (arrow != null) {
         int duration = this.func_77626_a(stack) - charge;
         float f = duration / ArmorAttribute.BOW_DRAWBACK.get(player, 30.0F);
         f = Math.min((f * f + f * 2.0F) / 3.0F, 1.0F);
         if (f >= 0.1) {
            world.func_72956_a(player, "random.bow", 1.0F, 1.0F / (field_77697_d.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
            if (f > 0.5F) {
               world.func_72956_a(player, SHSounds.ITEM_BOW_SHOOT.toString(), f, 1.0F / (field_77697_d.nextFloat() * 0.4F + 1.2F) + f * 0.5F);
            }

            EntityTrickArrow entity;
            if ((entity = ItemTrickArrow.getType(arrow).shoot(world, player, null, stack, arrow, f)) != null) {
               stack.func_77972_a(1, player);
               if (!player.field_71075_bZ.field_75098_d) {
                  ItemStack quiverStack = QuiverHelper.getEquippedQuiver(player);
                  if (quiverStack != null) {
                     int i = EnchantmentHelper.func_77506_a(SHEnchantments.infinity.field_77352_x, quiverStack);
                     if (i > 0 && field_77697_d.nextFloat() < 0.1F * i) {
                        entity.field_70251_a = 2;
                        return;
                     }
                  }

                  QuiverHelper.getQuiverInventory(player).consumeArrowItemStack();
               }
            }
         }
      }
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      ItemStack arrow = QuiverHelper.getArrowToFire(player);
      if (arrow != null && !isBroken(stack)) {
         player.func_71008_a(stack, this.func_77626_a(stack));
      }

      return stack;
   }

   public int func_77619_b() {
      return 10;
   }

   public boolean func_82789_a(ItemStack stack1, ItemStack stack2) {
      return stack2.func_77973_b() == Items.field_151042_j || super.func_82789_a(stack1, stack2);
   }

   public boolean func_77644_a(ItemStack stack, EntityLivingBase entity1, EntityLivingBase entity2) {
      stack.func_77972_a(1, entity2);
      return true;
   }

   public boolean func_150894_a(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase entity) {
      if (block.func_149712_f(world, x, y, z) != 0.0F) {
         stack.func_77972_a(2, entity);
      }

      return true;
   }

   public Multimap getAttributeModifiers(ItemStack stack) {
      Multimap multimap = super.getAttributeModifiers(stack);
      multimap.put(SharedMonsterAttributes.field_111264_e.func_111108_a(), new AttributeModifier(field_111210_e, "Weapon modifier", 4.0, 0));
      return multimap;
   }

   public IIcon func_77650_f(ItemStack stack) {
      return isBroken(stack) ? this.iconBroken : this.field_77791_bV;
   }

   public void func_94581_a(IIconRegister iconRegister) {
      this.field_77791_bV = iconRegister.func_94245_a(this.func_111208_A());
      this.iconBroken = iconRegister.func_94245_a(this.func_111208_A() + "_broken");
   }

   public static ItemStack setBroken(ItemStack stack, boolean broken) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74757_a("Broken", broken);
      return stack;
   }

   public static boolean isBroken(ItemStack stack) {
      return stack.func_77942_o() && stack.func_77978_p().func_74767_n("Broken");
   }
}
