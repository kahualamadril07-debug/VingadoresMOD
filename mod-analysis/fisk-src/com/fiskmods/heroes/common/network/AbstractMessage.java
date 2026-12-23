package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.FiskHeroes;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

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

   public EntityPlayer getPlayer() {
      return (EntityPlayer)(this.context.side.isClient() ? FiskHeroes.proxy.getPlayer() : this.context.getServerHandler().field_147369_b);
   }

   public <T extends Entity> T getEntity(World world, Class<? extends T> type, int id) {
      Entity entity = world.func_73045_a(id);
      return (T)(entity != null && type.isInstance(entity) ? entity : null);
   }

   public <T extends Entity> T getEntity(Class<? extends T> type, int id) {
      return this.getEntity(this.getWorld(), type, id);
   }

   public EntityPlayer getPlayer(World world, int id) {
      return this.getEntity(world, EntityPlayer.class, id);
   }

   public EntityPlayer getPlayer(int id) {
      return this.getPlayer(this.getWorld(), id);
   }

   public EntityPlayer getSender(World world, int id) {
      return (EntityPlayer)(this.context.side.isServer() ? this.context.getServerHandler().field_147369_b : this.getPlayer(world, id));
   }

   public EntityPlayer getSender(int id) {
      return this.getSender(this.getWorld(), id);
   }

   public World getWorld() {
      return this.getPlayer().field_70170_p;
   }

   public World getWorld(int dimension) throws AbstractMessage.MessageException {
      if (dimension == this.getWorld().field_73011_w.field_76574_g) {
         return this.getWorld();
      } else if (this.context.side.isServer()) {
         return MinecraftServer.func_71276_C().func_71218_a(dimension);
      } else {
         throw new AbstractMessage.InvalidSideException();
      }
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
