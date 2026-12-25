package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.ClassType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * Port fiel de DataVarInterp (1.7.10): variavel com interpolacao suave (prevData + update gradual).
 */
public class DataVarInterp<T> extends DataVar<T> {
   protected DataVar<T> prevData;

   public DataVarInterp(T defaultValue) {
      super(defaultValue);
      this.prevData = this.createPrevData(defaultValue);
   }

   protected DataVar createPrevData(T defaultValue) {
      return new DataVar<>(defaultValue);
   }

   @Override
   public T get(Entity entity) {
      return super.get(entity);
   }

   public T getPrev(Entity entity) {
      return this.prevData.get(entity);
   }

   public float getInterp(Entity entity, float partialTicks) {
      Object cur = this.get(entity);
      Object prev = this.prevData.get(entity);
      if (cur instanceof Float && prev instanceof Float) {
         return Mth.lerp(partialTicks, (Float)prev, (Float)cur);
      } else if (cur instanceof Double && prev instanceof Double) {
         return (float)Mth.lerp(partialTicks, (Double)prev, (Double)cur);
      } else {
         return cur instanceof Number ? ((Number)cur).floatValue() : 0.0F;
      }
   }

   @Override
   public void update(Entity entity) {
      Object cur = this.get(entity);
      if (!com.google.common.base.Objects.equal(cur, this.prevData.get(entity))) {
         this.prevData.set(entity, (T)cur);
      }
   }

   @Override
   protected void init(ClassType<T> type, net.minecraft.resources.ResourceLocation name) {
      super.init(type, name);
      this.prevData.init(type, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "prev_" + name.getPath()));
   }
}
