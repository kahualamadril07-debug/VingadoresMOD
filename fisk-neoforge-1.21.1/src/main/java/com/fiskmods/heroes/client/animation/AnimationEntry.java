package com.fiskmods.heroes.client.animation;

import com.fiskmods.heroes.FiskHeroes;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/**
 * Port fiel de AnimationEntry (1.7.10): entrada encadeada de animação com timer.
 * Adaptacoes: campos de render do corpo (BodyAnimation do fsk) entram na fase 5 —
 * currentAnimation/priority mantidos com tipo neutro para preservar a API.
 */
public class AnimationEntry {
   // fiel: animação de corpo corrente (client — classe fsk BodyAnimation na fase 5)
   public Object currentAnimation;
   public float priority;
   public final Animation anim;
   public final AnimationEntry next;
   public final int maxTicks;
   public float timer;
   public float prevTimer;
   public int ticks;
   private boolean hasStopped;
   boolean isTop;
   AnimationState state;

   public AnimationEntry(Animation anim, int maxTicks, AnimationEntry next) {
      this.anim = anim;
      this.next = next;
      this.maxTicks = maxTicks;
   }

   public AnimationEntry(Animation anim, int maxTicks) {
      this(anim, maxTicks, null);
   }

   public void stop() {
      this.hasStopped = true;
   }

   public boolean update(Entity entity) {
      this.prevTimer = this.timer;
      if (!this.hasStopped && this.anim.behavior.predicate != null && !this.anim.behavior.predicate.test(entity)) {
         this.hasStopped = true;
      }

      if (this.hasStopped) {
         if (!this.anim.behavior.persist || this.timer <= 0.0F) {
            return this.finish();
         }

         if (this.timer > 0.0F) {
            this.timer = Math.max(this.timer - 1.0F / this.maxTicks, 0.0F);
         }
      } else if (this.anim.behavior.override != null) {
         this.timer = this.anim.behavior.override.apply(entity);
      } else {
         this.timer = Math.min((float)this.ticks / this.maxTicks, 1.0F);
      }

      return this.ticks <= this.maxTicks && ++this.ticks > this.maxTicks && !this.anim.behavior.persist ? this.finish() : false;
   }

   private boolean finish() {
      if (this.isTop && this.next != null) {
         this.state.queue(this.next);
      }

      return true;
   }

   public float getTimer(Entity entity) {
      return this.anim.behavior.modifier.apply(entity, (float)com.fiskmods.heroes.util.SHRenderHelper.interpolate(this.timer, this.prevTimer));
   }

   public float getProgress() {
      return this.ticks < this.maxTicks ? (this.ticks + FiskHeroes.proxy.getRenderTick()) / this.maxTicks : 1.0F;
   }

   @Override
   public String toString() {
      return "AnimationEntry [anim="
         + this.anim
         + ", next="
         + this.next
         + ", maxTicks="
         + this.maxTicks
         + ", ticks="
         + this.ticks
         + ", hasStopped="
         + this.hasStopped
         + ", isTop="
         + this.isTop
         + "]";
   }

   public static AnimationEntry readFromNBT(CompoundTag nbt) {
      Animation anim = Animation.values()[nbt.getInt("Animation") % Animation.values().length];
      AnimationEntry next = nbt.contains("Next", 10) ? readFromNBT(nbt.getCompound("Next")) : null;
      AnimationEntry e = new AnimationEntry(anim, nbt.getInt("MaxTicks"), next);
      if (anim.behavior.persist) {
         e.ticks = e.maxTicks;
         e.timer = e.prevTimer = 1.0F;
      }

      if (next != null) {
         next.ticks = 0;
         next.timer = next.prevTimer = 0.0F;
      }

      return e;
   }

   public static CompoundTag writeToNBT(AnimationEntry e) {
      if (e != null) {
         CompoundTag nbt = new CompoundTag();
         nbt.putInt("MaxTicks", e.maxTicks);
         if (e.anim != null) {
            nbt.putInt("Animation", e.anim.ordinal());
         }

         if (e.next != null) {
            nbt.put("Next", writeToNBT(e.next));
         }

         return nbt;
      } else {
         return null;
      }
   }

   public static void toBytes(AnimationEntry e, ByteBuf buf) {
      buf.writeBoolean(e != null && e.anim != null);
      if (e != null && e.anim != null) {
         buf.writeByte(e.anim.ordinal());
         if (!e.anim.behavior.persist) {
            toBytes(e.next, buf);
         }

         buf.writeByte(e.maxTicks & 0xFF);
         buf.writeByte(e.ticks & 0xFF);
      }
   }

   public static AnimationEntry fromBytes(ByteBuf buf) {
      if (buf.readBoolean()) {
         Animation anim = Animation.values()[buf.readByte() & 0xFF];
         AnimationEntry next = anim.behavior.persist ? null : fromBytes(buf);
         int maxTimer = buf.readByte() & 255;
         AnimationEntry e = new AnimationEntry(anim, maxTimer, next);
         e.ticks = buf.readByte() & 255;
         return e;
      } else {
         return null;
      }
   }
}
