package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.EnumSkyBlock;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class TileEntityIceLayer extends TileEntitySH {
   public int ticks;
   public int thickness = 1;
   public int thawTicks = 100;

   public TileEntityIceLayer() {
   }

   public void updateEntity() {
      float temp = TemperatureHelper.getCurrentBiomeTemperature(this.level, this.x, this.y, this.z);
      this.ticks++;
      if (temp > 0.0F || this.level.getSavedLightValue(EnumSkyBlock.Block, this.x, this.y, this.z) > 11) {
         int metadata = this.getBlockMetadata();
         ForgeDirection dir = ForgeDirection.getOrientation(metadata);
         if ((
               this.thickness < 60
                  || this.level.getBlockState(this.x + dir.offsetX, this.y + dir.offsetY, this.z + dir.offsetZ)
                     != ModBlocks.iceLayer
                  || this.level.getBlockMetadata(this.x + dir.offsetX, this.y + dir.offsetY, this.z + dir.offsetZ)
                     != metadata
            )
            && --this.thawTicks <= 0) {
            if (this.thickness > 1) {
               this.setThickness(--this.thickness);
            } else {
               this.level.removeBlock(this.x, this.y, this.z);
            }

            this.thawTicks = Math.max(20 + new Random(this.ticks * 100).nextInt(60) - Math.round(temp), 10);
         }
      }
   }

   public void setThickness(int thickness) {
      this.thickness = Math.min(thickness, 64);
      this.sendBlockUpdated();
   }

   @Override
   public void readCustomNBT(CompoundTag nbt) {
      this.thickness = nbt.getInt("Thickness");
      this.thawTicks = nbt.getInt("ThawTicks");
   }

   @Override
   public void writeCustomNBT(CompoundTag nbt) {
      nbt.putInt("Thickness", this.thickness);
      nbt.putInt("ThawTicks", this.thawTicks);
   }
}
