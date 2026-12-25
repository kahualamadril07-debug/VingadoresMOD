package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntitySpeedBlur (1.7.10): afterimage do velocista — estrutura fiel (anchorEntity/trail/fade);
 * original extends EntityLivingBase @SideOnly(CLIENT) — adaptado p/ Entity (1.21.1); render na fase 4.
 */
public class EntitySpeedBlur extends Entity {
   public LivingEntity anchorEntity;
   public JsonTrail trail = JsonTrail.DEFAULT;
   // fiel: contador de ticks da trilha (incrementado no onUpdate original;
   // o tick completo entra no lote de comportamento da entidade)
   public int progress;

   public EntitySpeedBlur(EntityType<?> type, Level level) {
      super(type, level);
   }

   // fiel: construtor original EntitySpeedBlur(World, EntityLivingBase)
   public EntitySpeedBlur(Level level, LivingEntity anchor) {
      this(com.fiskmods.heroes.common.entity.SHEntities.SPEED_BLUR.get(), level);
      this.anchorEntity = anchor;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados (render na fase 4)
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
   }
}
