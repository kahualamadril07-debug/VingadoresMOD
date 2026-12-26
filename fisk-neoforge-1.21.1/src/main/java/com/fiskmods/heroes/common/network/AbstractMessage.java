package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port de AbstractMessage (1.7.10): base das mensagens de rede do mod.
 *
 * <p>NOTA (Fase 7): o transporte real (canal FML) entra na fase de rede;
 * ate la as mensagens trafegam apenas em memoria e o remetente server-side
 * vem do campo sender, preenchido pelo transporte quando for ligado.
 */
public abstract class AbstractMessage<T extends AbstractMessage<T>> {
   public Player sender;

   public void fromBytes(ByteBuf buf) {
   }

   public void toBytes(ByteBuf buf) {
   }

   public abstract void receive();

   @OnlyIn(Dist.CLIENT)
   protected Player getPlayer() {
      return net.minecraft.client.Minecraft.getInstance().player;
   }
}
