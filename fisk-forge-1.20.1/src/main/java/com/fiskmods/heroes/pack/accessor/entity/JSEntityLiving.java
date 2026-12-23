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
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.EntityList;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.EnumCreatureAttribute;
import net.minecraft.world.level.entity.player.Player;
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
      return JSWorld.wrap(this.entity.worldObj);
   }

   @Override
   public JSItem getEquipmentInSlot(int slot) {
      return JSItem.wrap(this.entity.getEquipmentInSlot(slot));
   }

   @Override
   public JSItem getHeldItem() {
      return JSItem.wrap(this.entity.getHeldItem());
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
   public boolean isChild() {
      return this.entity.isChild();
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
      return this.entity.isEntityInvulnerable() || FTHelper.isFiskTagActive(this.entity.worldObj) && FTHelper.hasDamageCooldown(this.entity);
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
      return this.entity.getCreatureAttribute() == EnumCreatureAttribute.ARTHROPOD;
   }

   @Override
   public boolean isUndead() {
      return this.entity.getCreatureAttribute() == EnumCreatureAttribute.UNDEAD;
   }

   @Override
   public boolean canSee(JSEntity other) {
      Entity e = AccessorType.getEntity(other);
      return e != null && this.entity.canEntityBeSeen(e);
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
   public double posZ() {
      return this.entity.posZ;
   }

   @Override
   public double eyeHeight() {
      return this.entity.getEyeHeight();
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
      return this.entity.posX - this.entity.prevPosX;
   }

   @Override
   public double motionY() {
      return this.entity.posY - this.entity.prevPosY;
   }

   @Override
   public double motionZ() {
      return this.entity.posZ - this.entity.prevPosZ;
   }

   @Override
   public JSVector3 motion() {
      return JSVector3.wrap(this.motionX(), this.motionY(), this.motionZ());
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
      return this.entity.rotationPitch;
   }

   @Override
   public double rotYaw() {
      return this.entity.rotationYaw;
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
         SHRenderHelper.interpolate(this.entity.rotationYaw, this.entity.prevRotationYaw),
         SHRenderHelper.interpolate(this.entity.rotationPitch, this.entity.prevRotationPitch)
      );
   }

   @Override
   public JSVector3 getLookVector() {
      float f1 = Mth.cos(-this.entity.rotationYaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = Mth.sin(-this.entity.rotationYaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -Mth.cos(-this.entity.rotationPitch * (float) (Math.PI / 180.0));
      float f4 = Mth.sin(-this.entity.rotationPitch * (float) (Math.PI / 180.0));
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
      return (this.entity.ticksExisted + ClientRenderHandler.renderTick) / ticks % 1.0;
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

      if (!(obj instanceof JSEntityLiving)) {
         return false;
      }

      JSEntityLiving other = (JSEntityLiving)obj;
      return this.entity == other.entity;
   }
}
