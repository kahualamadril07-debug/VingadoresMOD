package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatchData;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;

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

      public void fromBytes(ByteBuf buf) {
         this.id = buf.readInt();
         this.data = new SoundDispatchData(buf);
      }

      public void toBytes(ByteBuf buf) {
         buf.writeInt(this.id);
         this.data.toBytes(buf);
      }

      @Override
      public void receive() {
         Entity source;
         if (this.data.target != null && (source = this.getEntity(Entity.class, this.id)) != null && this.data.isApplicable(source, this.context.side)) {
            this.data.dispatch(source);
         }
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

      public void fromBytes(ByteBuf buf) {
         this.posX = buf.readFloat();
         this.posY = buf.readFloat();
         this.posZ = buf.readFloat();
         this.data = new SoundDispatchData(buf);
      }

      public void toBytes(ByteBuf buf) {
         buf.writeFloat((float)this.getX());
         buf.writeFloat((float)this.getY());
         buf.writeFloat((float)this.getZ());
         this.data.toBytes(buf);
      }

      @Override
      public void receive() {
         if (this.data.target != null) {
            this.data.dispatch(this.getWorld(), this.getX(), this.getY(), this.getZ());
         }
      }
   }
}
