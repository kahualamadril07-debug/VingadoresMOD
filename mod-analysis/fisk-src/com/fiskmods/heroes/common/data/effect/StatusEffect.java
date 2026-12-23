package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.network.MessageUpdateEffects;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;

public class StatusEffect implements Comparable<StatusEffect> {
   public StatEffect effect;
   public int duration;
   public int amplifier;

   public StatusEffect(StatEffect effect, int duration, int amplifier) {
      this.effect = effect;
      this.duration = duration;
      this.amplifier = amplifier & 0xFF;
   }

   public static StatusEffect fromBytes(ByteBuf buf) {
      StatEffect e = StatEffect.getEffectById(buf.readByte() & 255);
      short duration = buf.readShort();
      byte amplifier = buf.readByte();
      return e != null ? new StatusEffect(e, duration & 65535, amplifier & 255) : null;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(StatEffect.getIdFromEffect(this.effect));
      buf.writeShort(this.duration);
      buf.writeByte(this.amplifier);
   }

   public static StatusEffect readFromNBT(NBTTagCompound tag) {
      StatEffect effect = StatEffect.getEffectFromName(tag.func_74779_i("Id"));
      return effect != null ? new StatusEffect(effect, tag.func_74765_d("Duration") & 65535, tag.func_74771_c("Amplifier") & 255) : null;
   }

   public NBTTagCompound writeToNBT() {
      NBTTagCompound nbt = new NBTTagCompound();
      nbt.func_74778_a("Id", this.effect.delegate.name());
      nbt.func_74777_a("Duration", (short)this.duration);
      nbt.func_74774_a("Amplifier", (byte)this.amplifier);
      return nbt;
   }

   public boolean isMaxDuration() {
      return this.duration >= 32767;
   }

   public static void add(EntityLivingBase entity, StatEffect effect, int duration, int amplifier) {
      if (!entity.field_70170_p.field_72995_K) {
         List<StatusEffect> list = get(entity);
         duration = MathHelper.func_76125_a(duration, 0, 32767);

         for (StatusEffect status : list) {
            if (status.effect == effect) {
               int prevDuration = status.duration;
               int prevAmplifier = status.amplifier;
               status.duration = Math.max(status.duration, duration) & 65535;
               status.amplifier = Math.max(status.amplifier, amplifier) & 0xFF;
               if (prevDuration != status.duration || prevAmplifier != status.amplifier) {
                  Collections.sort(list);
                  SHNetworkManager.wrapper.sendToDimension(new MessageUpdateEffects(entity, list), entity.field_71093_bK);
               }

               return;
            }
         }

         if (entity instanceof EntityPlayer) {
            boolean flag = true;

            for (StatEffect effect1 : StatEffect.REGISTRY) {
               if (effect1.isNegative() && !has(entity, effect1) && effect != effect1) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               ((EntityPlayer)entity).func_71029_a(SHAchievements.ALL_DEBUFFS);
            }
         }

         StatusEffect status = new StatusEffect(effect, duration, amplifier);
         list.add(status);
         Collections.sort(list);
         status.effect.onApplied(entity, status);
         SHNetworkManager.wrapper.sendToDimension(new MessageUpdateEffects(entity, list), entity.field_71093_bK);
      }
   }

   public static List<StatusEffect> get(EntityLivingBase entity) {
      return SHEntityData.getData(entity).activeEffects;
   }

   public static StatusEffect get(EntityLivingBase entity, StatEffect effect) {
      return get(entity).stream().filter(t -> t.effect == effect).findFirst().orElse(null);
   }

   public static boolean has(EntityLivingBase entity, StatEffect effect) {
      return get(entity, effect) != null;
   }

   public static boolean has(Entity entity, StatEffect effect) {
      return entity instanceof EntityLivingBase && get((EntityLivingBase)entity, effect) != null;
   }

   public static void clear(EntityLivingBase entity) {
      if (!entity.field_70170_p.field_72995_K) {
         List<StatusEffect> list = get(entity);
         if (!list.isEmpty()) {
            List<StatusEffect> removed = new ArrayList<>(list);
            list.clear();
            removed.forEach(t -> t.effect.onRemoved(entity, t, false));
            SHNetworkManager.wrapper.sendToDimension(new MessageUpdateEffects(entity, list), entity.field_71093_bK);
         }
      }
   }

   public static void clear(EntityLivingBase entity, StatEffect effect) {
      if (!entity.field_70170_p.field_72995_K && has(entity, effect)) {
         List<StatusEffect> list = get(entity);
         List<StatusEffect> removed = new ArrayList<>();
         Iterator<StatusEffect> iter = list.iterator();

         while (iter.hasNext()) {
            StatusEffect status = iter.next();
            if (status.effect == effect) {
               iter.remove();
               removed.add(status);
               break;
            }
         }

         if (!list.isEmpty()) {
            Collections.sort(list);
         }

         SHNetworkManager.wrapper.sendToDimension(new MessageUpdateEffects(entity, list), entity.field_71093_bK);
         removed.forEach(t -> t.effect.onRemoved(entity, t, false));
      }
   }

   public int compareTo(StatusEffect o) {
      return Integer.compare(o.duration, this.duration);
   }
}
