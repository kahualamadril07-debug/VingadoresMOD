package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatchData;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;

// fiel: MessageSoundDispatch original (1.7.10) — pacote de despacho de som (AtEntity/AtPos); serializacao ByteBuf fiel
// NOTA (Fase 7): receive() depende do contexto de rede do FML (sem equivalente no port ate a fase de rede) — corpo no-op adiado; o transporte (SHNetworkManager) e stub F7.
public abstract class MessageSoundDispatch<T extends MessageSoundDispatch<T>> extends AbstractMessage<T> {
   protected SoundDispatchData data;

   protected MessageSoundDispatch() {
   }

   protected MessageSoundDispatch(SoundDispatchData data) {
      this.data = data;
   }

   protected MessageSoundDispatch(SoundTrigger trigger, IDispatchTarget target, boolean includeSender) {
      this(new SoundDispatchData(includeSender, trigger, target));
   }

   public static class AtEntity extends MessageSoundDispatch<MessageSoundDispatch.AtEntity> {
      private int id;

      public AtEntity() {
      }

      public AtEntity(Entity entity, SoundDispatchData data) {
         super(data);
         this.id = entity.getId();
      }

      public AtEntity(Entity entity, SoundTrigger trigger, IDispatchTarget target, boolean includeSender) {
         this(entity, new SoundDispatchData(includeSender, trigger, target));
      }

      @Override
      public void fromBytes(ByteBuf buf) {
         this.id = buf.readInt();
         this.data = new SoundDispatchData(buf);
      }

      @Override
      public void toBytes(ByteBuf buf) {
         buf.writeInt(this.id);
         this.data.toBytes(buf);
      }

      @Override
      public void receive() {
         // NOTA (Fase 7): original resolve a entidade e despacha se isApplicable — contexto de rede pendente
      }
   }

   public static class AtPos extends MessageSoundDispatch<MessageSoundDispatch.AtPos> {
      private double posX;
      private double posY;
      private double posZ;

      public AtPos() {
      }

      public AtPos(double x, double y, double z, SoundDispatchData data) {
         super(data);
         this.posX = x;
         this.posY = y;
         this.posZ = z;
      }

      public AtPos(double x, double y, double z, SoundTrigger trigger, IDispatchTarget target) {
         this(x, y, z, new SoundDispatchData(false, trigger, target));
      }

      // fiel: fromBytes original le float (bug do 1.7 preservado — toBytes tambem escreve float)
      @Override
      public void fromBytes(ByteBuf buf) {
         this.posX = buf.readFloat();
         this.posY = buf.readFloat();
         this.posZ = buf.readFloat();
         this.data = new SoundDispatchData(buf);
      }

      @Override
      public void toBytes(ByteBuf buf) {
         buf.writeFloat((float)this.posX);
         buf.writeFloat((float)this.posY);
         buf.writeFloat((float)this.posZ);
         this.data.toBytes(buf);
      }

      @Override
      public void receive() {
         // NOTA (Fase 7): original despacha na posicao — contexto de rede pendente
      }
   }
}
