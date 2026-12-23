package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.client.particle.EntitySHSpellWaveFX;
import com.fiskmods.heroes.client.render.hero.property.HeroRenderProp;
import com.fiskmods.heroes.client.render.hero.property.RenderPropSpellcasting;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.interaction.Interaction;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.io.IOException;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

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
   public void onTrigger(EntityLivingBase caster) {
      if (!caster.field_70170_p.field_72995_K && this.pushPower > 0.0F) {
         double range = 34.0;
         Vec3 look = caster.func_70676_i(1.0F);
         AxisAlignedBB bounds = caster.field_70121_D
            .func_72321_a(look.field_72450_a * range, look.field_72448_b * range, look.field_72449_c * range)
            .func_72314_b(1.0, 1.0, 1.0);
         List<Entity> list = caster.field_70170_p.func_94576_a(caster, bounds, IEntitySelector.field_94557_a);
         EntityLivingBase realCaster = SHHelper.filterDuplicate(caster);
         float push = this.pushPower * this.pushPowerRule.get();

         for (Entity entity : list) {
            if (this.canTarget(caster, entity)) {
               Vec3 vec3 = look.func_72432_b();
               Vec3 vec31 = Vec3.func_72443_a(
                  entity.field_70165_t - caster.field_70165_t,
                  entity.field_70121_D.field_72338_b + entity.func_70047_e() - (caster.field_70163_u + caster.func_70047_e()),
                  entity.field_70161_v - caster.field_70161_v
               );
               double d0 = vec31.func_72433_c();
               double d1 = vec3.func_72430_b(vec31.func_72432_b());
               if (d1 > 1.0 - 0.9 / d0 && caster.func_70685_l(entity)) {
                  double d = Math.pow(entity.func_70032_d(caster), 0.25) / 2.0;
                  if (d < 1.2 * push) {
                     if (entity instanceof EntityLivingBase) {
                        entity.field_70172_ad = 0;
                        this.damageProfile.apply(entity, realCaster, ModDamageSources.MAGIC.apply(realCaster), (float)(1.0 / d), false);
                     }

                     d /= push;
                     entity.field_70159_w = entity.field_70159_w + look.field_72450_a / d;
                     entity.field_70181_x = entity.field_70181_x + look.field_72448_b / d;
                     entity.field_70179_y = entity.field_70179_y + look.field_72449_c / d;
                  }
               }
            }
         }
      } else {
         this.spawnParticle(caster);
      }
   }

   private boolean canTarget(EntityLivingBase caster, Entity entity) {
      return !(entity instanceof EntitySpellDuplicate) && (!(caster instanceof EntitySpellDuplicate) || !((EntitySpellDuplicate)caster).isOwner(entity));
   }

   @SideOnly(Side.CLIENT)
   private void spawnParticle(EntityLivingBase caster) {
      int hex = HeroRenderProp.getHex(HeroTracker.iter(caster), caster, RenderPropSpellcasting.class, t -> t.colorAtmosphere, 16744448);
      Minecraft.func_71410_x()
         .field_71452_i
         .func_78873_a(
            new EntitySHSpellWaveFX(
               caster.field_70170_p,
               caster.field_70165_t,
               caster.field_70163_u + caster.func_70047_e(),
               caster.field_70161_v,
               caster.func_70040_Z(),
               SHRenderHelper.hexToRGB(hex)
            )
         );
   }

   @Override
   public TargetPoint getTargetPoint(EntityLivingBase caster) {
      return Interaction.TARGET_ALL;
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
