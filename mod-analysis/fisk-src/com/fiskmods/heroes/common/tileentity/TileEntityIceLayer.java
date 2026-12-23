package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.util.TemperatureHelper;
import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.EnumSkyBlock;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityIceLayer extends TileEntitySH {
   public int ticks;
   public int thickness = 1;
   public int thawTicks = 100;

   public TileEntityIceLayer() {
   }

   public void func_145845_h() {
      float temp = TemperatureHelper.getCurrentBiomeTemperature(this.field_145850_b, this.field_145851_c, this.field_145848_d, this.field_145849_e);
      this.ticks++;
      if (temp > 0.0F || this.field_145850_b.func_72972_b(EnumSkyBlock.Block, this.field_145851_c, this.field_145848_d, this.field_145849_e) > 11) {
         int metadata = this.func_145832_p();
         ForgeDirection dir = ForgeDirection.getOrientation(metadata);
         if ((
               this.thickness < 60
                  || this.field_145850_b.func_147439_a(this.field_145851_c + dir.offsetX, this.field_145848_d + dir.offsetY, this.field_145849_e + dir.offsetZ)
                     != ModBlocks.iceLayer
                  || this.field_145850_b.func_72805_g(this.field_145851_c + dir.offsetX, this.field_145848_d + dir.offsetY, this.field_145849_e + dir.offsetZ)
                     != metadata
            )
            && --this.thawTicks <= 0) {
            if (this.thickness > 1) {
               this.setThickness(--this.thickness);
            } else {
               this.field_145850_b.func_147468_f(this.field_145851_c, this.field_145848_d, this.field_145849_e);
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
   public void readCustomNBT(NBTTagCompound nbt) {
      this.thickness = nbt.func_74762_e("Thickness");
      this.thawTicks = nbt.func_74762_e("ThawTicks");
   }

   @Override
   public void writeCustomNBT(NBTTagCompound nbt) {
      nbt.func_74768_a("Thickness", this.thickness);
      nbt.func_74768_a("ThawTicks", this.thawTicks);
   }
}
