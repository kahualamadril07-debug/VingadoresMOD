package com.fiskmods.heroes.common.entity.effect;

import net.minecraftforge.registries.IEntityAdditionalSpawnData;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.Level;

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
