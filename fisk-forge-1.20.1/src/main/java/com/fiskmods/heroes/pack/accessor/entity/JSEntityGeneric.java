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
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.EntityList;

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
      return JSWorld.wrap(this.entity.worldObj);
   }

   @Override
   public int getAir() {
      return this.entity.getAir();
   }

   @Override
   public boolean isSneaking() {
      return this.entity.isSneaking();
   }

   @Override
   public boolean isSprinting() {
      return this.entity.isSprinting();
   }

   @Override
   public boolean isBurning() {
      return this.entity.isBurning();
   }

   @Override
   public boolean isOnGround() {
      return this.entity.onGround;
   }

   @Override
   public boolean isAlive() {
      return this.entity.isEntityAlive();
   }

   @Override
   public boolean isInvulnerable() {
      return this.entity.isEntityInvulnerable();
   }

   @Override
   public boolean isInWater() {
      return this.entity.isInWater();
   }

   @Override
   public boolean isWet() {
      return this.entity.isWet();
   }

   @Override
   public String getName() {
      return this.entity.getCommandSenderName();
   }

   @Override
   public String getUUID() {
      return this.entity.getUniqueID().toString();
   }

   @Override
   public String getEntityName() {
      return EntityType.getEntityString(this.entity);
   }

   @Override
   public int ticksExisted() {
      return this.entity.ticksExisted;
   }

   @Override
   public double posX() {
      return this.entity.posX;
   }

   @Override
   public double posY() {
      return this.entity.boundingBox.minY;
   }

   @Override
   public double eyeHeight() {
      return this.entity.getEyeHeight();
   }

   @Override
   public double posZ() {
      return this.entity.posZ;
   }

   @Override
   public JSVector3 pos() {
      return JSVector3.wrap(this.posX(), this.posY(), this.posZ());
   }

   @Override
   public JSVector3 eyePos() {
      return JSVector3.wrap(this.entity.posX, this.entity.posY + this.entity.getEyeHeight(), this.entity.posZ);
   }

   @Override
   public double motionX() {
      return this.entity.motionX;
   }

   @Override
   public double motionY() {
      return this.entity.motionY;
   }

   @Override
   public double motionZ() {
      return this.entity.motionZ;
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
      return this.entity.rotationPitch;
   }

   @Override
   public double rotYaw() {
      return this.entity.rotationYaw;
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
      return DataVar.getJSWrappedDataValue(key, this.entity, d -> d instanceof DataVarInterp ? ((DataVarInterp)d).interpolate(this.entity) : d.get(this.entity));
   }

   @Override
   public double loop(double ticks) {
      return FMLCommonHandler.instance().getSide().isClient() ? this.loopClient(ticks) : 0.0;
   }

   @SideOnly(Side.CLIENT)
   private double loopClient(double ticks) {
      return (this.entity.ticksExisted + ClientRenderHandler.renderTick) / ticks % 1.0;
   }

   @Override
   public void playSound(String sound, double volume, double pitch) {
      this.entity.playSound(sound, (float)volume, (float)pitch);
   }

   @Override
   public void hurt(JSHero hero, String damageProfile, String deathMessage, float amount) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.worldObj.isRemote) {
         profile.apply(this.entity, null, new CustomDamageSourceSH(deathMessage), amount, false);
      }
   }

   @Override
   public void hurtByAttacker(JSHero hero, String damageProfile, String deathMessage, float amount, JSEntity attacker) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.worldObj.isRemote) {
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

      JSEntityGeneric other = (JSEntityGeneric)obj;
      return this.entity == other.entity;
   }
}
