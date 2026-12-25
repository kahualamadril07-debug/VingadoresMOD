package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import io.netty.buffer.ByteBuf;

/** Port fiel de V9SoundHandler (1.7.10): sons do Velocidade 9 — lógica original integral. */
public class V9SoundHandler implements IDispatchTarget<V9SoundHandler> {
   private final SoundDispatcher dispatcher;

   public V9SoundHandler(SoundDispatcher dispatcher) {
      this.dispatcher = dispatcher;
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return this.dispatcher;
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.INTEGRATED;
   }

   @Override
   public void dispatchToBytes(ByteBuf buf) {
   }
}
