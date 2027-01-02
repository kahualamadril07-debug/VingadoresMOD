package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.Level;

/** Port fiel de MessageShieldBarrier (fisktag 1.7.10).
 *  NOTA (1.21.1): o receive() original resolve a barreira via FiskTagSession/getMatch
 *  (engine de partida ainda nao portada — lote proprio); ate la o despacho fica adiado
 *  com NOTA e os efeitos (destroy/updateHealth) ja estao fiéis nas subclasses. */
public abstract class MessageShieldBarrier<T extends MessageShieldBarrier<T>> extends AbstractMessage<T> {
   private int index;

   private MessageShieldBarrier() {
   }

   private MessageShieldBarrier(int index) {
      this.index = index;
   }

   public void fromBytes(ByteBuf buf) {
      this.index = buf.readShort() & 0xFFFF;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeShort(this.index);
   }

   @Override
   public void receive() {
      // NOTA (1.21.1): FiskTagSession.get(world).getMatch().getShield(index) adiado com a engine de partida
   }

   public abstract void receive(Level var1, ShieldBarrier var2);

   public static class Destroy extends MessageShieldBarrier<MessageShieldBarrier.Destroy> {
      public Destroy() {
      }

      public Destroy(int index) {
         super(index);
      }

      @Override
      public void receive(Level world, ShieldBarrier shield) {
         shield.destroy();
      }
   }

   public static class SyncHealth extends MessageShieldBarrier<MessageShieldBarrier.SyncHealth> {
      private int health;

      public SyncHealth() {
      }

      public SyncHealth(int index, int health) {
         super(index);
         this.health = health;
      }

      @Override
      public void fromBytes(ByteBuf buf) {
         super.fromBytes(buf);
         this.health = buf.readShort() & 0xFFFF;
      }

      @Override
      public void toBytes(ByteBuf buf) {
         super.toBytes(buf);
         buf.writeShort(this.health);
      }

      @Override
      public void receive(Level world, ShieldBarrier shield) {
         shield.updateHealth(this.health);
      }
   }
}
