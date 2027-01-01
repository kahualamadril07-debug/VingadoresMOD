package com.fiskmods.heroes.common.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;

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

   protected Player getSender(int id) {
      if (this.sender != null && this.sender.getId() == id) {
         return this.sender;
      }

      if (FMLEnvironment.dist.isClient()) {
         return this.getPlayer(id);
      }

      return null;
   }

   protected Level getWorld() {
      if (FMLEnvironment.dist.isClient()) {
         return this.getClientWorld();
      }

      if (this.sender != null) {
         return this.sender.level();
      }

      var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
      return server != null ? server.overworld() : null;
   }

   @OnlyIn(Dist.CLIENT)
   protected Level getClientWorld() {
      return net.minecraft.client.Minecraft.getInstance().level;
   }

   protected Level getWorld(int dimension) {
      if (FMLEnvironment.dist.isClient()) {
         // NOTA (1.21.1): sem referencias a classes cliente aqui (crash DIST) — no cliente o level
         // acessivel e o do remetente (mesma dimensao do tile no fluxo original).
         Level level = this.sender != null ? this.sender.level() : null;
         return level != null && level.dimension().hashCode() == dimension ? level : null;
      }

      var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
      if (server != null) {
         for (Level level : server.getAllLevels()) {
            if (level.dimension().hashCode() == dimension) {
               return level;
            }
         }
      }

      return null;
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
