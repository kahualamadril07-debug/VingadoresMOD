package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Port fiel do AbstractMessage (1.7.10) para 1.20.1.
 */
public abstract class AbstractMessage<REQ extends AbstractMessage> implements IMessage, IMessageHandler<REQ, IMessage> {
   protected MessageContext context;

   public AbstractMessage() {
   }

   public final IMessage onMessage(REQ message, MessageContext ctx) {
      message.context = ctx;
      message.receive();
      return null;
   }

   public abstract void receive();

   public Player getPlayer() {
      return this.context.side.isClient() ? FiskHeroes.proxy.getPlayer() : this.context.getServerHandler().player;
   }

   public <T extends Entity> T getEntity(Level world, Class<? extends T> type, int id) {
      Entity entity = world.getEntity(id);
      return (T)(entity != null && type.isInstance(entity) ? entity : null);
   }

   public <T extends Entity> T getEntity(Class<? extends T> type, int id) {
      return this.getEntity(this.getWorld(), type, id);
   }

   public Player getPlayer(Level world, int id) {
      return this.getEntity(world, Player.class, id);
   }

   public Player getPlayer(int id) {
      return this.getPlayer(this.getWorld(), id);
   }

   public Player getSender(Level world, int id) {
      return this.context.side.isServer() ? this.context.getServerHandler().player : this.getPlayer(world, id);
   }

   public Player getSender(int id) {
      return this.getSender(this.getWorld(), id);
   }

   public Level getWorld() {
      return this.getPlayer().level();
   }

   public Level getWorld(int dimension) throws AbstractMessage.MessageException {
      if (dimension == this.getDimensionId(this.getWorld())) {
         return this.getWorld();
      } else if (this.context.side.isServer()) {
         MinecraftServer server = this.context.getInner().getSender().getServer();
         for (ServerLevel level : server.getAllLevels()) {
            if (this.getDimensionId(level) == dimension) {
               return level;
            }
         }
         throw new AbstractMessage.InvalidSideException();
      } else {
         throw new AbstractMessage.InvalidSideException();
      }
   }

   /** Id numerico da dimensao (0/-1/1 vanilla, igual ao 1.7.10). */
   public int getDimensionId(Level world) {
      if (world.dimension() == Level.NETHER) {
         return -1;
      } else if (world.dimension() == Level.END) {
         return 1;
      }
      return 0;
   }

   protected static class InvalidSideException extends AbstractMessage.MessageException {
      protected InvalidSideException() {
      }
   }

   protected static class MessageException extends Exception {
      protected MessageException() {
      }
   }
}
