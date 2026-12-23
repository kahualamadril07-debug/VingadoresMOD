package com.fiskmods.heroes.common.entity.effect;

import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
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
      this.setSize(0.1F, 0.1F);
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

   public void readEntityFromNBT(CompoundTag nbt) {
   }

   public void writeEntityToNBT(CompoundTag nbt) {
   }

   protected void entityInit() {
   }
}
