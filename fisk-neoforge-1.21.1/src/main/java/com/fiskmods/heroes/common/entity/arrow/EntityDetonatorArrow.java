// Port fiel de EntityDetonatorArrow (1.7.10): flecha detonadora — explode se o bloco cravado for descarregado.
package com.fiskmods.heroes.common.entity.arrow;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;

public class EntityDetonatorArrow extends EntityTrickArrow {
   public float grappleTimer;
   public float prevGrappleTimer;

   public EntityDetonatorArrow(EntityType<? extends AbstractArrow> type, Level level) {
      super(type, level);
   }

   @Override
   public void tick() {
      super.tick();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.inGround) {
         if (this.grappleTimer < 1.0F) {
            this.grappleTimer = Math.min(this.grappleTimer + 0.2F, 1.0F);
         }

         if (this.inTile != null && this.level().hasChunkAt(new BlockPos(this.xTile, this.yTile, this.zTile))) {
            this.discard();
            if (!this.level().isClientSide()) {
               this.level().explode(this, this.getX(), this.getY(), this.getZ(), 4.0F, true, Level.ExplosionInteraction.BLOCK);
            }
         }
      }
   }

   @Override
   protected int getLifespan() {
      return 6000;
   }

   @Override
   protected void onImpactEntity(EntityHitResult mop) {
   }

   @Override
   public void playerTouch(Player player) {
      if (player == this.getShooter()) {
         super.playerTouch(player);
      }
   }
}
