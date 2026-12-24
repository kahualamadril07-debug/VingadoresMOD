package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.common.compat.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public abstract class AbstractEntityEffect extends Entity implements IEntityAdditionalSpawnData {
   public AbstractEntityEffect(Level world) {
      super(world);
      this.noClip = true;
      this.renderDistanceWeight = 64.0;
      this.ignoreFrustumCheck = true;
      this.preventEntitySpawning = false;
      this.refreshDimensions(0.1F, 0.1F);
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   public boolean isBurning() {
      return false;
   }

   public boolean writeToNBTOptional(CompoundTag nbt) {
      return false;
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
   }

   protected void defineSynchedData() {
   }
}
