package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.network.MessageUpdateEffects;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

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

   // fiel: adiciona/renova efeito (lógica original integral — rede na fase 7)
   public static void add(LivingEntity entity, StatEffect effect, int duration, int amplifier) {
      StatEffect.add(entity, effect, duration, amplifier);
   }

   // fiel: efeitos ativos da entidade (lógica original via SHEntityData)
   public static java.util.List<StatusEffect> get(LivingEntity entity) {
      return com.fiskmods.heroes.common.data.SHEntityData.getData(entity).activeEffects;
   }

   // fiel: efeito específico da entidade (lógica original)
   public static StatusEffect get(LivingEntity entity, StatEffect effect) {
      return get(entity).stream().filter(t -> t.effect == effect).findFirst().orElse(null);
   }

   // fiel: entidade possui o efeito? (lógica original)
   public static boolean has(LivingEntity entity, StatEffect effect) {
      return get(entity, effect) != null;
   }

   public static boolean has(net.minecraft.world.entity.Entity entity, StatEffect effect) {
      return entity instanceof LivingEntity && has((LivingEntity)entity, effect);
   }

   // fiel: limpa todos os efeitos (lógica original — rede fase 7)
   public static void clear(LivingEntity entity) {
      if (!entity.level().isClientSide()) {
         java.util.List<StatusEffect> list = get(entity);
         if (!list.isEmpty()) {
            java.util.List<StatusEffect> removed = new java.util.ArrayList<>(list);
            list.clear();
            removed.forEach(t -> t.effect.onRemoved(entity, t, false));
            SHNetworkManager.wrapper.sendToDimension(new MessageUpdateEffects(entity, list), entity.level().dimension());
         }
      }
   }

   // fiel: limpa um efeito específico (lógica original — rede fase 7)
   public static void clear(LivingEntity entity, StatEffect effect) {
      if (!entity.level().isClientSide() && has(entity, effect)) {
         java.util.List<StatusEffect> list = get(entity);
         java.util.List<StatusEffect> removed = new java.util.ArrayList<>();
         java.util.Iterator<StatusEffect> iter = list.iterator();

         while (iter.hasNext()) {
            StatusEffect status = iter.next();
            if (status.effect == effect) {
               iter.remove();
               removed.add(status);
               break;
            }
         }

         if (!list.isEmpty()) {
            java.util.Collections.sort(list);
         }

         SHNetworkManager.wrapper.sendToDimension(new MessageUpdateEffects(entity, list), entity.level().dimension());
         removed.forEach(t -> t.effect.onRemoved(entity, t, false));
      }
   }
}
