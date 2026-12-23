package com.fiskmods.heroes.client.sound;

import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.event.TickrateHandler;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.util.ResourceLocation;

@SideOnly(Side.CLIENT)
public class MovingSoundAbsorb extends MovingSound {
   public final TileEntityDensityAnomaly tileentity;

   public MovingSoundAbsorb(TileEntityDensityAnomaly tile) {
      super(new ResourceLocation(SHSounds.ITEM_BATTERY_ABSORB.toString()));
      this.tileentity = tile;
      this.field_147659_g = true;
   }

   public void func_73660_a() {
      float draining = SHRenderHelper.interpolate(this.tileentity.draining, this.tileentity.prevDraining);
      if (!this.tileentity.func_145837_r() && !(draining <= 0.0F) && this.tileentity.getType() != BlockDensityAnomaly.CoreType.BLACK) {
         this.field_147660_d = this.tileentity.field_145851_c;
         this.field_147661_e = this.tileentity.field_145848_d;
         this.field_147658_f = this.tileentity.field_145849_e;
         this.field_147662_b = 8.0F * draining;
         this.field_147663_c = TickrateHandler.clientTickrate / 20.0F;
      } else {
         this.field_147668_j = true;
      }
   }
}
