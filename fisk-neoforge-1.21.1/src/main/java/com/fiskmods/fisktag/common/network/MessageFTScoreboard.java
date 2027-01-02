package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.FTScoreboard;
import com.fiskmods.fisktag.client.gui.HudElementScoreboard;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageFTScoreboard (fisktag 1.7.10): Sync (placar completo) e View (olhando o placar).
 *  NOTA (1.21.1): o HudElementScoreboard do cliente ainda nao existe no port (HUD fisktag é lote
 *  próprio) — o Sync apenas desserializa; o View é religado fiel. */
public class MessageFTScoreboard {
   public MessageFTScoreboard() {
   }

   public static class Sync extends AbstractMessage<MessageFTScoreboard.Sync> {
      private FTScoreboard scoreboard;

      public Sync() {
      }

      public Sync(FTScoreboard scoreboard) {
         this.scoreboard = scoreboard;
      }

      public void fromBytes(ByteBuf buf) {
         this.scoreboard = new FTScoreboard(buf);
      }

      public void toBytes(ByteBuf buf) {
         this.scoreboard.toBytes(buf);
      }

      @Override
      public void receive() {
         HudElementScoreboard.setScoreboard(this.scoreboard);
      }
   }

   public static class View extends AbstractMessage<MessageFTScoreboard.View> {
      private boolean viewing;

      public View() {
      }

      public View(boolean viewing) {
         this.viewing = viewing;
      }

      public void fromBytes(ByteBuf buf) {
         this.viewing = buf.readBoolean();
      }

      public void toBytes(ByteBuf buf) {
         buf.writeBoolean(this.viewing);
      }

      @Override
      public void receive() {
         // fiel: original usa getPlayer(); neste port o remetente do payload é o jogador (servidor)
         FTPlayerData.getData(this.sender).setViewingScoreboard(this.viewing);
      }
   }
}
