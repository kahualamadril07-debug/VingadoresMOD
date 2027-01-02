package com.fiskmods.heroes.pack.accessor.entity;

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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de JSEntityLiving (1.7.10): accessor JS de entidade viva.
 *  NOTA (1.21.1): slots de equipamento
 *  0=mao, 1-4=pesco/perna/peito/cabeca (ordem 1.7) mapeados p/ EquipmentSlot. */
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
      return JSWorld.wrap(this.entity.level());
   }

   @Override
   public JSItem getEquipmentInSlot(int slot) {
      ItemStack stack = switch (slot) {
         case 0 -> this.entity.getMainHandItem();
         case 1 -> this.entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET);
         case 2 -> this.entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS);
         case 3 -> this.entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
         case 4 -> this.entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
         default -> ItemStack.EMPTY;
      };
      return JSItem.wrap(stack);
   }

   @Override
   public JSItem getHeldItem() {
      return JSItem.wrap(this.entity.getMainHandItem());
   }

   @Override
   public boolean hasPotionEffect(int id) {
      // NOTA (1.21.1): id numerico 1.7 resolvido via registro de efeitos (getHolder)
      return BuiltInRegistries.MOB_EFFECT.getHolder(id)
         .map(holder -> this.entity.hasEffect(holder))
         .orElse(false);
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
      return this.entity.getAirSupply();
   }

   @Override
   public boolean isChild() {
      return this.entity instanceof net.minecraft.world.entity.AgeableMob ageable && ageable.isBaby();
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
      return this.entity.isInvulnerable()
         || com.fiskmods.fisktag.util.FTHelper.isFiskTagActive(this.entity.level())
            && com.fiskmods.fisktag.util.FTHelper.hasDamageCooldown(this.entity);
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
   public boolean isPunching() {
      return this.entity.swinging;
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
      return FMLEnvironment.dist == Dist.CLIENT && this.isBookPlayerClient();
   }

   @OnlyIn(Dist.CLIENT)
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
      return this.entity.getType().is(EntityTypeTags.ARTHROPOD);
   }

   @Override
   public boolean isUndead() {
      return this.entity.getType().is(EntityTypeTags.UNDEAD);
   }

   @Override
   public boolean canSee(JSEntity other) {
      Entity e = AccessorType.getEntity(other);
      return e != null && this.entity.hasLineOfSight(e);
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
   public double posZ() {
      return this.entity.getZ();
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
      return JSVector3.wrap(this.motionX(), this.motionY(), this.motionZ());
   }

   @Override
   public JSVector3 motionInterpolated() {
      return FMLEnvironment.dist == Dist.CLIENT ? this.motionInterpolatedClient() : this.motion();
   }

   @OnlyIn(Dist.CLIENT)
   private JSVector3 motionInterpolatedClient() {
      return JSVector3.wrap(SHClientUtils.getMotion(this.entity));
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
   public double rotBodyYaw() {
      return this.entity.yBodyRot;
   }

   @Override
   public double rotBodyYawInterpolated() {
      return FMLEnvironment.dist == Dist.CLIENT ? this.rotBodyYawInterpolatedClient() : this.rotBodyYaw();
   }

   @OnlyIn(Dist.CLIENT)
   private double rotBodyYawInterpolatedClient() {
      return SHRenderHelper.interpolate(this.entity.yBodyRot, this.entity.yBodyRotO);
   }

   @Override
   public JSVector2 rotation() {
      return JSVector2.wrap(this.rotPitch(), this.rotYaw());
   }

   @Override
   public JSVector2 rotationInterpolated() {
      return FMLEnvironment.dist == Dist.CLIENT ? this.rotationInterpolatedClient() : this.rotation();
   }

   @OnlyIn(Dist.CLIENT)
   private JSVector2 rotationInterpolatedClient() {
      return JSVector2.wrap(
         SHRenderHelper.interpolate(this.entity.getYRot(), this.entity.yRotO),
         SHRenderHelper.interpolate(this.entity.getXRot(), this.entity.xRotO)
      );
   }

   @Override
   public JSVector3 getLookVector() {
      float f1 = Mth.sin(-this.entity.getYRot() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = Mth.cos(-this.entity.getYRot() * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -Mth.sin(-this.entity.getXRot() * (float) (Math.PI / 180.0));
      float f4 = Mth.cos(-this.entity.getXRot() * (float) (Math.PI / 180.0));
      return JSVector3.wrap(f2 * f3, f4, f1 * f3);
   }

   @Override
   public double getPunchTimer() {
      // NOTA (1.21.1): swingTimeO nao existe no LivingEntity moderno; retorna swingTime (ticks desde o inicio do swing)
      return this.entity.swingTime;
   }

   @Override
   public double getPunchTimerInterpolated() {
      return FMLEnvironment.dist == Dist.CLIENT ? this.getPunchTimerInterpolatedClient() : this.getPunchTimer();
   }

   @OnlyIn(Dist.CLIENT)
   private double getPunchTimerInterpolatedClient() {
      return this.entity.getAttackAnim(ClientRenderHandler.renderTick);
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
         this.entity.level().playSound(null, this.entity.getX(), this.entity.getY(), this.entity.getZ(), event, net.minecraft.sounds.SoundSource.PLAYERS, (float) volume, (float) pitch);
      }
   }

   @Override
   public JSTeam team() {
      return JSTeam.wrap(this.entity.getTeam());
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

      if (!(obj instanceof JSEntityLiving)) {
         return false;
      }

      JSEntityLiving other = (JSEntityLiving) obj;
      return this.entity == other.entity;
   }
}
