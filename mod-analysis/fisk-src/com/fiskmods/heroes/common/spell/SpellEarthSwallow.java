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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;

public class SpellEarthSwallow extends Spell {
   private final List<EntityLivingBase> targets = new ArrayList<>();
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
   public boolean canTrigger(EntityLivingBase caster) {
      if (caster.field_70170_p.field_72995_K) {
         return true;
      }

      this.collectTargets(caster);
      return !this.targets.isEmpty();
   }

   @Override
   public void onTrigger(EntityLivingBase caster) {
      if (!caster.field_70170_p.field_72995_K) {
         if (this.targets.isEmpty()) {
            this.collectTargets(caster);
         }

         for (EntityLivingBase entity : this.targets) {
            EntityEarthCrack crack = new EntityEarthCrack(caster.field_70170_p, caster, entity, this.damageProfile);
            caster.field_70170_p.func_72838_d(crack);
            this.dispatchSoundAtEntity(crack, SoundTrigger.START);
         }

         this.targets.clear();
      }
   }

   private void collectTargets(EntityLivingBase caster) {
      MovingObjectPosition mop = Raytrace.rayTrace(caster, this.range * this.rules[0].get(), 0, 1.0F);
      if (mop != null && mop.field_72307_f != null) {
         double x = mop.field_72307_f.field_72450_a;
         double y = mop.field_72307_f.field_72448_b;
         double z = mop.field_72307_f.field_72449_c;
         float r = this.radius * this.rules[1].get();
         AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(x - r, y - r, z - r, x + r, y + r, z + r);

         for (EntityLivingBase entity : caster.field_70170_p.func_72872_a(EntityLivingBase.class, aabb)) {
            if (entity != caster && entity.func_70089_S() && !entity.func_142014_c(caster) && this.canTarget(caster, entity)) {
               this.targets.add(entity);
            }
         }
      }
   }

   private boolean canTarget(EntityLivingBase caster, EntityLivingBase entity) {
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
