package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.common.game.EliminationMap;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageSyncEliminations (fisktag 1.7.10): sincroniza o mapa de eliminações da partida. */
public class MessageSyncEliminations extends AbstractMessage<MessageSyncEliminations> {
   private EliminationMap eliminations;

   public MessageSyncEliminations() {
   }

   public MessageSyncEliminations(EliminationMap eliminations) {
      this.eliminations = eliminations;
   }

   public void fromBytes(ByteBuf buf) {
      this.eliminations = new EliminationMap(buf);
   }

   public void toBytes(ByteBuf buf) {
      this.eliminations.toBytes(buf);
   }

   @Override
   public void receive() {
      FiskTagSession.get(this.getWorld()).map(FiskTagSession::getMatch).ifPresent(t -> t.getEliminations().copyFrom(this.eliminations));
   }
}
