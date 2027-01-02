package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageSyncMatchInfo (fisktag 1.7.10): tempo e placares da partida. */
public class MessageSyncMatchInfo extends AbstractMessage<MessageSyncMatchInfo> {
   private int time;
   private int redScore;
   private int blueScore;

   public MessageSyncMatchInfo() {
   }

   public MessageSyncMatchInfo(int time, int redScore, int blueScore) {
      this.time = time;
      this.redScore = redScore;
      this.blueScore = blueScore;
   }

   public void fromBytes(ByteBuf buf) {
      this.time = buf.readInt();
      this.redScore = buf.readInt();
      this.blueScore = buf.readInt();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.time);
      buf.writeInt(this.redScore);
      buf.writeInt(this.blueScore);
   }

   @Override
   public void receive() {
      FiskTagSession.get(this.getWorld()).map(FiskTagSession::getMatch).ifPresent(t -> t.updateInfo(this.time, this.redScore, this.blueScore));
   }
}
