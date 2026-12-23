package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.item.ItemFlashRing;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public class KeyPressMiniaturizeSuit extends KeyPressBase {
   public static final String KEY = "MINIATURIZE_SUIT";

   public KeyPressMiniaturizeSuit() {
      this.setPredicate((e, h) -> h != null && h.getKeyBinding("MINIATURIZE_SUIT") > 0);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getHeldItem() == null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "MINIATURIZE_SUIT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         ItemStack stack = new ItemStack(ModItems.miniSuit);
         stack.setTagCompound(new CompoundTag());
         ItemFlashRing.setContainedArmor(stack, sender.getEquipmentInSlot(4), sender.getEquipmentInSlot(3), sender.getEquipmentInSlot(2), sender.getEquipmentInSlot(1));

         for (int i = 0; i < sender.inventory.armorInventory.length; i++) {
            sender.setCurrentItemOrArmor(i + 1, null);
         }

         sender.setCurrentItemOrArmor(0, stack);
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
