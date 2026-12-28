package com.fiskmods.heroes.common.network;

import net.minecraft.server.level.ServerPlayer;

/**
 * Port de SHNetworkManager (1.7.10): canal de rede do mod.
 *
 * <p>NOTA (Fase 7): registro de pacotes e transporte real pendentes; o
 * wrapper e no-op ate a fase de rede (mesmo regime de MessageHeroPacks).
 */
public class SHNetworkManager {
   public static final Wrapper wrapper = new Wrapper();

   public static class Wrapper {
      public void sendToServer(Object message) {
         // NOTA (Fase 7): envio real ao servidor pendente
      }

      public void sendTo(Object message, ServerPlayer player) {
         // NOTA (Fase 7): envio real ao jogador pendente
      }

      public void sendToDimension(Object message, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension) {
         // NOTA (Fase 7): envio real as dimensoes pendente
      }

      // fiel: sendToAllAround com TargetPoint do FML (dimensao + posicao + raio) — transporte real na fase 7
      public void sendToAllAround(Object message, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, double x, double y, double z, double range) {
         // NOTA (Fase 7): envio real ao redor pendente
      }
   }
}
