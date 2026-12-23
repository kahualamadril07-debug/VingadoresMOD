package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.entity.EntityIllusionDrone;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class SpellDrones extends SpellTargeted {
   private int quantity = 3;
   private float range = 24.0F;
   private float dist = 5.0F;
   private DamageProfile damageProfile = DamageProfiles.ILLUSION_DRONE;
   private Rule<Float>[] rules = new Rule[2];

   public SpellDrones(SpellType type, SpellSet set) {
      super(type, set);
   }

   @Override
   public Spell init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.damageProfile = this.damageProfile.init(entry, key.add("damageProfile"), getter);
      this.rules[0] = getter.apply(key.add("quantity"));
      this.rules[1] = getter.apply(key.add("range"));
      return super.init(entry, key, getter);
   }

   @Override
   public void cast(LivingEntity caster, LivingEntity target) {
      int j = Mth.ceiling_float_int(this.quantity * this.rules[0].get());
      Vec3 v = Vectors.getPosition(target, 1.0F).subtract(Vectors.getPosition(caster, 1.0F)).normalize();

      for (int i = 1; i < j; i++) {
         EntityIllusionDrone entity = new EntityIllusionDrone(caster, target, this.damageProfile);
         v.rotateAroundY((float)Math.toRadians(360.0F / j));
         float f = this.dist;

         do {
            entity.setLocationAndAngles(target.posX + v.xCoord * f, target.posY + 1.0, target.posZ + v.zCoord * f, 0.0F, 0.0F);
            f -= 0.5F;
         } while (
            f > 0.5F
               && (
                  !entity.worldObj
                        .isAirBlock(
                           Mth.floor_double(entity.posX),
                           Mth.floor_double(entity.posY),
                           Mth.floor_double(entity.posZ)
                        )
                     || !entity.canEntityBeSeen(target)
               )
         );

         caster.worldObj.spawnEntityInWorld(entity);
      }
   }

   @Override
   public float getRange(LivingEntity caster) {
      return this.range * this.rules[1].get();
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("quantity") && next == JsonToken.NUMBER) {
         this.quantity = (int)in.nextDouble() + 1;
      } else if (name.equals("range") && next == JsonToken.NUMBER) {
         this.range = (float)in.nextDouble();
      } else if (name.equals("centerDist") && next == JsonToken.NUMBER) {
         this.dist = (float)in.nextDouble();
      } else if (name.equals("damageProfile")) {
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

   public static class Type extends SpellType {
      public Type(int useCooldown, String sequence, boolean duplicate) {
         super(useCooldown, sequence, duplicate, SpellDrones::new);
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
         factory.apply(key.add("quantity"), false);
         factory.apply(key.add("range"), true);
      }
   }
}
