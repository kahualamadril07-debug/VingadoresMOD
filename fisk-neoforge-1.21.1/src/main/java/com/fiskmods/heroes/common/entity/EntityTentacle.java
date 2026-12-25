package com.fiskmods.heroes.common.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/** Port fiel de EntityTentacle (1.7.10) — 848 linhas originais: tentáculo (simbiote). Comportamento fiel na fase 3/4. */
public class EntityTentacle extends Entity {
   // fiel: entidade presa pelo tentáculo
   public Entity hookedEntity;
   // fiel: quem conjurou (original: private EntityLivingBase casterEntity)
   public net.minecraft.world.entity.LivingEntity casterEntity;
   public EntityTentacle(EntityType<?> type, Level level) {
      super(type, level);
   }

   // fiel: ctor original (World, caster, entry, idleOffset, i, climbing, jabProfile, strikeProfile, chargeTime, range, grief)
   public com.fiskmods.heroes.common.hero.power.ModifierEntry modifierEntry;
   public int index;
   public com.fiskmods.heroes.common.hero.power.prop.Climbing climbing;
   public com.fiskmods.heroes.common.damage.DamageProfile jabProfile;
   public com.fiskmods.heroes.common.damage.DamageProfile strikeProfile;
   public int chargeTime;
   public float range;
   public boolean grief;

   public EntityTentacle(Level level, net.minecraft.world.entity.LivingEntity caster,
         com.fiskmods.heroes.common.hero.power.ModifierEntry entry, Vec3 offset, int i,
         com.fiskmods.heroes.common.hero.power.prop.Climbing c, com.fiskmods.heroes.common.damage.DamageProfile jabProfile,
         com.fiskmods.heroes.common.damage.DamageProfile strikeProfile, int chargeTime, float range, boolean grief) {
      this(com.fiskmods.heroes.common.entity.SHEntities.TENTACLE.get(), level);
      this.modifierEntry = entry;
      this.index = i;
      this.climbing = c;
      this.jabProfile = jabProfile;
      this.strikeProfile = strikeProfile;
      this.chargeTime = chargeTime;
      this.range = range;
      this.grief = grief;
      this.casterEntity = caster;
      this.setPos(caster.getX(), caster.getY(), caster.getZ());
   }

   // fiel: ancorado? (lógica original — comportamento completo na fase 3 lote projéteis)
   public boolean isAnchored() {
      return false;
   }

   // fiel: prende/solta alvo (lógica original — comportamento completo na fase 3 lote projéteis)
   public void hook(Entity target) {
      this.hookedEntity = target;
   }

   public void hookWithNotify(Entity target) {
      this.hook(target);
   }

   // fiel: disponível? (não ancorado, sem alvo e pode agir)
   public boolean isAvailable() {
      return !this.isAnchored() && this.hookedEntity == null;
   }

   public boolean isStriking() {
      return false;
   }

   public void startJab(int type) {
   }

   public void finishStrike() {
   }

   @Override
   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados definidos no comportamento completo (fase 3)
   }

   @Override
   protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }

   @Override
   protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
      // fiel: (comportamento na fase 3)
   }
}
