package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

// fiel: EffectContainer original (1.7.10) integral — efeito de poção OU de status com chance de aplicação,
// serialização NBT/JSON da lista (DamagePropertyEffects, heropacks)
// NOTA (1.21.1): Potion/PotionEffect viram MobEffect/MobEffectInstance (id numérico via MOB_EFFECT.byId,
// nome via EffectRegistry); o ramo potion do NBT usa formato próprio espelhando os campos da instância
// (Id/Duration/Amplifier/Ambient/Visible — equivalente ao write/read do PotionEffect 1.7). Tag não-lista /
// JSON não-array devolvem lista vazia (contrato do stub — DamagePropertyEffects.post itera o valor direto),
// onde o original devolvia null.
public class EffectContainer {
   private final MobEffectInstance potionEffect;
   private final StatusEffect statusEffect;
   private final float chance;

   public EffectContainer(MobEffectInstance potion, StatusEffect status, float chance) {
      this.potionEffect = potion;
      this.statusEffect = status;
      this.chance = chance;
   }

   // fiel: apply original — só no servidor, com chance; poção tem prioridade sobre status
   public void apply(LivingEntity entity) {
      if (!entity.level().isClientSide() && Math.random() < this.chance) {
         if (this.potionEffect != null) {
            entity.addEffect(new MobEffectInstance(this.potionEffect.getEffect(), this.potionEffect.getDuration(), this.potionEffect.getAmplifier(), this.potionEffect.isAmbient(), this.potionEffect.isVisible()));
         } else if (this.statusEffect != null) {
            StatusEffect.add(entity, this.statusEffect.effect, this.statusEffect.duration, this.statusEffect.amplifier);
         }
      }
   }

   public CompoundTag writeToNBT() {
      if (this.potionEffect != null) {
         CompoundTag compound = new CompoundTag();
         compound.putByte("Type", (byte)0);
         compound.putFloat("Chance", this.chance);
         CompoundTag data = new CompoundTag();
         data.putString("Id", BuiltInRegistries.MOB_EFFECT.getKey(this.potionEffect.getEffect().value()).toString());
         data.putInt("Duration", this.potionEffect.getDuration());
         data.putInt("Amplifier", this.potionEffect.getAmplifier());
         data.putBoolean("Ambient", this.potionEffect.isAmbient());
         data.putBoolean("Visible", this.potionEffect.isVisible());
         compound.put("Data", data);
         return compound;
      } else if (this.statusEffect != null) {
         CompoundTag compound = new CompoundTag();
         compound.putByte("Type", (byte)1);
         compound.putFloat("Chance", this.chance);
         compound.put("Data", this.statusEffect.writeToNBT());
         return compound;
      } else {
         return null;
      }
   }

   // fiel: writeListToNBT original — NOTA: entradas null (writeToNBT sem efeito) são puladas
   // (a ListTag moderna não aceita null; no original também estouraria)
   public static ListTag writeListToNBT(List<EffectContainer> list) {
      ListTag tagList = new ListTag();
      list.forEach(t -> {
         CompoundTag tag = t.writeToNBT();
         if (tag != null) {
            tagList.add(tag);
         }
      });
      return tagList;
   }

   public static List<EffectContainer> readListFromNBT(Tag tag) {
      if (tag instanceof ListTag tagList) {
         List<EffectContainer> list = new ArrayList<>();

         for (int i = 0; i < tagList.size(); i++) {
            EffectContainer c = readFromNBT(tagList.get(i));
            if (c != null) {
               list.add(c);
            }
         }

         return list;
      } else {
         return new ArrayList<>();
      }
   }

   public static EffectContainer readFromNBT(Tag tag) {
      if (tag instanceof CompoundTag compound) {
         CompoundTag data = compound.getCompound("Data");
         int type = compound.getByte("Type");
         float f = compound.getFloat("Chance");
         switch (type) {
            case 0:
               Optional<Holder.Reference<MobEffect>> holder = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse(data.getString("Id")));
               if (holder.isPresent()) {
                  return new EffectContainer(new MobEffectInstance(holder.get(), data.getInt("Duration"), data.getInt("Amplifier"), data.getBoolean("Ambient"), data.getBoolean("Visible")), null, f);
               }

               break;
            case 1:
               StatusEffect e = StatusEffect.readFromNBT(data);
               if (e != null) {
                  return new EffectContainer(null, e, f);
               }
         }
      }

      return null;
   }

   public static List<EffectContainer> readList(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<EffectContainer> list = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            EffectContainer c = read(in);
            if (c != null) {
               list.add(c);
            } else {
               in.skipValue();
            }
         }

         in.endArray();
         return list;
      } else {
         return new ArrayList<>();
      }
   }

   public static EffectContainer read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         MobEffect potion = null;
         StatEffect status = null;
         int duration = 0;
         int amplifier = 0;
         float chance = 1.0F;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("id")) {
                  if (in.peek() == JsonToken.NUMBER) {
                     int id = (int)in.nextDouble();
                     if (id < 0 || (potion = BuiltInRegistries.MOB_EFFECT.byId(id)) == null) {
                        HeroPackEngine.warnWithPath("Unknown PotionEffect with id {}", id);
                     }

                     continue;
                  }

                  if (in.peek() == JsonToken.STRING) {
                     name = in.nextString();
                     if ((potion = EffectRegistry.get(name)) == null && (status = StatEffect.getEffectFromName(name)) == null) {
                        HeroPackEngine.warnWithPath("Unknown PotionEffect '{}'", name);
                     }

                     continue;
                  }
               } else if (in.peek() == JsonToken.NUMBER) {
                  if (name.equals("duration")) {
                     duration = (int)in.nextDouble();
                     continue;
                  }

                  if (name.equals("amplifier")) {
                     amplifier = (int)in.nextDouble();
                     continue;
                  }

                  if (name.equals("chance")) {
                     chance = (float)in.nextDouble();
                     continue;
                  }
               }
            }

            in.skipValue();
         }

         in.endObject();
         if (potion != null) {
            return new EffectContainer(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(potion), duration, amplifier), null, chance);
         }

         if (status != null) {
            return new EffectContainer(null, new StatusEffect(status, duration, amplifier), chance);
         }
      }

      return null;
   }
}
