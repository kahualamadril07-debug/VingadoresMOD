package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class MessageBounty extends AbstractMessage<MessageBounty> {
   private int id;
   private String bountyName;

   public MessageBounty() {
   }

   public MessageBounty(EntityPlayer player, String bountyName) {
      this.id = player.func_145782_y();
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
      String s = ByteBufUtils.readUTF8String(buf);
      return s.isEmpty() ? null : s;
   }

   private void writeKey(ByteBuf buf, String key) {
      ByteBufUtils.writeUTF8String(buf, key != null ? key : "");
   }

   @Override
   public void receive() {
      EntityPlayer player = this.getPlayer(this.id);
      if (player != null) {
         FTPlayerData.getData(player).setBountyTarget(this.bountyName);
      }
   }
}
