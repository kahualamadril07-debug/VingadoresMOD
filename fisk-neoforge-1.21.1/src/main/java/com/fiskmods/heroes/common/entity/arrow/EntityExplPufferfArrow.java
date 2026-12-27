// Port fiel de EntityExplPufferfArrow (1.7.10): baiacu explosivo — pavio apos cravar, explode.
package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;

public class EntityExplPufferfArrow extends EntityPufferfishArrow {
   private int fuse = 30;

   public EntityExplPufferfArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public void tick() {
      super.tick();
      this.update();
   }

   @Override
   public void inEntityUpdate(LivingEntity living) {
      super.inEntityUpdate(living);
      this.update();
   }

   protected void update() {
      if (this.ticksInGround == 1) {
         this.level()
            .playSound(null, this.blockPosition(), SHSounds.ENTITY_ARROW_PUFFERFISH_PRIMED.getEvent(), SoundSource.PLAYERS, 1.0F, 1.0F);
      } else if (this.ticksInGround > this.fuse) {
         if (!this.level().isClientSide()) {
            this.level().explode(this.getShooter(), this.getX(), this.getY(), this.getZ(), 1.5F, false, Level.ExplosionInteraction.BLOCK);
            this.discard();
         }
      } else if (this.ticksInGround > 1) {
         this.level().addParticle(ParticleTypes.SMOKE, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putShort("Fuse", (short)this.fuse);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Fuse")) {
         this.fuse = compound.getShort("Fuse");
      }
   }

   @Override
   public void playerTouch(Player player) {
      if (player == this.getShooter()) {
         super.playerTouch(player);
      }
   }
}
