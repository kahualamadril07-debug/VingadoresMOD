package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.entity.effect.EntityEarthCrack;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.util.MovingObjectPosition;

public class SpellEarthSwallow extends Spell {
   private final List<LivingEntity> targets = new ArrayList<>();
   private float range = 48.0F;
   private float radius = 6.0F;
   private DamageProfile damageProfile = DamageProfiles.EARTH_CRACK;
   private Rule<Float>[] rules = new Rule[2];

   public SpellEarthSwallow(SpellType type, SpellSet set) {
      super(type, set);
   }

   @Override
   public Spell init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      this.damageProfile = this.damageProfile.init(entry, key.add("damageProfile"), getter);
      this.rules[0] = getter.apply(key.add("range"));
      this.rules[1] = getter.apply(key.add("radius"));
      return super.init(entry, key, getter);
   }

   @Override
   public boolean canTrigger(LivingEntity caster) {
      if (caster.worldObj.isRemote) {
         return true;
      }

      this.collectTargets(caster);
      return !this.targets.isEmpty();
   }

   @Override
   public void onTrigger(LivingEntity caster) {
      if (!caster.worldObj.isRemote) {
         if (this.targets.isEmpty()) {
            this.collectTargets(caster);
         }

         for (LivingEntity entity : this.targets) {
            EntityEarthCrack crack = new EntityEarthCrack(caster.worldObj, caster, entity, this.damageProfile);
            caster.worldObj.spawnEntityInWorld(crack);
            this.dispatchSoundAtEntity(crack, SoundTrigger.START);
         }

         this.targets.clear();
      }
   }

   private void collectTargets(LivingEntity caster) {
      MovingObjectPosition mop = Raytrace.rayTrace(caster, this.range * this.rules[0].get(), 0, 1.0F);
      if (mop != null && mop.hitVec != null) {
         double x = mop.hitVec.xCoord;
         double y = mop.hitVec.yCoord;
         double z = mop.hitVec.zCoord;
         float r = this.radius * this.rules[1].get();
         AABB aabb = AABB.getBoundingBox(x - r, y - r, z - r, x + r, y + r, z + r);

         for (LivingEntity entity : caster.worldObj.getEntitiesWithinAABB(LivingEntity.class, aabb)) {
            if (entity != caster && entity.isEntityAlive() && !entity.isOnSameTeam(caster) && this.canTarget(caster, entity)) {
               this.targets.add(entity);
            }
         }
      }
   }

   private boolean canTarget(LivingEntity caster, LivingEntity entity) {
      return !(entity instanceof EntitySpellDuplicate)
         && (!(caster instanceof EntitySpellDuplicate) || !((EntitySpellDuplicate)caster).isOwner(entity))
         && !SHHelper.isEarthCrackTarget(entity);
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
      } else if (name.equals("range") && next == JsonToken.NUMBER) {
         this.range = (float)in.nextDouble();
      } else if (name.equals("radius") && next == JsonToken.NUMBER) {
         this.radius = (float)in.nextDouble();
      } else {
         super.read(in, name, next);
      }
   }

   public static class Type extends SpellType {
      public Type(int useCooldown, String sequence, boolean duplicate) {
         super(useCooldown, sequence, duplicate, SpellEarthSwallow::new);
      }

      @Override
      public void registerRules(Modifier modifier, PathJoiner key, BiFunction<PathJoiner, Boolean, Rule<Float>> factory) {
         super.registerRules(modifier, key, factory);
         DamageProfile.registerRules(modifier, key.add("damageProfile"), factory);
         factory.apply(key.add("range"), false);
         factory.apply(key.add("radius"), false);
      }
   }
}
