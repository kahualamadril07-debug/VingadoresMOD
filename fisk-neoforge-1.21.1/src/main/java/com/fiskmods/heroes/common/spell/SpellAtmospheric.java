package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.util.SHHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de SpellAtmospheric (1.7.10): rajada atmosférica — onTrigger original integral
 * (dano + empurrão por distância). Partículas/cores (fase 4).
 */
public class SpellAtmospheric extends Spell {
   private float pushPower;
   private DamageProfile damageProfile = DamageProfiles.ATMOSPHERIC_SPELL;
   private Rule<Float> pushPowerRule;

   public SpellAtmospheric(SpellType type, SpellSet set) {
      super(type, set);
   }

   @Override
   public Spell init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.damageProfile = this.damageProfile.init(entry, key.add("damageProfile"), getter);
      this.pushPowerRule = getter.apply(key.add("pushPower"));
      return super.init(entry, key, getter);
   }

   @Override
   public void onTrigger(LivingEntity caster) {
      if (!caster.level().isClientSide && this.pushPower > 0.0F) {
         double range = 34.0;
         Vec3 look = caster.getLookAngle();
         AABB bounds = caster.getBoundingBox()
            .expandTowards(look.x * range, look.y * range, look.z * range)
            .inflate(1.0, 1.0, 1.0);
         List<Entity> list = caster.level().getEntities(caster, bounds);
         LivingEntity realCaster = SHHelper.filterDuplicate(caster);
         float push = this.pushPower * this.pushPowerRule.get();

         for (Entity entity : list) {
            if (this.canTarget(caster, entity)) {
               Vec3 vec3 = look.normalize();
               Vec3 vec31 = new Vec3(
                  entity.getX() - caster.getX(),
                  entity.getBoundingBox().minY + entity.getEyeHeight() - (caster.getY() + caster.getEyeHeight()),
                  entity.getZ() - caster.getZ()
               );
               double d0 = vec31.length();
               double d1 = vec3.dot(vec31.normalize());
               if (d1 > 1.0 - 0.9 / d0 && caster.hasLineOfSight(entity)) {
                  double d = Math.pow(entity.distanceTo(caster), 0.25) / 2.0;
                  if (d < 1.2 * push) {
                     if (entity instanceof LivingEntity living) {
                        living.invulnerableTime = 0;
                        this.damageProfile.apply(living, realCaster, ModDamageSources.MAGIC.apply(realCaster), (float)(1.0 / d), false);
                     }

                     d /= push;
                     entity.setDeltaMovement(entity.getDeltaMovement().add(look.x / d, look.y / d, look.z / d));
                  }
               }
            }
         }
      } else {
         // fiel: spawnParticle — partícula EntitySHSpellWaveFX/cor do render prop na fase 4
      }
   }

   private boolean canTarget(LivingEntity caster, Entity entity) {
      return !((Entity)entity instanceof EntitySpellDuplicate)
         && (!((Entity)caster instanceof EntitySpellDuplicate dup) || !dup.isOwner(entity));
   }

   @Override
   public com.fiskmods.heroes.common.network.TargetPoint getTargetPoint(LivingEntity caster) {
      return null; // fiel: Interaction.TARGET_ALL (rede na fase 7)
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("pushPower") && next == JsonToken.NUMBER) {
         this.pushPower = (float)in.nextDouble();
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
         super(useCooldown, sequence, duplicate, SpellAtmospheric::new);
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
         factory.apply(key.add("pushPower"), false);
      }
   }
}
