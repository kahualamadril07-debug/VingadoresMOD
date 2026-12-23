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
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.io.IOException;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.common.command.IEntitySelector;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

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
      if (!caster.worldObj.isRemote && this.pushPower > 0.0F) {
         double range = 34.0;
         Vec3 look = caster.getLook(1.0F);
         AABB bounds = caster.boundingBox
            .addCoord(look.xCoord * range, look.yCoord * range, look.zCoord * range)
            .expand(1.0, 1.0, 1.0);
         List<Entity> list = caster.worldObj.getEntitiesWithinAABBExcludingEntity(caster, bounds, IEntitySelector.selectAnything);
         LivingEntity realCaster = SHHelper.filterDuplicate(caster);
         float push = this.pushPower * this.pushPowerRule.get();

         for (Entity entity : list) {
            if (this.canTarget(caster, entity)) {
               Vec3 vec3 = look.normalize();
               Vec3 vec31 = Vec3.createVectorHelper(
                  entity.posX - caster.posX,
                  entity.boundingBox.minY + entity.getEyeHeight() - (caster.posY + caster.getEyeHeight()),
                  entity.posZ - caster.posZ
               );
               double d0 = vec31.lengthVector();
               double d1 = vec3.dotProduct(vec31.normalize());
               if (d1 > 1.0 - 0.9 / d0 && caster.canEntityBeSeen(entity)) {
                  double d = Math.pow(entity.getDistanceToEntity(caster), 0.25) / 2.0;
                  if (d < 1.2 * push) {
                     if (entity instanceof LivingEntity) {
                        entity.hurtResistantTime = 0;
                        this.damageProfile.apply(entity, realCaster, ModDamageSources.MAGIC.apply(realCaster), (float)(1.0 / d), false);
                     }

                     d /= push;
                     entity.motionX = entity.motionX + look.xCoord / d;
                     entity.motionY = entity.motionY + look.yCoord / d;
                     entity.motionZ = entity.motionZ + look.zCoord / d;
                  }
               }
            }
         }
      } else {
         this.spawnParticle(caster);
      }
   }

   private boolean canTarget(LivingEntity caster, Entity entity) {
      return !(entity instanceof EntitySpellDuplicate) && (!(caster instanceof EntitySpellDuplicate) || !((EntitySpellDuplicate)caster).isOwner(entity));
   }

   @SideOnly(Side.CLIENT)
   private void spawnParticle(LivingEntity caster) {
      int hex = HeroRenderProp.getHex(HeroTracker.iter(caster), caster, RenderPropSpellcasting.class, t -> t.colorAtmosphere, 16744448);
      Minecraft.getMinecraft()
         .effectRenderer
         .addEffect(
            new EntitySHSpellWaveFX(
               caster.worldObj,
               caster.posX,
               caster.posY + caster.getEyeHeight(),
               caster.posZ,
               caster.getLookVec(),
               SHRenderHelper.hexToRGB(hex)
            )
         );
   }

   @Override
   public TargetPoint getTargetPoint(LivingEntity caster) {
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
