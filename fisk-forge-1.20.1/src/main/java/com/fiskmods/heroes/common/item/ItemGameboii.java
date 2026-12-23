package com.fiskmods.heroes.common.item;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.heroes.common.gameboii.GameboiiColor;
import com.fiskmods.heroes.common.network.MessageGameboii;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import java.util.List;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.ChatStyle;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.level.Level;

public class ItemGameboii extends ItemUntextured {
   private static final String TAG_CARTRIDGE = "Cartridge";

   public ItemGameboii() {
      this.setMaxStackSize(1);
      this.setHasSubtypes(true);
   }

   public void addInformation(ItemStack stack, Player player, List list, boolean advanced) {
      Cartridge cartridge = get(stack);
      if (cartridge != null) {
         list.add(Language.translateToLocalFormatted("gameboii.cartridge." + cartridge.id, new Object[0]));
      }
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      if (!world.isClientSide) {
         Cartridge cartridge = get(stack);
         if (cartridge != null) {
            SHNetworkManager.wrapper.sendTo(new MessageGameboii.Open(cartridge), (ServerPlayer)player);
         } else {
            player.sendSystemMessage(
               new ChatComponentTranslation("message.gameboii.noCartridge", new Object[0]).setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
            );
         }
      }

      return stack;
   }

   public void getSubItems(Item item, CreativeModeTab tab, List list) {
      for (GameboiiColor color : GameboiiColor.values()) {
         list.add(new ItemStack(item, 1, color.ordinal()));
      }
   }

   public ItemStack getContainerItem(ItemStack stack) {
      Cartridge cartridge = get(stack);
      return cartridge != null ? ItemGameboiiCartridge.create(cartridge) : null;
   }

   public boolean hasContainerItem(ItemStack stack) {
      return get(stack) != null;
   }

   public static Cartridge get(ItemStack stack) {
      if (stack.hasTagCompound()) {
         if (stack.getTagCompound().contains("Cartridge", 8)) {
            return Cartridge.get(stack.getTagCompound().getString("Cartridge"));
         }

         if (stack.getTagCompound().contains("Cartridge", 99)) {
            stack.getTagCompound().removeTag("Cartridge");
            stack.getTagCompound().putString("Cartridge", BatfishCartridge.INSTANCE.id);
            return BatfishCartridge.INSTANCE;
         }
      }

      return null;
   }

   public static ItemStack set(ItemStack stack, Cartridge cartridge) {
      if (!stack.hasTagCompound()) {
         if (cartridge == null) {
            return stack;
         }

         stack.setTagCompound(new CompoundTag());
      }

      if (cartridge != null) {
         stack.getTagCompound().putString("Cartridge", cartridge.id);
      } else {
         stack.getTagCompound().removeTag("Cartridge");
      }

      return stack;
   }
}
