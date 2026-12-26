// Port fiel do original 1.7.10 (Fase 6d) - variavel de heroi avaliada por entidade (condicionais/getters).
package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.pack.JSVarInterpreter;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public class JsonHeroVar {
   private final String key;
   private JSVarInterpreter interpreter;

   public JsonHeroVar(String key) {
      this.key = key;
   }

   public Object get(Entity entity, ItemStack stack) {
      if (this.interpreter == null) {
         this.interpreter = JSVarInterpreter.create(this.key, false);
      }

      return this.interpreter.apply(entity);
   }

   public boolean test(Entity entity, ItemStack stack) {
      return FiskServerUtils.getAsBoolean(this.get(entity, stack), false);
   }

   public static class Neg extends JsonHeroVar {
      private final JsonHeroVar var;

      public Neg(JsonHeroVar var) {
         super(null);
         this.var = var;
      }

      @Override
      public Object get(Entity entity, ItemStack stack) {
         return this.var.get(entity, stack);
      }

      @Override
      public boolean test(Entity entity, ItemStack stack) {
         return !this.var.test(entity, stack);
      }
   }
}
