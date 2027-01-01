package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Port de AbstractMessage (1.7.10): base das mensagens de rede do mod.
 *
 * <p>O transporte (Fase 7, lote rede 1) e a ponte generica do SHNetworkManager
 * (payload unico com discriminador na ordem 1.7); o campo sender e preenchido
 * pelo handler a partir do contexto da conexao.</p>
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

   @OnlyIn(Dist.CLIENT)
   protected Player getPlayer(int id) {
      Entity entity = net.minecraft.client.Minecraft.getInstance().level.getEntity(id);
      return entity instanceof Player player ? player : null;
   }

   @OnlyIn(Dist.CLIENT)
   protected <T extends Entity> T getEntity(Class<T> type, int id) {
      Entity entity = net.minecraft.client.Minecraft.getInstance().level.getEntity(id);
      return type.isInstance(entity) ? type.cast(entity) : null;
   }
}
