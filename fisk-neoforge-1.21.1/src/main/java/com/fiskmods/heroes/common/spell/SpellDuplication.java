package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.entity.SHEntities;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de SpellDuplication (1.7.10): duplicatas mágicas — cast original integral. */
public class SpellDuplication extends SpellTargeted {
   private int quantity = 6;
   private Rule<Float> quantityRule;

   public SpellDuplication(SpellType type, SpellSet set) {
      super(type, set);
   }

   @Override
   public Spell init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.quantityRule = getter.apply(key.add("quantity"));
      return super.init(entry, key, getter);
   }

   @Override
   public void cast(LivingEntity caster, LivingEntity target) {
      int j = Math.round(this.quantity * this.quantityRule.get());
      caster.level()
         .getEntitiesOfClass(EntitySpellDuplicate.class, new net.minecraft.world.phys.AABB(-3.0E7D, -3.0E7D, -3.0E7D, 3.0E7D, 3.0E7D, 3.0E7D))
         .stream()
         .filter(t -> t.isOwner(caster))
         .forEach(t -> t.setHealth(0.0F));

      for (int i = 1; i < j; i++) {
         caster.level().addFreshEntity(new EntitySpellDuplicate(caster, target, 360.0F / j * i));
      }
   }

   @Override
   public float getRange(LivingEntity caster) {
      return 32.0F;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("quantity") && next == JsonToken.NUMBER) {
         this.quantity = (int)in.nextDouble() + 1;
      } else {
         super.read(in, name, next);
      }
   }

   public static class Type extends SpellType {
      public Type(int useCooldown, String sequence, boolean duplicate) {
         super(useCooldown, sequence, duplicate, SpellDuplication::new);
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         factory.apply(key.add("quantity"), false);
      }
   }
}
