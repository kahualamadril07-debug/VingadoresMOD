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
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;

public class JSEntityLiving extends JSEntity {
   protected final EntityLivingBase entity;

   protected JSEntityLiving(EntityLivingBase entity) {
      this.entity = entity;
   }

   public static JSEntity wrap(EntityLivingBase entity) {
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
      return JSWorld.wrap(this.entity.field_70170_p);
   }

   @Override
   public JSItem getEquipmentInSlot(int slot) {
      return JSItem.wrap(this.entity.func_71124_b(slot));
   }

   @Override
   public JSItem getHeldItem() {
      return JSItem.wrap(this.entity.func_70694_bm());
   }

   @Override
   public boolean hasPotionEffect(int id) {
      return this.entity.func_82165_m(id);
   }

   @Override
   public boolean hasStatusEffect(String key) {
      return StatusEffect.has(this.entity, StatEffect.getEffectFromName(key));
   }

   @Override
   public double getHealth() {
      return this.entity.func_110143_aJ();
   }

   @Override
   public double getMaxHealth() {
      return this.entity.func_110138_aP();
   }

   @Override
   public double getAbsorptionAmount() {
      return this.entity.func_110139_bj();
   }

   @Override
   public int getAir() {
      return this.entity.func_70086_ai();
   }

   @Override
   public boolean isChild() {
      return this.entity.func_70631_g_();
   }

   @Override
   public boolean isSneaking() {
      return this.entity.func_70093_af();
   }

   @Override
   public boolean isSprinting() {
      return this.entity.func_70051_ag();
   }

   @Override
   public boolean isBurning() {
      return this.entity.func_70027_ad();
   }

   @Override
   public boolean isOnGround() {
      return this.entity.field_70122_E;
   }

   @Override
   public boolean isAlive() {
      return this.entity.func_70089_S();
   }

   @Override
   public boolean isInvulnerable() {
      return this.entity.func_85032_ar() || FTHelper.isFiskTagActive(this.entity.field_70170_p) && FTHelper.hasDamageCooldown(this.entity);
   }

   @Override
   public boolean isInWater() {
      return this.entity.func_70090_H();
   }

   @Override
   public boolean isWet() {
      return this.entity.func_70026_G();
   }

   @Override
   public boolean isPunching() {
      return this.entity.field_82175_bq;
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
      return this.entity instanceof EntityPlayer;
   }

   @Override
   public JSPlayer asPlayer() {
      return JSPlayer.wrapPlayer(this.entity);
   }

   @Override
   public boolean isArthropod() {
      return this.entity.func_70668_bt() == EnumCreatureAttribute.ARTHROPOD;
   }

   @Override
   public boolean isUndead() {
      return this.entity.func_70668_bt() == EnumCreatureAttribute.UNDEAD;
   }

   @Override
   public boolean canSee(JSEntity other) {
      Entity e = AccessorType.getEntity(other);
      return e != null && this.entity.func_70685_l(e);
   }

   @Override
   public String getName() {
      return this.entity.func_70005_c_();
   }

   @Override
   public String getUUID() {
      return this.entity.func_110124_au().toString();
   }

   @Override
   public String getEntityName() {
      return EntityList.func_75621_b(this.entity);
   }

   @Override
   public int ticksExisted() {
      return this.entity.field_70173_aa;
   }

   @Override
   public double posX() {
      return this.entity.field_70165_t;
   }

   @Override
   public double posY() {
      return this.entity.field_70121_D.field_72338_b;
   }

   @Override
   public double posZ() {
      return this.entity.field_70161_v;
   }

   @Override
   public double eyeHeight() {
      return this.entity.func_70047_e();
   }

   @Override
   public JSVector3 pos() {
      return JSVector3.wrap(this.posX(), this.posY(), this.posZ());
   }

   @Override
   public JSVector3 eyePos() {
      return JSVector3.wrap(this.entity.field_70165_t, this.entity.field_70163_u + this.entity.func_70047_e(), this.entity.field_70161_v);
   }

   @Override
   public double motionX() {
      return this.entity.field_70165_t - this.entity.field_70169_q;
   }

   @Override
   public double motionY() {
      return this.entity.field_70163_u - this.entity.field_70167_r;
   }

   @Override
   public double motionZ() {
      return this.entity.field_70161_v - this.entity.field_70166_s;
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
      return this.entity.field_70125_A;
   }

   @Override
   public double rotYaw() {
      return this.entity.field_70177_z;
   }

   @Override
   public double rotBodyYaw() {
      return this.entity.field_70761_aq;
   }

   @Override
   public double rotBodyYawInterpolated() {
      return FMLCommonHandler.instance().getSide().isClient() ? this.rotBodyYawInterpolatedClient() : this.rotBodyYaw();
   }

   @SideOnly(Side.CLIENT)
   private double rotBodyYawInterpolatedClient() {
      return SHRenderHelper.interpolate(this.entity.field_70761_aq, this.entity.field_70760_ar);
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
         SHRenderHelper.interpolate(this.entity.field_70177_z, this.entity.field_70126_B),
         SHRenderHelper.interpolate(this.entity.field_70125_A, this.entity.field_70127_C)
      );
   }

   @Override
   public JSVector3 getLookVector() {
      float f1 = MathHelper.func_76134_b(-this.entity.field_70177_z * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f2 = MathHelper.func_76126_a(-this.entity.field_70177_z * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f3 = -MathHelper.func_76134_b(-this.entity.field_70125_A * (float) (Math.PI / 180.0));
      float f4 = MathHelper.func_76126_a(-this.entity.field_70125_A * (float) (Math.PI / 180.0));
      return JSVector3.wrap(f2 * f3, f4, f1 * f3);
   }

   @Override
   public double getPunchTimer() {
      float f1 = this.entity.field_70733_aJ - this.entity.field_70732_aI;
      if (f1 < 0.0F) {
         f1++;
      }

      return this.entity.field_70732_aI + f1;
   }

   @Override
   public double getPunchTimerInterpolated() {
      return FMLCommonHandler.instance().getSide().isClient() ? this.getPunchTimerInterpolatedClient() : this.getPunchTimer();
   }

   @SideOnly(Side.CLIENT)
   private double getPunchTimerInterpolatedClient() {
      return this.entity.func_70678_g(ClientRenderHandler.renderTick);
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
      return (this.entity.field_70173_aa + ClientRenderHandler.renderTick) / ticks % 1.0;
   }

   @Override
   public void playSound(String sound, double volume, double pitch) {
      this.entity.func_85030_a(sound, (float)volume, (float)pitch);
   }

   @Override
   public JSTeam team() {
      return JSTeam.wrap(this.entity.func_96124_cp());
   }

   @Override
   public void hurt(JSHero hero, String damageProfile, String deathMessage, float amount) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.field_70170_p.field_72995_K) {
         profile.apply(this.entity, null, new CustomDamageSourceSH(deathMessage), amount, false);
      }
   }

   @Override
   public void hurtByAttacker(JSHero hero, String damageProfile, String deathMessage, float amount, JSEntity attacker) {
      DamageProfile profile = HeroPackHeroLoader.getDamageProfile(hero, damageProfile);
      if (profile != null && !this.entity.field_70170_p.field_72995_K) {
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
