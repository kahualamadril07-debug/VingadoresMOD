package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.client.gui.HudElementScoreEvent;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;

/**
 * Port fiel de MessageScoreEvent (fisktag 1.7.10): evento de pontuação do jogador.
 * NOTA (1.21.1): o alerta visual (HudElementScoreEvent) fica adiado com o HUD do fisktag;
 * o wire format já está fiel.
 */
public class MessageScoreEvent extends AbstractMessage<MessageScoreEvent> {
   private ScoreEvent scoreEvent;

   public MessageScoreEvent() {
   }

   public MessageScoreEvent(ScoreEvent scoreEvent) {
      this.scoreEvent = scoreEvent;
   }

   public void fromBytes(ByteBuf buf) {
      this.scoreEvent = ScoreEvent.values()[buf.readByte() & 0xFF];
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.scoreEvent.ordinal() & 0xFF);
   }

   @Override
   public void receive() {
      HudElementScoreEvent.addAlert(this.scoreEvent);
   }
}
