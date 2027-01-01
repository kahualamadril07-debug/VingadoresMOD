package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de MessageUpdateArmor (1.7.10): armor[4] de um jogador (servidor -> cliente).
 *  byte-prefix (1.20.5+) substitui o ByteBufUtils.writeItemStack 1.7. */
public class MessageUpdateArmor extends AbstractMessage<MessageUpdateArmor> {
   private int id;
   private ItemStack[] armor = new ItemStack[4];

   public MessageUpdateArmor() {
   }

   public MessageUpdateArmor(Player player) {
      this.id = player.getId();
      this.armor = new ItemStack[] {
         player.getInventory().getArmor(0),
         player.getInventory().getArmor(1),
         player.getInventory().getArmor(2),
         player.getInventory().getArmor(3)
      };
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      for (int i = 0; i < this.armor.length; i++) {
         this.armor[i] = SaveHelper.readItemStack(buf);
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      for (ItemStack stack : this.armor) {
         SaveHelper.writeItemStack(buf, stack == null ? ItemStack.EMPTY : stack);
      }
   }

   @Override
   public void receive() {
      Player player = this.getPlayer(this.id);
      if (player != null) {
         for (int i = 0; i < 4; i++) {
            ItemStack stack = this.armor[i];
            player.getInventory().setItem(i + 36, stack == null ? ItemStack.EMPTY : stack);
         }
      }
   }
}
