package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.MovingSound;
import net.minecraft.resources.ResourceLocation;

@SideOnly(Side.CLIENT)
public class PositionedSoundFabricator extends MovingSound {
   public final TileEntitySuitFabricator tileentity;

   public PositionedSoundFabricator(TileEntitySuitFabricator tile) {
      super(new ResourceLocation(SHSounds.BLOCK_SUITFABRICATOR_PRINT.toString()));
      this.tileentity = tile;
      this.repeat = true;
   }

   public void update() {
      if (!this.tileentity.isInvalid() && !(this.tileentity.warmup < 1.0E-4)) {
         this.xPosF = this.tileentity.xCoord;
         this.yPosF = this.tileentity.yCoord;
         this.zPosF = this.tileentity.zCoord;
         this.volume = 0.3F * this.tileentity.warmup;
         this.pitch = TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.donePlaying = true;
         this.tileentity.hasPlayedSound = false;
      }
   }
}
