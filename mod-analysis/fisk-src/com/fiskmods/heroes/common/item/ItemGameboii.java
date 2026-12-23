package com.fiskmods.heroes.common.item;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import com.fiskmods.heroes.common.gameboii.GameboiiColor;
import com.fiskmods.heroes.common.network.MessageGameboii;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import java.util.List;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemGameboii extends ItemUntextured {
   private static final String TAG_CARTRIDGE = "Cartridge";

   public ItemGameboii() {
      this.func_77625_d(1);
      this.func_77627_a(true);
   }

   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
      Cartridge cartridge = get(stack);
      if (cartridge != null) {
         list.add(StatCollector.func_74837_a("gameboii.cartridge." + cartridge.id, new Object[0]));
      }
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      if (!world.field_72995_K) {
         Cartridge cartridge = get(stack);
         if (cartridge != null) {
            SHNetworkManager.wrapper.sendTo(new MessageGameboii.Open(cartridge), (EntityPlayerMP)player);
         } else {
            player.func_145747_a(
               new ChatComponentTranslation("message.gameboii.noCartridge", new Object[0]).func_150255_a(new ChatStyle().func_150238_a(EnumChatFormatting.RED))
            );
         }
      }

      return stack;
   }

   public void func_150895_a(Item item, CreativeTabs tab, List list) {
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
      if (stack.func_77942_o()) {
         if (stack.func_77978_p().func_150297_b("Cartridge", 8)) {
            return Cartridge.get(stack.func_77978_p().func_74779_i("Cartridge"));
         }

         if (stack.func_77978_p().func_150297_b("Cartridge", 99)) {
            stack.func_77978_p().func_82580_o("Cartridge");
            stack.func_77978_p().func_74778_a("Cartridge", BatfishCartridge.INSTANCE.id);
            return BatfishCartridge.INSTANCE;
         }
      }

      return null;
   }

   public static ItemStack set(ItemStack stack, Cartridge cartridge) {
      if (!stack.func_77942_o()) {
         if (cartridge == null) {
            return stack;
         }

         stack.func_77982_d(new NBTTagCompound());
      }

      if (cartridge != null) {
         stack.func_77978_p().func_74778_a("Cartridge", cartridge.id);
      } else {
         stack.func_77978_p().func_82580_o("Cartridge");
      }

      return stack;
   }
}
