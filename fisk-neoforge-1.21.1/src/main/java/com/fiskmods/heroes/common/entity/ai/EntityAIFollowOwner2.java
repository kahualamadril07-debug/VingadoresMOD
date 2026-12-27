package com.fiskmods.heroes.common.entity.ai;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityIronMan;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;

// fiel: EntityAIFollowOwner2 original — segue o dono (sem seguir com a suit aberta), com teleporte de resgate p/ célula válida na borda 5x5
// NOTA (1.21.1): func_147466_a (bloco cheio abaixo) -> isFaceSturdy(UP); func_149721_r (isNormalCube) -> !isCollisionShapeFullBlock nas células de destino
public class EntityAIFollowOwner2 extends Goal {
   private final EntityIronMan theIronMan;
   private LivingEntity theOwner;
   private final double field_75336_f;
   private final PathNavigation petPathfinder;
   private int field_75343_h;
   private final float maxDist;
   private final float minDist;
   private boolean field_75344_i;

   public EntityAIFollowOwner2(EntityIronMan entity, double speed, float min, float max) {
      this.theIronMan = entity;
      this.field_75336_f = speed;
      this.petPathfinder = entity.getNavigation();
      this.minDist = min;
      this.maxDist = max;
      this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
   }

   @Override
   public boolean canUse() {
      LivingEntity owner = this.theIronMan.getOwner();
      if (owner == null) {
         return false;
      }

      if (Vars.SUIT_OPEN.get(this.theIronMan)) {
         return false;
      }

      if (this.theIronMan.distanceToSqr(owner) < this.minDist * this.minDist) {
         return false;
      }

      this.theOwner = owner;
      return true;
   }

   @Override
   public boolean canContinueToUse() {
      return this.petPathfinder.getPath() != null
         && this.theIronMan.distanceToSqr(this.theOwner) > this.maxDist * this.maxDist
         && !Vars.SUIT_OPEN.get(this.theIronMan);
   }

   @Override
   public void start() {
      this.field_75343_h = 0;
      if (this.petPathfinder instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation groundNavigation) {
         groundNavigation.setCanFloat(false);
      }
   }

   @Override
   public void stop() {
      this.theOwner = null;
      this.petPathfinder.stop();
      if (this.theIronMan.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation groundNavigation) {
         groundNavigation.setCanFloat(true);
      }
   }

   @Override
   public void tick() {
      this.theIronMan.getLookControl().setLookAt(this.theOwner, 10.0F, 40.0F);
      if (!Vars.SUIT_OPEN.get(this.theIronMan) && --this.field_75343_h <= 0) {
         this.field_75343_h = 10;
         if (!this.petPathfinder.moveTo(this.theOwner, this.field_75336_f)
            && !this.theIronMan.isLeashed()
            && this.theIronMan.distanceToSqr(this.theOwner) >= 144.0) {
            int i = Mth.floor(this.theOwner.getX()) - 2;
            int j = Mth.floor(this.theOwner.getZ()) - 2;
            int k = Mth.floor(this.theOwner.getBoundingBox().minY);

            for (int l = 0; l <= 4; l++) {
               for (int i1 = 0; i1 <= 4; i1++) {
                  if ((l < 1 || i1 < 1 || l > 3 || i1 > 3) && isValidTeleportCell(i + l, k, j + i1)) {
                     this.theIronMan.absMoveTo(i + l + 0.5, k, j + i1 + 0.5, this.theIronMan.getYRot(), this.theIronMan.getXRot());
                     this.petPathfinder.stop();
                     return;
                  }
               }
            }
         }
      }
   }

   // fiel: checks de célula do teleporte original (abaixo firme; destino e acima livres)
   private boolean isValidTeleportCell(int x, int y, int z) {
      BlockPos below = new BlockPos(x, y - 1, z);
      BlockPos dest = new BlockPos(x, y, z);
      BlockPos above = new BlockPos(x, y + 1, z);
      return this.theIronMan.level().getBlockState(below).isFaceSturdy(this.theIronMan.level(), below, Direction.UP)
         && !this.theIronMan.level().getBlockState(dest).isCollisionShapeFullBlock(this.theIronMan.level(), dest)
         && !this.theIronMan.level().getBlockState(above).isCollisionShapeFullBlock(this.theIronMan.level(), above);
   }
}
