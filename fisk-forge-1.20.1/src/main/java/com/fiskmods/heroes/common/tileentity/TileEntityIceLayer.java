package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.LightLayer;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class TileEntityIceLayer extends TileEntitySH {
   public int ticks;
   public int thickness = 1;
   public int thawTicks = 100;

   public TileEntityIceLayer() {
   }

   public void updateEntity() {
      float temp = TemperatureHelper.getCurrentBiomeTemperature(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
      this.ticks++;
      if (temp > 0.0F || this.worldObj.getSavedLightValue(EnumSkyBlock.Block, this.xCoord, this.yCoord, this.zCoord) > 11) {
         int metadata = this.getBlockMetadata();
         ForgeDirection dir = ForgeDirection.getOrientation(metadata);
         if ((
               this.thickness < 60
                  || this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ)
                     != ModBlocks.iceLayer
                  || this.worldObj.getBlockMetadata(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ)
                     != metadata
            )
            && --this.thawTicks <= 0) {
            if (this.thickness > 1) {
               this.setThickness(--this.thickness);
            } else {
               this.worldObj.setBlockToAir(this.xCoord, this.yCoord, this.zCoord);
            }

            this.thawTicks = Math.max(20 + new Random(this.ticks * 100).nextInt(60) - Math.round(temp), 10);
         }
      }
   }

   public void setThickness(int thickness) {
      this.thickness = Math.min(thickness, 64);
      this.markBlockForUpdate();
   }

   @Override
   public void readCustomNBT(CompoundTag nbt) {
      this.thickness = nbt.getInteger("Thickness");
      this.thawTicks = nbt.getInteger("ThawTicks");
   }

   @Override
   public void writeCustomNBT(CompoundTag nbt) {
      nbt.setInteger("Thickness", this.thickness);
      nbt.setInteger("ThawTicks", this.thawTicks);
   }
}
