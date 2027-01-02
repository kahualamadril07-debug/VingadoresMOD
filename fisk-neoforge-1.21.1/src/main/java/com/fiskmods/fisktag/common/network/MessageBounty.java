package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageBounty (fisktag 1.7.10): alvo de recompensa (GamemodeBountyHunt) do jogador. */
public class MessageBounty extends AbstractMessage<MessageBounty> {
   private int id;
   private String bountyName;

   public MessageBounty() {
   }

   public MessageBounty(Player player, String bountyName) {
      this.id = player.getId();
      this.bountyName = bountyName;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.bountyName = this.readKey(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      this.writeKey(buf, this.bountyName);
   }

   private String readKey(ByteBuf buf) {
      String s = SaveHelper.readUTF8String(buf);
      return s.isEmpty() ? null : s;
   }

   private void writeKey(ByteBuf buf, String key) {
      SaveHelper.writeUTF8String(buf, key != null ? key : "");
   }

   @Override
   public void receive() {
      Player player = this.getSender(this.id);
      if (player != null) {
         FTPlayerData.getData(player).setBountyTarget(this.bountyName);
      }
   }
}
