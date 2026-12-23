package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.item.ItemFlashRing;
import com.fiskmods.heroes.common.item.ModItems;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class KeyPressMiniaturizeSuit extends KeyPressBase {
   public static final String KEY = "MINIATURIZE_SUIT";

   public KeyPressMiniaturizeSuit() {
      this.setPredicate((e, h) -> h != null && h.getKeyBinding("MINIATURIZE_SUIT") > 0);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return player.func_70694_bm() == null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "MINIATURIZE_SUIT");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         ItemStack stack = new ItemStack(ModItems.miniSuit);
         stack.func_77982_d(new NBTTagCompound());
         ItemFlashRing.setContainedArmor(stack, sender.func_71124_b(4), sender.func_71124_b(3), sender.func_71124_b(2), sender.func_71124_b(1));

         for (int i = 0; i < sender.field_71071_by.field_70460_b.length; i++) {
            sender.func_70062_b(i + 1, null);
         }

         sender.func_70062_b(0, stack);
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
