package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageUpdateWornSuit (1.7.10): suit vestida de um jogador (servidor -> todos). */
public class MessageUpdateWornSuit extends AbstractMessage<MessageUpdateWornSuit> {
   private int id;
   private HeroIteration wornSuit;

   public MessageUpdateWornSuit() {
   }

   public MessageUpdateWornSuit(Player player, HeroIteration iter) {
      this.id = player.getId();
      this.wornSuit = iter;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      if (buf.readBoolean()) {
         this.wornSuit = HeroIteration.get(SaveHelper.readUTF8String(buf));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeBoolean(this.wornSuit != null);
      if (this.wornSuit != null) {
         SaveHelper.writeUTF8String(buf, this.wornSuit.getName());
      }
   }

   @Override
   public void receive() {
      Player player = this.getPlayer(this.id);
      if (player != null) {
         SHPlayerData.getData(player).wornSuit = this.wornSuit;
      }
   }
}
