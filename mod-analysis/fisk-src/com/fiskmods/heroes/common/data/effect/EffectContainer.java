package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class EffectContainer {
   private final PotionEffect potionEffect;
   private final StatusEffect statusEffect;
   private final float chance;

   public EffectContainer(PotionEffect potion, StatusEffect status, float chance) {
      this.potionEffect = potion;
      this.statusEffect = status;
      this.chance = chance;
   }

   public void apply(EntityLivingBase entity) {
      if (!entity.field_70170_p.field_72995_K && Math.random() < this.chance) {
         if (this.potionEffect != null) {
            entity.func_70690_d(new PotionEffect(this.potionEffect));
         } else if (this.statusEffect != null) {
            StatusEffect.add(entity, this.statusEffect.effect, this.statusEffect.duration, this.statusEffect.amplifier);
         }
      }
   }

   public NBTTagCompound writeToNBT() {
      if (this.potionEffect != null) {
         NBTTagCompound compound = new NBTTagCompound();
         compound.func_74774_a("Type", (byte)0);
         compound.func_74776_a("Chance", this.chance);
         compound.func_74782_a("Data", this.potionEffect.func_82719_a(new NBTTagCompound()));
         return compound;
      } else if (this.statusEffect != null) {
         NBTTagCompound compound = new NBTTagCompound();
         compound.func_74774_a("Type", (byte)1);
         compound.func_74776_a("Chance", this.chance);
         compound.func_74782_a("Data", this.statusEffect.writeToNBT());
         return compound;
      } else {
         return null;
      }
   }

   public static NBTTagList writeListToNBT(List<EffectContainer> list) {
      NBTTagList tagList = new NBTTagList();
      list.forEach(t -> tagList.func_74742_a(t.writeToNBT()));
      return tagList;
   }

   public static List<EffectContainer> readListFromNBT(NBTBase tag) {
      if (tag instanceof NBTTagList) {
         NBTTagList tagList = (NBTTagList)tag;
         List<EffectContainer> list = new ArrayList<>();

         for (int i = 0; i < tagList.func_74745_c(); i++) {
            EffectContainer c = readFromNBT(tagList.func_150305_b(i));
            if (c != null) {
               list.add(c);
            }
         }

         return list;
      } else {
         return null;
      }
   }

   public static EffectContainer readFromNBT(NBTBase tag) {
      if (tag instanceof NBTTagCompound) {
         NBTTagCompound compound = (NBTTagCompound)tag;
         NBTTagCompound data = compound.func_74775_l("Data");
         int type = compound.func_74771_c("Type");
         float f = compound.func_74760_g("Chance");
         switch (type) {
            case 0:
               PotionEffect p = PotionEffect.func_82722_b(data);
               if (p != null) {
                  return new EffectContainer(p, null, f);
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
         return null;
      }
   }

   public static EffectContainer read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_OBJECT) {
         Potion potion = null;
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
                     if (id < 0 || id >= Potion.field_76425_a.length || (potion = Potion.field_76425_a[id]) == null) {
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
            return new EffectContainer(new PotionEffect(potion.field_76415_H, duration, amplifier), null, chance);
         }

         if (status != null) {
            return new EffectContainer(null, new StatusEffect(status, duration, amplifier), chance);
         }
      }

      return null;
   }
}
