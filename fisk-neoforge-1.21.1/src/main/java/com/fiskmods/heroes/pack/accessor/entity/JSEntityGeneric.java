package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.heroes.common.damage.CustomDamageSourceSH;
import com.fiskmods.heroes.common.damage.CustomEntityDamageSourceSH;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.DataVarInterp;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.pack.HeroPackHeroLoader;
import com.fiskmods.heroes.pack.JSHero;
import com.fiskmods.heroes.pack.accessor.JSVector2;
import com.fiskmods.heroes.pack.accessor.JSVector3;
import com.fiskmods.heroes.pack.accessor.JSWorld;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de JSEntityGeneric (1.7.10): accessor JS de entidade generica (nao-viva). */
public class JSEntityGeneric extends JSEntity {
   protected final Entity entity;

   protected JSEntityGeneric(Entity entity) {
      this.entity = entity;
   }

   public static JSEntity wrap(Entity entity) {
      return entity != null ? new JSEntityGeneric(entity) : NULL;
   }

   @Override
   public boolean exists() {
      return true;
   }

   @Override
   public boolean is(String type) {
      return super.is(type) || AccessorType.get(type).is(this.entity);
   }

   @Override
   public JSEntity as(String type) {
      return super.is(type) ? this : AccessorType.get(type).as(this.entity);
   }

   @Override
   public JSWorld world() {
      return JSWorld.wrap(this.entity.level());
   }

   @Override
   public int getAir() {
      return this.entity.getAirSupply();
   }

   @Override
   public boolean isSneaking() {
      return this.entity.isCrouching();
   }

   @Override
   public boolean isSprinting() {
      return this.entity.isSprinting();
   }

   @Override
   public boolean isBurning() {
      return this.entity.isOnFire();
   }

   @Override
   public boolean isOnGround() {
      return this.entity.onGround();
   }

   @Override
   public boolean isAlive() {
      return this.entity.isAlive();
   }

   @Override
   public boolean isInvulnerable() {
      return this.entity.isInvulnerable();
   }

   @Override
   public boolean isInWater() {
      return this.entity.isInWater();
   }

   @Override
   public boolean isWet() {
      return this.entity.isInWaterOrRain();
   }

   @Override
   public String getName() {
      return this.entity.getName().getString();
   }

   @Override
   public String getUUID() {
      return this.entity.getUUID().toString();
   }

   @Override
   public String getEntityName() {
      return BuiltInRegistries.ENTITY_TYPE.getKey(this.entity.getType()).toString();
   }

   @Override
   public int ticksExisted() {
      return this.entity.tickCount;
   }

   @Override
   public double posX() {
      return this.entity.getX();
   }

   @Override
   public double posY() {
      return this.entity.getY();
   }

   @Override
   public double eyeHeight() {
      return this.entity.getEyeHeight();
   }

   @Override
   public double posZ() {
      return this.entity.getZ();
   }

   @Override
   public JSVector3 pos() {
      return JSVector3.wrap(this.posX(), this.posY(), this.posZ());
   }

   @Override
   public JSVector3 eyePos() {
      return JSVector3.wrap(this.entity.getX(), this.entity.getY() + this.entity.getEyeHeight(), this.entity.getZ());
   }

   @Override
   public double motionX() {
      return this.entity.getDeltaMovement().x;
   }

   @Override
   public double motionY() {
      return this.entity.getDeltaMovement().y;
   }

   @Override
   public double motionZ() {
      return this.entity.getDeltaMovement().z;
   }

   @Override
   public JSVector3 motion() {
      return JSVector3.wrap(this.motionX(), this.motionY(), this.motionZ());
   }

   @Override
   public JSVector3 motionInterpolated() {
      return this.motion();
   }

   @Override
   public double rotPitch() {
      return this.entity.getXRot();
   }

   @Override
   public double rotYaw() {
      return this.entity.getYRot();
   }

   @Override
   public JSVector2 rotation() {
      return JSVector2.wrap(this.rotPitch(), this.rotYaw());
   }

   @Override
   public Object getData(String key) {
      return DataVar.getJSWrappedDataValue(key, this.entity, d -> d.get(this.entity));
   }

   @Override
   public Object getInterpolatedData(String key) {
      return DataVar.getJSWrappedDataValue(key, this.entity, d -> d instanceof DataVarInterp ? ((DataVarInterp) d).interpolate(this.entity) : d.get(this.entity));
   }

   @Override
   public double loop(double ticks) {
      return FMLEnvironment.dist == Dist.CLIENT ? this.loopClient(ticks) : 0.0;
   }

   @OnlyIn(Dist.CLIENT)
   private double loopClient(double ticks) {
      return (this.entity.tickCount + ClientRenderHandler.renderTick) / ticks % 1.0;
   }

   @Override
   public void playSound(String sound, double volume, double pitch) {
      var event = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.tryParse(sound));
      if (event != null) {
         Vec3 pos = this.entity.position();
         this.entity.level().playSound(null, pos.x, pos.y, pos.z, event, net.minecraft.sounds.SoundSource.PLAYERS, (float) volume, (float) pitch);
      }
   }

   @Override
   public void hurt(JSHero hero, String damageProfile, String deathMessage, float amount) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.level().isClientSide()) {
         profile.apply(this.entity, null, new CustomDamageSourceSH(deathMessage), amount, false);
      }
   }

   @Override
   public void hurtByAttacker(JSHero hero, String damageProfile, String deathMessage, float amount, JSEntity attacker) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.level().isClientSide()) {
         Entity e = AccessorType.getEntity(attacker);
         profile.apply(this.entity, e, new CustomEntityDamageSourceSH(e, deathMessage), amount, false);
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      }

      if (!(obj instanceof JSEntityGeneric)) {
         return false;
      }

      JSEntityGeneric other = (JSEntityGeneric) obj;
      return this.entity == other.entity;
   }
}
