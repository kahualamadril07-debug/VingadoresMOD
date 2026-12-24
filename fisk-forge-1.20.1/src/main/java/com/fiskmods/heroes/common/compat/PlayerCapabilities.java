package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.entity.player.PlayerCapabilities (1.7.10). */
import net.minecraft.nbt.CompoundTag;

public class PlayerCapabilities {
   public boolean disableDamage = false;
   public boolean isFlying = false;
   public boolean allowFlying = false;
   public boolean isCreativeMode = false;
   public boolean allowEdit = true;
   public float flySpeed = 0.05F;
   public float walkSpeed = 0.1F;

   public void writeCapabilitiesToNBT(CompoundTag tag) { }
   public void readCapabilitiesFromNBT(CompoundTag tag) { }
   public float getFlySpeed() { return this.flySpeed; }
   public void setFlySpeed(float f) { this.flySpeed = f; }
   public float getWalkSpeed() { return this.walkSpeed; }
   public void setWalkSpeed(float f) { this.walkSpeed = f; }
}
