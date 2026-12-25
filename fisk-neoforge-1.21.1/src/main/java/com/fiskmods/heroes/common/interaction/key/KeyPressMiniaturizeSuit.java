package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.item.ItemFlashRing;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de KeyPressMiniaturizeSuit (1.7.10): mini traje (anel flash). */
public class KeyPressMiniaturizeSuit extends KeyPressBase {
   public static final String KEY = "MINIATURIZE_SUIT";

   public KeyPressMiniaturizeSuit() {
      this.setPredicate((e, h) -> h != null && h.getKeyBinding("MINIATURIZE_SUIT") > 0);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return player.getMainHandItem().isEmpty();
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "MINIATURIZE_SUIT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         ItemStack stack = new ItemStack(ModItems.miniSuit);
         ItemFlashRing.setContainedArmor(
            stack, sender.getItemBySlot(EquipmentSlot.HEAD), sender.getItemBySlot(EquipmentSlot.CHEST),
            sender.getItemBySlot(EquipmentSlot.LEGS), sender.getItemBySlot(EquipmentSlot.FEET)
         );

         Inventory inventory = sender.getInventory();
         for (int i = 0; i < inventory.items.size(); i++) {
            inventory.items.set(i, ItemStack.EMPTY);
         }

         inventory.items.set(0, stack);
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
