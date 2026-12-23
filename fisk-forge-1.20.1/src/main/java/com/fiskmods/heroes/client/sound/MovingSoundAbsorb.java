package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.MovingSound;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundAbsorb extends MovingSound {
   public final TileEntityDensityAnomaly tileentity;

   public MovingSoundAbsorb(TileEntityDensityAnomaly tile) {
      super(new ResourceLocation(SHSounds.ITEM_BATTERY_ABSORB.toString()));
      this.tileentity = tile;
      this.repeat = true;
   }

   public void update() {
      float draining = SHRenderHelper.interpolate(this.tileentity.draining, this.tileentity.prevDraining);
      if (!this.tileentity.isInvalid() && !(draining <= 0.0F) && this.tileentity.getType() != BlockDensityAnomaly.CoreType.BLACK) {
         this.xPosF = this.tileentity.xCoord;
         this.yPosF = this.tileentity.yCoord;
         this.zPosF = this.tileentity.zCoord;
         this.volume = 8.0F * draining;
         this.pitch = TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.donePlaying = true;
      }
   }
}
