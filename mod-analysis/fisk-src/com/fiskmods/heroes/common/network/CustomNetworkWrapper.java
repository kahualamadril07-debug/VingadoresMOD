package com.fiskmods.heroes.common.network;

import com.google.common.base.Throwables;
import cpw.mods.fml.common.network.FMLEmbeddedChannel;
import cpw.mods.fml.common.network.FMLOutboundHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.FMLOutboundHandler.OutboundTarget;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.network.handshake.NetworkDispatcher;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.SimpleChannelHandlerWrapper;
import cpw.mods.fml.common.network.simpleimpl.SimpleIndexedCodec;
import cpw.mods.fml.relauncher.Side;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import java.util.EnumMap;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;

public class CustomNetworkWrapper {
   private EnumMap<Side, FMLEmbeddedChannel> channels;
   private SimpleIndexedCodec packetCodec = new SimpleIndexedCodec();

   public CustomNetworkWrapper(String channelName) {
      this.channels = NetworkRegistry.INSTANCE.newChannel(channelName, new ChannelHandler[]{this.packetCodec});
   }

   public <REQ extends IMessage, REPLY extends IMessage> void registerMessage(
      Class<? extends IMessageHandler<REQ, REPLY>> messageHandler, Class<REQ> requestMessageType, int discriminator, Side side
   ) {
      this.registerMessage(instantiate(messageHandler), requestMessageType, discriminator, side);
   }

   static <REQ extends IMessage, REPLY extends IMessage> IMessageHandler<? super REQ, ? extends REPLY> instantiate(
      Class<? extends IMessageHandler<? super REQ, ? extends REPLY>> handler
   ) {
      try {
         return (IMessageHandler<? super REQ, ? extends REPLY>)handler.newInstance();
      } catch (Exception e) {
         throw Throwables.propagate(e);
      }
   }

   public <REQ extends IMessage, REPLY extends IMessage> void registerMessage(
      IMessageHandler<? super REQ, ? extends REPLY> messageHandler, Class<REQ> requestMessageType, int discriminator, Side side
   ) {
      this.packetCodec.addDiscriminator(discriminator, requestMessageType);
      FMLEmbeddedChannel channel = this.channels.get(side);
      String type = channel.findChannelHandlerNameForType(SimpleIndexedCodec.class);
      if (side == Side.SERVER) {
         this.addServerHandlerAfter(channel, type, messageHandler, requestMessageType);
      } else {
         this.addClientHandlerAfter(channel, type, messageHandler, requestMessageType);
      }
   }

   private <REQ extends IMessage, REPLY extends IMessage, NH extends INetHandler> void addServerHandlerAfter(
      FMLEmbeddedChannel channel, String type, IMessageHandler<? super REQ, ? extends REPLY> messageHandler, Class<REQ> requestType
   ) {
      SimpleChannelHandlerWrapper<REQ, REPLY> handler = this.getHandlerWrapper(messageHandler, Side.SERVER, requestType);
      channel.pipeline().addAfter(type, messageHandler.getClass().getName(), handler);
   }

   private <REQ extends IMessage, REPLY extends IMessage, NH extends INetHandler> void addClientHandlerAfter(
      FMLEmbeddedChannel channel, String type, IMessageHandler<? super REQ, ? extends REPLY> messageHandler, Class<REQ> requestType
   ) {
      SimpleChannelHandlerWrapper<REQ, REPLY> handler = this.getHandlerWrapper(messageHandler, Side.CLIENT, requestType);
      channel.pipeline().addAfter(type, messageHandler.getClass().getName(), handler);
   }

   private <REPLY extends IMessage, REQ extends IMessage> SimpleChannelHandlerWrapper<REQ, REPLY> getHandlerWrapper(
      IMessageHandler<? super REQ, ? extends REPLY> messageHandler, Side side, Class<REQ> requestType
   ) {
      return new SimpleChannelHandlerWrapper(messageHandler, side, requestType);
   }

   public Packet getPacketFrom(IMessage message) {
      return this.channels.get(Side.SERVER).generatePacketFrom(message);
   }

   public void sendToAll(IMessage message) {
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(OutboundTarget.ALL);
      this.channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }

   public void sendTo(IMessage message, EntityPlayerMP player) {
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(OutboundTarget.PLAYER);
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(player);
      this.channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }

   public void sendToAllAround(IMessage message, TargetPoint point) {
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(OutboundTarget.ALLAROUNDPOINT);
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(point);
      this.channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }

   public void sendToDimension(IMessage message, int dimensionId) {
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(OutboundTarget.DIMENSION);
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(dimensionId);
      this.channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }

   public void sendToServer(IMessage message) {
      this.channels.get(Side.CLIENT).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(OutboundTarget.TOSERVER);
      this.channels.get(Side.CLIENT).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }

   public void sendTo(IMessage message, NetworkDispatcher dispatcher) {
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(OutboundTarget.DISPATCHER);
      this.channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(dispatcher);
      this.channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
   }
}
