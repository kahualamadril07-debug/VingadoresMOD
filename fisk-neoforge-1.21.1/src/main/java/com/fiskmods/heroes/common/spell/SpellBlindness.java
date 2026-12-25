package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de SpellBlindness (1.7.10): cegueira — fields/regras/cast originais. */
public class SpellBlindness extends SpellTargeted {
   private int duration = 400;
   private float range = 48.0F;
   private Rule<Float>[] rules = new Rule[2];

   public SpellBlindness(SpellType type, SpellSet set) {
      super(type, set);
   }

   @Override
   public Spell init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.rules[0] = getter.apply(key.add("duration"));
      this.rules[1] = getter.apply(key.add("range"));
      return super.init(entry, key, getter);
   }

   @Override
   public void cast(LivingEntity caster, LivingEntity target) {
      target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, Math.round(this.duration * this.rules[0].get()), 0));
   }

   @Override
   public float getRange(LivingEntity caster) {
      return this.range * this.rules[1].get();
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("duration") && next == JsonToken.NUMBER) {
         this.duration = (int)in.nextDouble();
      } else if (name.equals("range") && next == JsonToken.NUMBER) {
         this.range = (float)in.nextDouble();
      } else {
         super.read(in, name, next);
      }
   }

   public static class Type extends SpellType {
      public Type(int useCooldown, String sequence, boolean duplicate) {
         super(useCooldown, sequence, duplicate, SpellBlindness::new);
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         factory.apply(key.add("duration"), false);
         factory.apply(key.add("range"), true);
      }
   }
}
