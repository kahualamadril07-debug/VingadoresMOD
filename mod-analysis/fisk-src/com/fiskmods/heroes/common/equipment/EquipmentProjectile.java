package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.util.function.TriFunction;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class EquipmentProjectile extends Equipment {
   private final TriFunction<World, EntityLivingBase, DamageProfile, Entity> constructor;
   private DamageProfile damageProfile;

   public EquipmentProjectile(EquipmentType type, EquipmentSet set, TriFunction<World, EntityLivingBase, DamageProfile, Entity> func, DamageProfile profile) {
      super(type, set);
      this.constructor = func;
      this.damageProfile = profile;
   }

   @Override
   public Equipment init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.damageProfile = this.damageProfile.init(entry, key.add("damageProfile"), getter);
      return super.init(entry, key, getter);
   }

   @Override
   public Function<EntityLivingBase, Entity> projectileFactory() {
      return t -> this.constructor.apply(t.field_70170_p, t, this.damageProfile);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("damageProfile")) {
         DamageProfile profile = DamageProfile.read(in);
         if (profile != null) {
            this.damageProfile = profile;
         } else {
            in.skipValue();
         }
      } else {
         super.read(in, name, next);
      }
   }

   public static class Type extends EquipmentType {
      public Type(int uses, int cooldown, TriFunction<World, EntityLivingBase, DamageProfile, Entity> func, DamageProfile profile) {
         super(uses, cooldown, (t, u) -> new EquipmentProjectile(t, u, func, profile));
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
      }
   }
}
