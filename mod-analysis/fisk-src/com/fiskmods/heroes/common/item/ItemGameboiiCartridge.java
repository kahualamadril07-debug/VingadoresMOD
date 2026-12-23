package com.fiskmods.heroes.common.item;

import com.fiskmods.gameboii.Cartridge;
import com.fiskmods.gameboii.games.batfish.BatfishCartridge;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;

public class ItemGameboiiCartridge extends Item {
   private static final String TAG_GAME = "Game";
   @SideOnly(Side.CLIENT)
   private Map<String, IIcon> icons;

   public ItemGameboiiCartridge() {
      this.func_77627_a(true);
   }

   public EnumRarity func_77613_e(ItemStack stack) {
      return EnumRarity.uncommon;
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
      list.add(StatCollector.func_74837_a("gameboii.cartridge." + get(stack).id, new Object[0]));
   }

   @SideOnly(Side.CLIENT)
   public void func_150895_a(Item item, CreativeTabs tab, List list) {
      Cartridge.values().forEach(t -> list.add(create(t)));
   }

   @SideOnly(Side.CLIENT)
   public IIcon func_77650_f(ItemStack stack) {
      return this.icons.get(get(stack).id);
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon(ItemStack stack, int pass) {
      return this.func_77650_f(stack);
   }

   @SideOnly(Side.CLIENT)
   public void func_94581_a(IIconRegister iconRegister) {
      this.icons = new HashMap<>();

      for (Cartridge cartridge : Cartridge.values()) {
         this.icons.put(cartridge.id, iconRegister.func_94245_a(this.func_111208_A() + "_" + cartridge.id));
      }
   }

   public static Cartridge get(ItemStack stack) {
      return stack != null
         ? (
            stack.func_77942_o() && stack.func_77978_p().func_150297_b("Game", 8)
               ? Cartridge.get(stack.func_77978_p().func_74779_i("Game"))
               : BatfishCartridge.INSTANCE
         )
         : null;
   }

   public static ItemStack create(Cartridge cartridge) {
      ItemStack stack = new ItemStack(ModItems.gameboiiCartridge);
      stack.func_77982_d(new NBTTagCompound());
      stack.func_77978_p().func_74778_a("Game", cartridge.id);
      return stack;
   }
}
