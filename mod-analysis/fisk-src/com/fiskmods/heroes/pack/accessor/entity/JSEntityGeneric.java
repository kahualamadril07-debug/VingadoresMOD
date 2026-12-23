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
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;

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
      return JSWorld.wrap(this.entity.field_70170_p);
   }

   @Override
   public int getAir() {
      return this.entity.func_70086_ai();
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
      return this.entity.func_85032_ar();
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
   public double eyeHeight() {
      return this.entity.func_70047_e();
   }

   @Override
   public double posZ() {
      return this.entity.field_70161_v;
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
      return this.entity.field_70159_w;
   }

   @Override
   public double motionY() {
      return this.entity.field_70181_x;
   }

   @Override
   public double motionZ() {
      return this.entity.field_70179_y;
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
      return this.entity.field_70125_A;
   }

   @Override
   public double rotYaw() {
      return this.entity.field_70177_z;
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
      return (this.entity.field_70173_aa + ClientRenderHandler.renderTick) / ticks % 1.0;
   }

   @Override
   public void playSound(String sound, double volume, double pitch) {
      this.entity.func_85030_a(sound, (float)volume, (float)pitch);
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

      if (!(obj instanceof JSEntityGeneric)) {
         return false;
      }

      JSEntityGeneric other = (JSEntityGeneric)obj;
      return this.entity == other.entity;
   }
}
