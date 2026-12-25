package com.fiskmods.heroes.client.animation.fsk;

import java.util.function.BiConsumer;
import net.minecraft.client.model.geom.Model;

/** Port fiel de IAnimation (1.7.10): interface das animações de modelo (FSK/engine na fase 5). */
public interface IAnimation<T> {
   void init(String[] var1);

   void addListener(BiConsumer<String, double[]> var1);

   void setup(T var1);

   void set(int var1, double var2);

   IAnimation<T> prime(float... var1);

   IAnimation<T> acceptData();

   void apply(T var1);

   void run();

   static <T extends Model> IAnimation<T> empty() {
      return new IAnimation<T>() {
         @Override
         public void init(String[] varNames) {
         }

         @Override
         public void set(int index, double value) {
         }

         @Override
         public void addListener(BiConsumer<String, double[]> listener) {
         }

         @Override
         public void setup(T setup) {
         }

         @Override
         public IAnimation<T> prime(float... data) {
            return this;
         }

         @Override
         public IAnimation<T> acceptData() {
            return this;
         }

         @Override
         public void apply(T model) {
         }

         @Override
         public void run() {
         }
      };
   }
}
