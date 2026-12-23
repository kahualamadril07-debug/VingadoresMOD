package com.fiskmods.heroes.common.item;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.fiskmods.heroes.common.compat.IIconRegister;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.client.resources.language.I18n;

public class ItemGameboiiCartridge extends Item {
   private static final String TAG_GAME = "Game";
   @SideOnly(Side.CLIENT)
   private Map<String, IIcon> icons;

   public ItemGameboiiCartridge() {
      this.setHasSubtypes(true);
   }

   public EnumRarity getRarity(ItemStack stack) {
      return EnumRarity.uncommon;
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, Player player, List list, boolean advanced) {
      list.add(Language.translateToLocalFormatted("gameboii.cartridge." + get(stack).id, new Object[0]));
   }

   @SideOnly(Side.CLIENT)
   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      Cartridge.values().forEach(t -> list.add(create(t)));
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconIndex(ItemStack stack) {
      return this.icons.get(get(stack).id);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(ItemStack stack, int pass) {
      return this.getIconIndex(stack);
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icons = new HashMap<>();

      for (Cartridge cartridge : Cartridge.values()) {
         this.icons.put(cartridge.id, iconRegister.registerIcon(this.getIconString() + "_" + cartridge.id));
      }
   }

   public static Cartridge get(ItemStack stack) {
      return stack != null
         ? (
            stack.hasTagCompound() && stack.getTagCompound().contains("Game", 8)
               ? Cartridge.get(stack.getTagCompound().getString("Game"))
               : BatfishCartridge.INSTANCE
         )
         : null;
   }

   public static ItemStack create(Cartridge cartridge) {
      ItemStack stack = new ItemStack(ModItems.gameboiiCartridge);
      stack.setTagCompound(new CompoundTag());
      stack.getTagCompound().putString("Game", cartridge.id);
      return stack;
   }
}
