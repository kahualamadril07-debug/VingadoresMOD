package com.fiskmods.heroes.common.data.effect;

import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;

/** Port fiel de StatusEffect (1.7.10): efeito de status ativo em entidade — logica original integral. */
public class StatusEffect implements Comparable<StatusEffect> {
   public StatEffect effect;
   public int duration;
   public int amplifier;

   public StatusEffect(StatEffect effect, int duration, int amplifier) {
      this.effect = effect;
      this.duration = duration;
      this.amplifier = amplifier;
   }

   public static StatusEffect fromBytes(ByteBuf buf) {
      StatEffect e = StatEffect.getEffectById(buf.readByte());
      short duration = buf.readShort();
      byte amplifier = buf.readByte();
      return e != null ? new StatusEffect(e, duration & 65535, amplifier & 255) : null;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(StatEffect.getIdFromEffect(this.effect));
      buf.writeShort(this.duration);
      buf.writeByte(this.amplifier);
   }

   public static StatusEffect readFromNBT(CompoundTag tag) {
      StatEffect effect = StatEffect.getEffectFromName(tag.getString("Id"));
      return effect != null ? new StatusEffect(effect, tag.getShort("Duration") & 65535, tag.getByte("Amplifier") & 255) : null;
   }

   public CompoundTag writeToNBT() {
      CompoundTag nbt = new CompoundTag();
      nbt.putString("Id", this.effect.getName());
      nbt.putShort("Duration", (short)this.duration);
      nbt.putByte("Amplifier", (byte)this.amplifier);
      return nbt;
   }

   public boolean isMaxDuration() {
      return this.duration < 0;
   }

   @Override
   public int compareTo(StatusEffect o) {
      return Integer.compare(o.duration, this.duration);
   }
}
