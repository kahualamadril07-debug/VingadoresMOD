package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class MessageUpdateWornSuit extends AbstractMessage<MessageUpdateWornSuit> {
   private int id;
   private HeroIteration wornSuit;

   public MessageUpdateWornSuit() {
   }

   public MessageUpdateWornSuit(EntityPlayer player, HeroIteration iter) {
      this.id = player.func_145782_y();
      this.wornSuit = iter;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      if (buf.readBoolean()) {
         this.wornSuit = HeroIteration.get(ByteBufUtils.readUTF8String(buf));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeBoolean(this.wornSuit != null);
      if (this.wornSuit != null) {
         ByteBufUtils.writeUTF8String(buf, this.wornSuit.getName());
      }
   }

   @Override
   public void receive() {
      EntityPlayer player = this.getPlayer(this.id);
      if (player != null) {
         SHPlayerData.getData(player).wornSuit = this.wornSuit;
      }
   }
}
