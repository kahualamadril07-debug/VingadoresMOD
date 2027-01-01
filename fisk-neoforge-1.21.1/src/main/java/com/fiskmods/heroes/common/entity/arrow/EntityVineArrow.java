// Port fiel de EntityVineArrow (1.7.10): flecha vinha/cobra — cabo que arrebenta; modo cobra que morde.
// NOTA (1.21.1): MessageGrappleArrowCut adiado (rede F7) — o corte local permanece idêntico.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

public class EntityVineArrow extends EntityGrappleArrow {
   private static final EntityDataAccessor<Byte> SNAKE = SynchedEntityData.defineId(EntityVineArrow.class, EntityDataSerializers.BYTE);

   public EntityVineArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(SNAKE, (byte)0);
   }

   public boolean getIsSnake() {
      return this.entityData.get(SNAKE) > 0;
   }

   public void setIsSnake(boolean flag) {
      this.entityData.set(SNAKE, (byte)(flag ? 1 : 0));
   }

   @Override
   public void tick() {
      super.tick();
      this.update();
      if (this.getIsSnake()) {
         for (Entity entity : this.level().getEntities(this, this.getBoundingBox())) {
            if (entity instanceof LivingEntity living) {
               AABB eb = living.getBoundingBox();
               AABB aabb = new AABB(eb.minX, eb.minY, eb.minZ, eb.maxX, eb.minY + this.getBbHeight(), eb.maxZ);
               if (aabb.intersects(this.getBoundingBox())) {
                  living.hurt(ModDamageSources.SNAKE, Rule.DMG_SNAKE.get());
               }
            }
         }
      }
   }

   @Override
   public void inEntityUpdate(LivingEntity living) {
      if (!this.getIsSnake()) {
         super.inEntityUpdate(living);
         boolean prev = this.getIsCableCut();
         this.update();
         if (this.getIsCableCut() && !prev) {
            com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(
               new com.fiskmods.heroes.common.network.MessageGrappleArrowCut(living, this), living.level().dimension());
         }
      } else {
         this.tickCount++;
         if (++this.ticksInGround == 1200) {
            this.discard();
         }
      }
   }

   protected void update() {
      if (!this.level().isClientSide()
         && this.ticksInGround > 0
         && !this.getIsSnake()
         && !this.getIsCableCut()
         && this.getRandom().nextInt(Math.max(100 - this.ticksInGround, 10)) == 0) {
         this.setIsCableCut(true);
         if (this.getShooter() != null) {
            this.level()
               .playSound(null, this.getShooter().blockPosition(), SHSounds.ENTITY_ARROW_VINE_SNAP.getEvent(), SoundSource.PLAYERS, 1.0F, 0.8F);
         }
      }
   }

   @Override
   public EntityGrappleRope makeCable(LivingEntity living, Player player) {
      return super.makeCable(living, player).setColor(3558691, 2702363);
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putBoolean("Snake", this.getIsSnake());
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      this.setIsSnake(compound.getBoolean("Snake"));
   }
}
