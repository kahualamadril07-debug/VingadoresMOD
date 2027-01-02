package com.fiskmods.fisktag.common.network;

import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageShuffleAlert (fisktag 1.7.10): alerta de embaralhamento (GamemodeShuffle).
 *  NOTA (1.21.1): o HudElementAlerts do cliente ainda nao existe no port (HUD fisktag é lote
 *  próprio) — o receive é no-op como o wire vazio do original. */
public class MessageShuffleAlert extends AbstractMessage<MessageShuffleAlert> {
   public MessageShuffleAlert() {
   }

   public void fromBytes(ByteBuf buf) {
   }

   public void toBytes(ByteBuf buf) {
   }

   @Override
   public void receive() {
      // NOTA (1.21.1): HudElementAlerts.addAlert adiado com o HUD fisktag (lote próprio)
   }
}
