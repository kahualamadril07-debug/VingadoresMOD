package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemFood;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.locale.Language;
import net.minecraft.world.level.level.Level;

public class ItemTrickArrow extends ItemFood implements IItemListEntry {
   public static final String NO_ENTITY = "NoEntity";

   public ItemTrickArrow() {
      super(0, 0.0F, false);
      this.setHasSubtypes(true);
   }

   public static ArrowType getType(ItemStack stack) {
      return ArrowType.getArrowById(stack.getMetadata());
   }

   public static ItemStack getItem(ItemStack stack) {
      if (stack.hasTagCompound()) {
         if (stack.getTagCompound().hasKey("FireworksItem")) {
            stack.getTagCompound().setTag("AttachedItem", stack.getTagCompound().getCompoundTag("FireworksItem"));
            stack.getTagCompound().removeTag("FireworksItem");
         }

         if (stack.getTagCompound().hasKey("AttachedItem")) {
            return ItemStack.loadItemStackFromNBT(stack.getTagCompound().getCompoundTag("AttachedItem"));
         }
      }

      return null;
   }

   public static void setItem(ItemStack stack, ItemStack stack1) {
      if (stack1 == null) {
         if (stack.hasTagCompound() && stack.getTagCompound().hasKey("AttachedItem")) {
            stack.getTagCompound().removeTag("AttachedItem");
         }
      } else {
         if (!stack.hasTagCompound()) {
            stack.setTagCompound(new CompoundTag());
         }

         CompoundTag nbttagcompound = new CompoundTag();
         stack1.writeToNBT(nbttagcompound);
         stack.getTagCompound().setTag("AttachedItem", nbttagcompound);
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (getType(stack).isEdible(stack, player)) {
         player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
      }

      return stack;
   }

   public ItemStack onItemUseFinish(ItemStack stack, Level world, Player player) {
      ArrowType type = getType(stack);
      if (this.getItemUseAction(stack) == EnumAction.eat) {
         player.getFoodStats().addStats(this, stack);
         world.playSoundAtEntity(player, "random.burp", 0.5F, world.rand.nextFloat() * 0.1F + 0.9F);
         this.onFoodEaten(stack, world, player);
      }

      ItemStack[] result = type.onEaten(stack, world, player);
      if (!player.capabilities.isCreativeMode) {
         if (result.length > 0) {
            for (int i = 1; i < result.length; i++) {
               player.inventory.addItemStackToInventory(result[i]);
            }

            if (--stack.stackSize <= 0) {
               return result[0];
            }

            player.inventory.addItemStackToInventory(result[0]);
         } else {
            stack.stackSize--;
         }
      }

      return stack;
   }

   public int getHealAmount(ItemStack stack) {
      return getType(stack).getHealAmount(stack);
   }

   public float getSaturationModifier(ItemStack stack) {
      return getType(stack).getSaturationModifier(stack);
   }

   public EnumAction getItemUseAction(ItemStack stack) {
      return getType(stack).getItemUseAction(stack);
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return getType(stack).getMaxItemUseDuration(stack);
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      getType(stack).addInformation(stack, player, list, flag);
      if (flag && stack.hasTagCompound() && stack.getTagCompound().getBoolean("NoEntity")) {
         list.add(EnumChatFormatting.DARK_GRAY.toString() + EnumChatFormatting.ITALIC + Language.translateToLocal("tooltip.trickArrow.noEntity"));
      }
   }

   public String getUnlocalizedName(ItemStack stack) {
      return "item.arrow_" + getType(stack).getRegistryName().getResourcePath();
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      for (ArrowType type : ArrowType.REGISTRY) {
         type.getSubItems(item, tab, list);
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean hasEffect(ItemStack stack, int pass) {
      return getType(stack).hasEffect(stack, pass);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamageForRenderPass(int damage, int pass) {
      return ArrowType.getArrowById(damage).getItemIcon(damage, pass);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int damage) {
      return ArrowType.getArrowById(damage).getItemIcon(damage, 0);
   }

   public int getRenderPasses(int metadata) {
      return ArrowType.getArrowById(metadata).getRenderPasses(metadata);
   }

   public boolean requiresMultipleRenderPasses() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      return getType(stack).getColor(stack, pass);
   }

   public void registerIcons(IIconRegister iconRegister) {
      for (ArrowType type : ArrowType.REGISTRY) {
         type.registerIcons(iconRegister);
      }
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      for (ArrowType type : ArrowType.REGISTRY) {
         type.getListItems(item, tab, list);
      }
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return getType(stack).getPageLink(stack);
   }
}
