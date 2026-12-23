package com.fiskmods.heroes.pack.accessor.entity;

import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.common.damage.CustomDamageSourceSH;
import com.fiskmods.heroes.common.damage.CustomEntityDamageSourceSH;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.DataVarInterp;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.entity.player.EntityBookPlayer;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.pack.HeroPackHeroLoader;
import com.fiskmods.heroes.pack.JSHero;
import com.fiskmods.heroes.pack.accessor.JSItem;
import com.fiskmods.heroes.pack.accessor.JSTeam;
import com.fiskmods.heroes.pack.accessor.JSVector2;
import com.fiskmods.heroes.pack.accessor.JSVector3;
import com.fiskmods.heroes.pack.accessor.JSWorld;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.compat.FMLCommonHandler;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.Mth;

public class JSEntityLiving extends JSEntity {
   protected final LivingEntity entity;

   protected JSEntityLiving(LivingEntity entity) {
      this.entity = entity;
   }

   public static JSEntity wrap(LivingEntity entity) {
      return entity != null ? new JSEntityLiving(entity) : NULL;
   }

   @Override
   public boolean exists() {
      return true;
   }

   @Override
   public String type() {
      return AccessorType.LIVING.name();
   }

   @Override
   public boolean is(String type) {
      return super.is(type) || AccessorType.LIVING.matches(type) || AccessorType.get(type).is(this.entity);
   }

   @Override
   public JSEntity as(String type) {
      return !super.is(type) && !AccessorType.LIVING.matches(type) ? AccessorType.get(type).as(this.entity) : this;
   }

   @Override
   public JSWorld world() {
      return JSWorld.wrap(this.entity.level);
   }

   @Override
   public JSItem getItemBySlot(int slot) {
      return JSItem.wrap(this.entity.getItemBySlot(slot));
   }

   @Override
   public JSItem getMainHandItem() {
      return JSItem.wrap(this.entity.getMainHandItem());
   }

   @Override
   public boolean hasPotionEffect(int id) {
      return this.entity.isPotionActive(id);
   }

   @Override
   public boolean hasStatusEffect(String key) {
      return StatusEffect.has(this.entity, StatEffect.getEffectFromName(key));
   }

   @Override
   public double getHealth() {
      return this.entity.getHealth();
   }

   @Override
   public double getMaxHealth() {
      return this.entity.getMaxHealth();
   }

   @Override
   public double getAbsorptionAmount() {
      return this.entity.getAbsorptionAmount();
   }

   @Override
   public int getAir() {
      return this.entity.getAir();
   }

   @Override
   public boolean isBaby() {
      return this.entity.isBaby();
   }

   @Override
   public boolean isShiftKeyDown() {
      return this.entity.isShiftKeyDown();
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
      return this.entity.isAlive();
   }

   @Override
   public boolean isInvulnerable() {
      return this.entity.isInvulnerableTo() || FTHelper.isFiskTagActive(this.entity.level) && FTHelper.hasDamageCooldown(this.entity);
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
   public boolean isPunching() {
      return this.entity.isSwingInProgress;
   }

   @Override
   public boolean isWearingFullSuit() {
      return HeroTracker.iter(this.entity) != null;
   }

   @Override
   public boolean isLivingEntity() {
      return true;
   }

   @Override
   public boolean isDisplayStand() {
      return DisplayEntity.isStatic(this.entity);
   }

   @Override
   public boolean isBookPlayer() {
      return FMLCommonHandler.instance().getSide().isClient() && this.isBookPlayerClient();
   }

   @SideOnly(Side.CLIENT)
   private boolean isBookPlayerClient() {
      return this.entity instanceof EntityBookPlayer;
   }

   @Override
   public boolean isPlayer() {
      return this.entity instanceof Player;
   }

   @Override
   public JSPlayer asPlayer() {
      return JSPlayer.wrapPlayer(this.entity);
   }

   @Override
   public boolean isArthropod() {
      return this.entity.getCreatureAttribute() == MobType.ARTHROPOD;
   }

   @Override
   public boolean isUndead() {
      return this.entity.getCreatureAttribute() == MobType.UNDEAD;
   }

   @Override
   public boolean canSee(JSEntity other) {
      Entity e = AccessorType.getEntity(other);
      return e != null && this.entity.canEntityBeSeen(e);
   }

   @Override
   public String getName() {
      return this.entity.getName();
   }

   @Override
   public String getUUID() {
      return this.entity.getUUID().toString();
   }

   @Override
   public String getEntityName() {
      return EntityType.getEntityString(this.entity);
   }

   @Override
   public int tickCount() {
      return this.entity.tickCount;
   }

   @Override
   public double posX() {
      return this.entity.getX();
   }

   @Override
   public double posY() {
      return this.entity.getBoundingBox().minY;
   }

   @Override
   public double posZ() {
      return this.entity.getZ();
   }

   @Override
   public double eyeHeight() {
      return this.entity.getEyeHeight();
   }

   @Override
   public JSVector3 pos() {
      return JSVector3.wrap(this.getX()(), this.getY()(), this.getZ()());
   }

   @Override
   public JSVector3 eyePos() {
      return JSVector3.wrap(this.entity.getX(), this.entity.getY() + this.entity.getEyeHeight(), this.entity.getZ());
   }

   @Override
   public double motionX() {
      return this.entity.getX() - this.entity.xo;
   }

   @Override
   public double motionY() {
      return this.entity.getY() - this.entity.yo;
   }

   @Override
   public double motionZ() {
      return this.entity.getZ() - this.entity.zo;
   }

   @Override
   public JSVector3 motion() {
      return JSVector3.wrap(this.getDeltaMovement().x(), this.getDeltaMovement().y(), this.getDeltaMovement().z());
   }

   @Override
   public JSVector3 motionInterpolated() {
      return FMLCommonHandler.instance().getSide().isClient() ? this.motionInterpolatedClient() : this.motion();
   }

   @SideOnly(Side.CLIENT)
   private JSVector3 motionInterpolatedClient() {
      return JSVector3.wrap(SHClientUtils.getMotion(this.entity));
   }

   @Override
   public double rotPitch() {
      return this.entity.xRot;
   }

   @Override
   public double rotYaw() {
      return this.entity.yRot;
   }

   @Override
   public double rotBodyYaw() {
      return this.entity.renderYawOffset;
   }

   @Override
   public double rotBodyYawInterpolated() {
      return FMLCommonHandler.instance().getSide().isClient() ? this.rotBodyYawInterpolatedClient() : this.rotBodyYaw();
   }

   @SideOnly(Side.CLIENT)
   private double rotBodyYawInterpolatedClient() {
      return SHRenderHelper.interpolate(this.entity.renderYawOffset, this.entity.prevRenderYawOffset);
   }

   @Override
   public JSVector2 rotation() {
      return JSVector2.wrap(this.rotPitch(), this.rotYaw());
   }

   @Override
   public JSVector2 rotationInterpolated() {
      return FMLCommonHandler.instance().getSide().isClient() ? this.rotationInterpolatedClient() : this.rotation();
   }

   @SideOnly(Side.CLIENT)
   private JSVector2 rotationInterpolatedClient() {
      return JSVector2.wrap(
         SHRenderHelper.interpolate(this.entity.yRot, this.entity.yRotO),
         SHRenderHelper.interpolate(this.entity.xRot, this.entity.xRotO)
      );
   }

   @Override
   public JSVector3 getLookVector() {
      float f1 = Mth.cos(-this.entity.yRot * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = Mth.sin(-this.entity.yRot * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -Mth.cos(-this.entity.xRot * (float) (Math.PI / 180.0));
      float f4 = Mth.sin(-this.entity.xRot * (float) (Math.PI / 180.0));
      return JSVector3.wrap(f2 * f3, f4, f1 * f3);
   }

   @Override
   public double getPunchTimer() {
      float f1 = this.entity.swingProgress - this.entity.prevSwingProgress;
      if (f1 < 0.0F) {
         f1++;
      }

      return this.entity.prevSwingProgress + f1;
   }

   @Override
   public double getPunchTimerInterpolated() {
      return FMLCommonHandler.instance().getSide().isClient() ? this.getPunchTimerInterpolatedClient() : this.getPunchTimer();
   }

   @SideOnly(Side.CLIENT)
   private double getPunchTimerInterpolatedClient() {
      return this.entity.getSwingProgress(ClientRenderHandler.renderTick);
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
      return (this.entity.tickCount + ClientRenderHandler.renderTick) / ticks % 1.0;
   }

   @Override
   public void playSound(String sound, double volume, double pitch) {
      this.entity.playSound(sound, (float)volume, (float)pitch);
   }

   @Override
   public JSTeam team() {
      return JSTeam.wrap(this.entity.getTeam());
   }

   @Override
   public void hurt(JSHero hero, String damageProfile, String deathMessage, float amount) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.level.isClientSide) {
         profile.apply(this.entity, null, new CustomDamageSourceSH(deathMessage), amount, false);
      }
   }

   @Override
   public void hurtByAttacker(JSHero hero, String damageProfile, String deathMessage, float amount, JSEntity attacker) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.level.isClientSide) {
         Entity e = AccessorType.getEntity(attacker);
         profile.apply(this.entity, e, new CustomEntityDamageSourceSH(e, deathMessage), amount, false);
      }
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == this) {
         return true;
      }

      if (!(obj instanceof JSEntityLiving)) {
         return false;
      }

      JSEntityLiving other = (JSEntityLiving)obj;
      return this.entity == other.entity;
   }
}
