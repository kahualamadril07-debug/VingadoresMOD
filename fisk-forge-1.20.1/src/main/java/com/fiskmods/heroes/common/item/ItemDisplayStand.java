package com.fiskmods.heroes.common.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.book.widget.IItemListEntry;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.Mth;
import net.minecraft.client.resources.language.I18n;

public class ItemDisplayStand extends BlockItem implements IItemListEntry {
   public static final int UNDYED = 16;

   public ItemDisplayStand(Block block) {
      super(block);
      this.setHasSubtypes(true);
   }

   public String getUnlocalizedName(ItemStack stack) {
      String s = super.getUnlocalizedName();
      int meta = stack.getMetadata();
      if (this.blockInstance == ModBlocks.woodDisplayStand) {
         return s + "." + RotatedPillarBlock.field_150096_a[Mth.clamp_int(meta, 0, RotatedPillarBlock.field_150096_a.length - 1)];
      } else if (meta != 16 && this.blockInstance != ModBlocks.glassDisplayStand) {
         int i = ItemDye.dyeColorNames.length - 1;
         return s + "." + ItemDye.dyeColorNames[Mth.clamp_int(i - meta, 0, i)];
      } else {
         return s;
      }
   }

   public String getItemStackDisplayName(ItemStack stack) {
      if (stack.hasTagCompound()) {
         if (stack.getTagCompound().hasKey("Username", 10)) {
            return Language.translateToLocalFormatted(
               super.getUnlocalizedName() + ".player.name", new Object[]{NBTUtil.readGameProfileFromNBT(stack.getTagCompound().getCompoundTag("Username")).getName()}
            );
         }

         if (stack.getTagCompound().hasKey("Username", 8)) {
            return Language.translateToLocalFormatted(super.getUnlocalizedName() + ".player.name", new Object[]{stack.getTagCompound().getString("Username")});
         }
      }

      return super.getItemStackDisplayName(stack);
   }

   public int getMetadata(int metadata) {
      return metadata;
   }

   @Override
   public void getListItems(Item item, CreativeModeTab tab, List list) {
      list.add(new ItemStack(item));
   }

   @Override
   public String getPageLink(ItemStack stack) {
      return super.getUnlocalizedName();
   }

   public void registerIcons(IIconRegister iconRegister) {
   }
}
